package net.eeebsiekat.dungeonry.party;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.eeebsiekat.badgelib.BadgeApi;
import net.eeebsiekat.dungeonry.Dungeonry;
import net.eeebsiekat.dungeonry.network.PartyPayload;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.item.ItemStack;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public final class Party {
    private static final AttachmentType<UUID> PARTY = AttachmentRegistry.<UUID>create(
            Identifier.fromNamespaceAndPath(Dungeonry.MOD_ID, "party"),
            builder -> builder.persistent(UUIDUtil.CODEC).copyOnDeath());

    private static final EquipmentSlot[] ARMOR = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    public static final int MAX_SIZE = 4;

    private static final AttachmentType<Long> JOINED = AttachmentRegistry.<Long>create(
            Identifier.fromNamespaceAndPath(Dungeonry.MOD_ID, "party_joined"),
            builder -> builder.persistent(com.mojang.serialization.Codec.LONG).copyOnDeath());

    private static final Map<UUID, UUID> INVITES = new HashMap<>();

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(Party::sync);
        ServerLivingEntityEvents.ALLOW_DAMAGE.register(Party::allowDamage);

        CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) ->
                dispatcher.register(literal("party")
                        .then(literal("invite").then(argument("player", EntityArgument.player())
                                .executes(Party::invite)))
                        .then(literal("accept").executes(Party::accept))
                        .then(literal("leave").executes(Party::leave))));
    }

    public static boolean sameParty(ServerPlayer a, ServerPlayer b) {
        UUID party = a.getAttached(PARTY);
        return party != null && party.equals(b.getAttached(PARTY));
    }

    private static boolean allowDamage(LivingEntity entity, DamageSource source, float amount) {
        Entity attacker = source.getEntity(); // Arrows and tridents report the shooter.

        if (attacker instanceof OwnableEntity pet && pet.getOwner() != null) {
            attacker = pet.getOwner();
        }

        return !(entity instanceof ServerPlayer target
                && attacker instanceof ServerPlayer player
                && target != player
                && sameParty(target, player));
    }

    private static int invite(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer sender = context.getSource().getPlayerOrException();
        ServerPlayer target = EntityArgument.getPlayer(context, "player");

        if (target == sender || target.getAttached(PARTY) != null) {
            sender.sendSystemMessage(Component.literal("That player can't be invited (already in a party?)"));
            return 0;
        }

        INVITES.put(target.getUUID(), sender.getUUID());
        sender.sendSystemMessage(Component.literal("Invited " + target.getScoreboardName()));
        target.sendSystemMessage(Component.literal(
                sender.getScoreboardName() + " invited you to a party. Type /party accept"));
        return 1;
    }

    private static int accept(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        UUID inviterId = INVITES.remove(player.getUUID());
        ServerPlayer inviter = inviterId == null ? null
                : context.getSource().getServer().getPlayerList().getPlayer(inviterId);

        if (inviter == null) {
            player.sendSystemMessage(Component.literal("No pending invite"));
            return 0;
        }

        UUID party = inviter.getAttached(PARTY);

        if (party != null && members(context.getSource().getServer(), party).size() >= MAX_SIZE) {
            player.sendSystemMessage(Component.literal("That party is full"));
            return 0;
        }

        if (party == null) {
            party = UUID.randomUUID();
            inviter.setAttached(PARTY, party);
            inviter.setAttached(JOINED, System.currentTimeMillis() - 1);
        }

        player.setAttached(PARTY, party);
        player.setAttached(JOINED, System.currentTimeMillis());
        player.sendSystemMessage(Component.literal("Joined " + inviter.getScoreboardName() + "'s party"));
        inviter.sendSystemMessage(Component.literal(player.getScoreboardName() + " joined your party"));
        return 1;
    }

    private static int leave(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        player.removeAttached(PARTY);
        player.sendSystemMessage(Component.literal("You left the party"));
        return 1;
    }

    private static void sync(MinecraftServer server) {
        if (server.getTickCount() % 10 != 0) {
            return;
        }

        List<ServerPlayer> online = server.getPlayerList().getPlayers();

        for (ServerPlayer viewer : online) {
            List<PartyPayload.Member> members = new ArrayList<>();

            for (ServerPlayer other : online) {
                if (other != viewer && sameParty(viewer, other)) {
                    members.add(snapshot(other));
                }
            }

            if (ServerPlayNetworking.canSend(viewer, PartyPayload.TYPE)) {
                ServerPlayNetworking.send(viewer, new PartyPayload(members));
            }
        }
    }

    private static PartyPayload.Member snapshot(ServerPlayer player) {
        List<ItemStack> armor = new ArrayList<>();

        for (EquipmentSlot slot : ARMOR) {
            armor.add(player.getItemBySlot(slot).copy());
        }

        List<MobEffectInstance> effects = new ArrayList<>();

        for (MobEffectInstance effect : player.getActiveEffects()) {
            effects.add(new MobEffectInstance(effect));
        }

        return new PartyPayload.Member(player.getUUID(), player.getScoreboardName(),
                player.getHealth(), player.getMaxHealth(),
                BadgeApi.visible(player), armor, effects);
    }

    public static UUID id(ServerPlayer player) {
        return player.getAttached(PARTY);
    }

    public static List<ServerPlayer> members(MinecraftServer server, UUID party) {
        return server.getPlayerList().getPlayers().stream()
                .filter(player -> party.equals(player.getAttached(PARTY)))
                .sorted(java.util.Comparator.comparingLong(
                        (ServerPlayer player) -> player.getAttachedOrElse(JOINED, Long.MAX_VALUE)))
                .toList();
    }
}