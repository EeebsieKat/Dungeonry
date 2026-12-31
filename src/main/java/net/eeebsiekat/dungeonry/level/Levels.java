package net.eeebsiekat.dungeonry.level;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;

import net.eeebsiekat.dungeonry.Dungeonry;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

import java.util.function.Consumer;

public final class Levels {
    public static final int MIN = 1;
    public static final int MAX = 17;

    private static final String[] CARDS = {
            "Joker", "A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K", "Knight", "Warrior", "Wizard"
    };

    public static String cardName(int level) {
        return CARDS[Math.clamp(level, MIN, MAX) - 1];
    }

    public static final AttachmentType<Integer> LEVEL = AttachmentRegistry.<Integer>create(
            Identifier.fromNamespaceAndPath(Dungeonry.MOD_ID, "level"),
            builder -> builder
                    .persistent(Codec.INT)
                    .copyOnDeath()
                    .syncWith(ByteBufCodecs.VAR_INT, AttachmentSyncPredicate.targetOnly()));

    public static final AttachmentType<Integer> XP = AttachmentRegistry.<Integer>create(
            Identifier.fromNamespaceAndPath(Dungeonry.MOD_ID, "xp"),
            builder -> builder
                    .persistent(Codec.INT)
                    .copyOnDeath()
                    .syncWith(ByteBufCodecs.VAR_INT, AttachmentSyncPredicate.targetOnly()));

    public static int getXp(Entity entity) {
        return entity.getAttachedOrElse(XP, 0);
    }

    public static int xpToNext(int level) {
        return level >= MAX ? 0 : 100 + 50 * (level - 1); // 100, 150, 200...
    }

    public static int addXp(Entity entity, int amount) {
        int before = get(entity);
        int level = before;
        int xp = getXp(entity) + Math.max(0, amount);

        while (level < MAX && xp >= xpToNext(level)) {
            xp -= xpToNext(level);
            level++;
        }

        entity.setAttached(LEVEL, level);
        entity.setAttached(XP, level >= MAX ? 0 : xp);
        return level - before;
    }

    public static int get(Entity entity) {
        return Math.clamp(entity.getAttachedOrElse(LEVEL, MIN).intValue(), MIN, MAX);
    }

    public static int set(Entity entity, int level) {
        int before = get(entity);
        int after = Math.clamp(level, MIN, MAX);
        entity.setAttached(LEVEL, after);
        entity.setAttached(XP, 0);
        return after - before;
    }

    public static int add(Entity entity, int amount) {
        return set(entity, get(entity) + amount);
    }

    public static boolean levelUp(Entity entity) {
        return add(entity, 1) > 0;
    }

    public static boolean isMax(Entity entity) {
        return get(entity) >= MAX;
    }

    public static boolean isAtLeast(Entity entity, int level) {
        return get(entity) >= level;
    }

    public static int color(int level) {
        return 0xFFFFFF;
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) -> {
            var set = argument("target", EntityArgument.entity());
            var add = argument("target", EntityArgument.entity());
            var remove = argument("target", EntityArgument.entity());

            for (int i = MIN; i <= MAX; i++) {
                int number = i;
                set.then(literal(String.valueOf(number))
                        .executes(context -> run(context, target -> set(target, number))));

                if (number < MAX) {
                    add.then(literal(String.valueOf(number))
                            .executes(context -> run(context, target -> add(target, number))));
                    remove.then(literal(String.valueOf(number))
                            .executes(context -> run(context, target -> add(target, -number))));
                }
            }

            dispatcher.register(literal("level")
                    .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                    .then(literal("get").then(simple(target -> { })))
                    .then(literal("up").then(simple(target -> add(target, 1))))
                    .then(literal("down").then(simple(target -> add(target, -1))))
                    .then(literal("reset").then(simple(target -> set(target, MIN))))
                    .then(literal("set").then(set))
                    .then(literal("add").then(add))
                    .then(literal("remove").then(remove))
                    .then(literal("xp").then(argument("target", EntityArgument.entity())
                            .then(argument("amount", StringArgument.word()).executes(Levels::giveXp)))));
        });
    }

    private static int giveXp(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Entity target = EntityArgument.getEntity(context, "target");
        String amount = StringArgument.getString(context, "amount");

        if (!amount.matches("[0-9]{1,6}")) {
            context.getSource().sendFailure(Component.literal("Amount must be a whole number"));
            return 0;
        }

        addXp(target, Integer.parseInt(amount));
        context.getSource().sendSuccess(() -> Component.literal(target.getScoreboardName()
                + " is level " + get(target) + " with " + getXp(target) + " XP"), true);
        return 1;
    }

    private static RequiredArgumentBuilder<CommandSourceStack, ?> simple(Consumer<Entity> action) {
        return argument("target", EntityArgument.entity())
                .executes(context -> run(context, action));
    }

    private static int run(CommandContext<CommandSourceStack> context, Consumer<Entity> action)
            throws CommandSyntaxException {
        Entity target = EntityArgument.getEntity(context, "target");
        action.accept(target);
        context.getSource().sendSuccess(() -> Component.literal(
                target.getScoreboardName() + " is level " + get(target) + " (" + cardName(get(target)) + ")"), true);
        return get(target);
    }
}