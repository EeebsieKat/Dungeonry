package net.eeebsiekat.dungeonry.client;

import java.util.List;

import net.eeebsiekat.dungeonry.client.hud.DungeonMapHud;
import net.eeebsiekat.dungeonry.client.hud.DungeonMapOverlay;
import net.eeebsiekat.dungeonry.client.render.block.WeaponRackRenderer;
import net.eeebsiekat.dungeonry.client.screen.ClearScreen;
import net.eeebsiekat.dungeonry.client.screen.PauseButtons;
import net.eeebsiekat.dungeonry.network.*;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.ResourceKey;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;

import net.eeebsiekat.dungeonry.Dungeonry;
import net.eeebsiekat.dungeonry.block.entity.ModBlockEntities;
import net.eeebsiekat.dungeonry.client.hud.PartyHud;
import net.eeebsiekat.dungeonry.client.render.block.DungeonDoorModel;
import net.eeebsiekat.dungeonry.client.render.block.DungeonDoorRenderer;
import net.eeebsiekat.dungeonry.client.render.entity.PracticeDummyModel;
import net.eeebsiekat.dungeonry.client.render.entity.PracticeDummyRenderer;
import net.eeebsiekat.dungeonry.client.screen.BoardScreen;
import net.eeebsiekat.dungeonry.client.screen.LobbyScreen;
import net.eeebsiekat.dungeonry.entity.custom.PracticeDummy;

public class DungeonryClient implements ClientModInitializer {

    private static ClearPayload pendingClear;

    @Override
    public void onInitializeClient() {
        registerRenderers();
        registerNetworking();
        HudElementRegistry.addLast(Dungeonry.id("party"), PartyHud::extract);
        HudElementRegistry.addLast(Dungeonry.id("dungeon_map"), DungeonMapHud::extract);
        DungeonMapOverlay.register();
        PauseButtons.register();
        ModKeys.register();
    }

    private static void registerRenderers() {
        ModelLayerRegistry.registerModelLayer(PracticeDummyModel.LAYER, PracticeDummyModel::createBodyLayer);
        ResourceKey<EntityRendererProvider<?>> dummyKey =
                ResourceKey.create(ClientRegistries.ENTITY_RENDERER, Dungeonry.id("practice_dummy"));
        EntityRendererProvider<PracticeDummy> dummyRenderer = PracticeDummyRenderer::new;
        Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, dummyKey, dummyRenderer);

        ModelLayerRegistry.registerModelLayer(DungeonDoorModel.LAYER, DungeonDoorModel::createBodyLayer);
        BlockEntityRenderers.register(
                (WritableRegistry<BlockEntityRendererProvider<?, ?>>) BuiltInClientRegistries.BLOCK_ENTITY_RENDERER,
                ModBlockEntities.DUNGEON_DOOR, DungeonDoorRenderer::new);
        BlockEntityRenderers.register(
                (WritableRegistry<BlockEntityRendererProvider<?,?>>) BuiltInClientRegistries.BLOCK_ENTITY_RENDERER,
                ModBlockEntities.WEAPON_RACK, WeaponRackRenderer::new);
    }

    private static void registerNetworking() {
        ClientPlayNetworking.registerGlobalReceiver(PartyPayload.TYPE,
                (payload, context) -> PartyHud.members = payload.members());

        ClientPlayNetworking.registerGlobalReceiver(BoardPayload.TYPE,
                (payload, context) -> context.client().gui.setScreen(new BoardScreen(payload)));

        ClientPlayNetworking.registerGlobalReceiver(LobbyPayload.TYPE,
                (payload, context) -> LobbyScreen.receive(context.client(), payload));
        ClientPlayConnectionEvents.DISCONNECT.register((listener, client) -> PartyHud.members = List.of());

        ClientPlayNetworking.registerGlobalReceiver(MapPayload.TYPE,
                (payload, context) -> DungeonMapHud.map = payload);
        ClientPlayConnectionEvents.DISCONNECT.register((listener, client) -> DungeonMapHud.map = MapPayload.EMPTY);

        ClientPlayNetworking.registerGlobalReceiver(ClearPayload.TYPE,
                (payload, context) -> pendingClear = payload);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (pendingClear != null && client.player != null && client.gui.screen() == null) {
                client.gui.setScreen(new ClearScreen(pendingClear));
                pendingClear = null;
            }
        });
    }
}