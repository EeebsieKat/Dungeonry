package net.eeebsiekat.dungeonry.bounty;

import static net.minecraft.commands.Commands.literal;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Predicate;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.eeebsiekat.badgelib.Badge;
import net.eeebsiekat.badgelib.BadgeApi;
import net.eeebsiekat.dungeonry.*;
import net.eeebsiekat.dungeonry.badge.DungeonBadges;
import net.eeebsiekat.dungeonry.block.ModBlocks;
import net.eeebsiekat.dungeonry.level.Levels;
import net.eeebsiekat.dungeonry.network.BoardActionPayload;
import net.eeebsiekat.dungeonry.network.BoardPayload;
import net.eeebsiekat.dungeonry.party.Party;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleBuilder;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.world.level.gamerules.GameRule;

public final class Bounties {
    private static final double SHARE_RANGE = 48.0;
    private static final int OFFER_COUNT = 3;

    public static final GameRule<Boolean> ADVENTURE_ONLY = GameRuleBuilder.forBoolean(false)
            .buildAndRegister(Dungeonry.id("only_adventure_mode_quests"));

    public record Active(String id, int progress, int xp, long deadline) {
        static final Codec<Active> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.STRING.fieldOf("id").forGetter(Active::id),
                Codec.INT.fieldOf("progress").forGetter(Active::progress),
                Codec.INT.fieldOf("xp").forGetter(Active::xp),
                Codec.LONG.fieldOf("deadline").forGetter(Active::deadline)
        ).apply(instance, Active::new));
    }

    private static final AttachmentType<Active> ACTIVE = AttachmentRegistry.<Active>create(
            Identifier.fromNamespaceAndPath(Dungeonry.MOD_ID, "bounty"),
            builder -> builder.persistent(Active.CODEC).copyOnDeath());

    private static final AttachmentType<Map<String, Long>> COOLDOWNS = AttachmentRegistry.<Map<String, Long>>create(
            Identifier.fromNamespaceAndPath(Dungeonry.MOD_ID, "bounty_cooldowns"),
            builder -> builder.persistent(Codec.unboundedMap(Codec.STRING, Codec.LONG)).copyOnDeath());

    public static void register() {
        BountyConfig.load();

        ServerPlayNetworking.registerGlobalReceiver(BoardActionPayload.TYPE,
                (payload, context) -> onAction(context.player(), payload));
        ServerLivingEntityEvents.AFTER_DEATH.register(Bounties::onDeath);
        PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
            if (player instanceof ServerPlayer serverPlayer) {
                onBreak(serverPlayer, state);
            }
        });
        ServerTickEvents.END_SERVER_TICK.register(Bounties::tick);

        CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) ->
                dispatcher.register(literal("bounty")
                        .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                        .then(literal("reload").executes(context -> {
                            boolean ok = BountyConfig.load();
                            context.getSource().sendSuccess(() -> Component.literal(ok
                                    ? "Loaded " + BountyConfig.all().size() + " bounties"
                                    : "Bounty config has errors, check the log"), true);
                            return ok ? 1 : 0;
                        }))));
    }

    public static void open(ServerPlayer player, BlockPos pos) {
        expire(player);
        Active active = player.getAttached(ACTIVE);
        long now = System.currentTimeMillis();
        List<BoardPayload.Offer> offers = new ArrayList<>();

        for (Bounty bounty : offers(player)) {
            int status = BoardPayload.AVAILABLE;
            int progress = 0;
            int minXp = bounty.minXp();
            int maxXp = bounty.maxXp();
            long seconds = bounty.timeLimitMinutes() * 60L;
            long cooldownEnd = cooldownEnd(player, bounty);

            if (active != null && active.id().equals(bounty.id())) {
                progress = progress(player, bounty, active);
                status = progress >= bounty.goal().count() ? BoardPayload.COMPLETE : BoardPayload.ACTIVE;
                minXp = maxXp = active.xp();
                seconds = active.deadline() == 0 ? 0 : (active.deadline() - now) / 1000;
            } else if (cooldownEnd > now) {
                status = BoardPayload.COOLDOWN;
                seconds = (cooldownEnd - now) / 1000;
            } else if (active != null) {
                status = BoardPayload.LOCKED;
            }

            String description = bounty.description() == null ? "" : bounty.description();
            offers.add(new BoardPayload.Offer(bounty.id(), bounty.name(), description, progress,
                    bounty.goal().count(), minXp, maxXp, status, (int) seconds));
        }

        int level = Levels.get(player);
        ServerPlayNetworking.send(player, new BoardPayload(pos, level, Levels.getXp(player),
                Levels.xpToNext(level), offers));
    }

    private static List<Bounty> offers(ServerPlayer player) {
        int level = Levels.get(player);
        List<Bounty> list = new ArrayList<>();

        boolean adventureOnly = player.level().getGameRules().get(ADVENTURE_ONLY);

        for (Bounty bounty : BountyConfig.all()) {
            if (level >= bounty.minLevel() && level <= bounty.maxLevel()
                    && (!adventureOnly || bounty.worksInAdventure())) {
                list.add(bounty);
            }
        }

        long period = System.currentTimeMillis() / (BountyConfig.rotationMinutes() * 60_000L);
        Collections.shuffle(list, new Random(period));

        Active active = player.getAttached(ACTIVE);
        Bounty current = active == null ? null : BountyConfig.byId(active.id());

        if (current != null) {
            list.remove(current);
            list.add(0, current);
        }

        return list.subList(0, Math.min(OFFER_COUNT, list.size()));
    }

    private static void onAction(ServerPlayer player, BoardActionPayload payload) {
        BlockPos pos = payload.pos();

        if (player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > 64
                || !player.level().getBlockState(pos).is(ModBlocks.BOUNTY_BOARD)) {
            return;
        }

        expire(player);
        Bounty bounty = BountyConfig.byId(payload.bountyId());
        Active active = player.getAttached(ACTIVE);

        if (bounty != null && active != null && active.id().equals(bounty.id())) {
            if (payload.abandon()) {
                end(player, bounty);
                say(player, "Bounty abandoned: " + bounty.name());
            } else if (progress(player, bounty, active) >= bounty.goal().count()) {
                complete(player, bounty, active);
            }
        } else if (bounty != null && active == null && !payload.abandon()
                && offers(player).contains(bounty)
                && cooldownEnd(player, bounty) <= System.currentTimeMillis()) {
            claim(player, bounty);
        }

        open(player, pos);
    }

    private static void claim(ServerPlayer player, Bounty bounty) {
        int xp = bounty.minXp() + player.getRandom().nextInt(bounty.maxXp() - bounty.minXp() + 1);
        long deadline = bounty.timeLimitMinutes() <= 0 ? 0
                : System.currentTimeMillis() + bounty.timeLimitMinutes() * 60_000L;

        player.setAttached(ACTIVE, new Active(bounty.id(), 0, xp, deadline));
        say(player, "Bounty claimed: " + bounty.name());
    }

    private static void complete(ServerPlayer player, Bounty bounty, Active active) {
        if (bounty.goal().type().equals("deliver_item")) {
            takeItems(player, bounty);
        }

        end(player, bounty);
        int gained = Levels.addXp(player, active.xp());
        say(player, "Bounty complete! +" + active.xp() + " XP");

        if (gained > 0) {
            say(player, "Level up! Your card is now " + Levels.cardName(Levels.get(player)));
        }

        if (bounty.badge() != null) {
            giveBadge(player, bounty.badge());
        }
    }

    private static void giveBadge(ServerPlayer player, Bounty.BadgeReward reward) {
        Identifier icon = DungeonBadges.id(reward.icon());
        String title = reward.title() == null ? "" : reward.title();

        if (BadgeApi.has(player, icon, title)) {
            return;
        }

        boolean added = BadgeApi.add(player, new Badge(icon, Integer.parseInt(reward.color(), 16), title));
        say(player, added ? "You earned a badge! Press B to view it" : "Your badge couldn't be added");
    }

    private static void end(ServerPlayer player, Bounty bounty) {
        player.removeAttached(ACTIVE);

        if (bounty.cooldownMinutes() > 0) {
            Map<String, Long> cooldowns = new HashMap<>(player.getAttachedOrElse(COOLDOWNS, Map.of()));
            cooldowns.put(bounty.id(), System.currentTimeMillis() + bounty.cooldownMinutes() * 60_000L);
            player.setAttached(COOLDOWNS, Map.copyOf(cooldowns));
        }
    }

    private static long cooldownEnd(ServerPlayer player, Bounty bounty) {
        return player.getAttachedOrElse(COOLDOWNS, Map.<String, Long>of()).getOrDefault(bounty.id(), 0L);
    }

    private static void tick(MinecraftServer server) {
        if (server.getTickCount() % 20 == 0) {
            server.getPlayerList().getPlayers().forEach(Bounties::expire);
        }
    }

    private static void expire(ServerPlayer player) {
        Active active = player.getAttached(ACTIVE);

        if (active == null) {
            return;
        }

        Bounty bounty = BountyConfig.byId(active.id());

        if (bounty == null) {
            player.removeAttached(ACTIVE);
            say(player, "Your bounty was removed by the server");
        } else if (active.deadline() != 0 && System.currentTimeMillis() >= active.deadline()) {
            end(player, bounty);
            say(player, "Out of time: " + bounty.name());
        }
    }

    private static void onDeath(LivingEntity victim, DamageSource source) {
        Entity attacker = source.getEntity();

        if (attacker instanceof OwnableEntity pet && pet.getOwner() != null) {
            attacker = pet.getOwner();
        }

        if (attacker instanceof ServerPlayer killer) {
            Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(victim.getType());
            advance(killer, "kill", target -> BountyConfig.matches(target, victim, id, Registries.ENTITY_TYPE));
        }
    }

    private static void onBreak(ServerPlayer player, BlockState state) {
        Identifier id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        advance(player, "break_block", target -> BountyConfig.matches(target, state, id, Registries.BLOCK));
    }

    private static void advance(ServerPlayer actor, String type, Predicate<String> matches) {
        for (ServerPlayer player : actor.level().players()) {
            boolean isActor = player == actor;

            if (!isActor && (!Party.sameParty(actor, player)
                    || player.distanceToSqr(actor) > SHARE_RANGE * SHARE_RANGE)) {
                continue;
            }

            expire(player);
            Active active = player.getAttached(ACTIVE);
            Bounty bounty = active == null ? null : BountyConfig.byId(active.id());

            if (bounty == null || !bounty.goal().type().equals(type) || (!isActor && !bounty.shared())
                    || active.progress() >= bounty.goal().count() || !matches.test(bounty.goal().target())) {
                continue;
            }

            int progress = active.progress() + 1;
            player.setAttached(ACTIVE, new Active(active.id(), progress, active.xp(), active.deadline()));
            player.sendOverlayMessage(Component.literal(progress >= bounty.goal().count()
                    ? bounty.name() + " done! Return to a bounty board"
                    : bounty.name() + ": " + progress + "/" + bounty.goal().count()));
        }
    }

    private static int progress(ServerPlayer player, Bounty bounty, Active active) {
        if (!bounty.goal().type().equals("deliver_item")) {
            return active.progress();
        }

        int count = 0;

        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);

            if (isWanted(bounty, stack)) {
                count += stack.getCount();
            }
        }

        return Math.min(count, bounty.goal().count());
    }

    private static void takeItems(ServerPlayer player, Bounty bounty) {
        int left = bounty.goal().count();

        for (int i = 0; i < player.getInventory().getContainerSize() && left > 0; i++) {
            ItemStack stack = player.getInventory().getItem(i);

            if (isWanted(bounty, stack)) {
                int taken = Math.min(left, stack.getCount());
                stack.shrink(taken);
                left -= taken;
            }
        }
    }

    private static boolean isWanted(Bounty bounty, ItemStack stack) {
        return !stack.isEmpty() && BountyConfig.matches(bounty.goal().target(), stack,
                BuiltInRegistries.ITEM.getKey(stack.getItem()), Registries.ITEM);
    }

    private static void say(ServerPlayer player, String message) {
        player.sendSystemMessage(Component.literal(message));
    }
}