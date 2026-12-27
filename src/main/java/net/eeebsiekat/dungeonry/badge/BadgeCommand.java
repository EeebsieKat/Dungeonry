package net.eeebsiekat.dungeonry.badge;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;

import net.eeebsiekat.badgelib.Badge;
import net.eeebsiekat.badgelib.BadgeApi;

public final class BadgeCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        var addTarget = argument("target", EntityArgument.entity());
        var removeTarget = argument("target", EntityArgument.entity());

        for (String icon : DungeonBadges.ICONS) {
            addTarget.then(literal(icon)
                    .then(argument("color", StringArgument.word())
                            .executes(context -> add(context, icon, ""))
                            .then(argument("title", StringArgument.greedyString())
                                    .executes(context -> add(context, icon,
                                            StringArgument.getString(context, "title"))))));
            removeTarget.then(literal(icon)
                    .executes(context -> remove(context, icon)));
        }

        dispatcher.register(literal("badge")
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .then(literal("add").then(addTarget))
                .then(literal("remove").then(removeTarget))
                .then(literal("clear").then(argument("target", EntityArgument.entity())
                        .executes(BadgeCommand::clear))));
    }

    private static int add(CommandContext<CommandSourceStack> context, String icon, String title)
            throws CommandSyntaxException {
        Entity target = EntityArgument.getEntity(context, "target");
        String hex = StringArgument.getString(context, "color");

        if (!hex.matches("[0-9a-fA-F]{6}")) {
            return fail(context, "Color must be 6 hex digits, like ffaa00");
        }

        if (!BadgeApi.add(target, new Badge(DungeonBadges.id(icon), Integer.parseInt(hex, 16), title))) {
            return fail(context, "Badge collection is full");
        }

        return done(context);
    }

    // Removes every badge with this icon, whatever its title
    private static int remove(CommandContext<CommandSourceStack> context, String icon) throws CommandSyntaxException {
        BadgeApi.remove(EntityArgument.getEntity(context, "target"), DungeonBadges.id(icon));
        return done(context);
    }

    private static int clear(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        BadgeApi.clear(EntityArgument.getEntity(context, "target"));
        return done(context);
    }

    private static int done(CommandContext<CommandSourceStack> context) {
        context.getSource().sendSuccess(() -> Component.literal("Badges updated"), true);
        return 1;
    }

    private static int fail(CommandContext<CommandSourceStack> context, String message) {
        context.getSource().sendFailure(Component.literal(message));
        return 0;
    }
}