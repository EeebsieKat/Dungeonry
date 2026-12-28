package net.eeebsiekat.dungeonry.client.render.entity;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import com.mojang.blaze3d.vertex.PoseStack;

import net.eeebsiekat.dungeonry.client.compat.EarsDummyLayer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.component.ResolvableProfile;

import net.eeebsiekat.dungeonry.Dungeonry;
import net.eeebsiekat.dungeonry.entity.custom.PracticeDummy;

public class PracticeDummyRenderer
        extends LivingEntityRenderer<PracticeDummy, PracticeDummyRenderState, PracticeDummyModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
            Dungeonry.MOD_ID, "textures/entity/practice_dummy.png");

    private final PlayerSkinRenderCache skinCache;
    private final Map<String, CompletableFuture<Optional<PlayerSkin>>> skins = new HashMap<>();

    public PracticeDummyRenderer(EntityRendererProvider.Context context) {
        super(context, new PracticeDummyModel(context.bakeLayer(PracticeDummyModel.LAYER), false), 0.4F);
        skinCache = context.getPlayerSkinRenderCache();
        addLayer(new PostLayer(this,
                new PracticeDummyModel(context.bakeLayer(PracticeDummyModel.LAYER), true)));
        if (FabricLoader.getInstance().isModLoaded("ears")) {
            addLayer(new EarsDummyLayer(this, context));
        }
    }

    private static final class PostLayer extends RenderLayer<PracticeDummyRenderState, PracticeDummyModel> {
        private final PracticeDummyModel post;

        PostLayer(RenderLayerParent<PracticeDummyRenderState, PracticeDummyModel> parent, PracticeDummyModel post) {
            super(parent);
            this.post = post;
        }

        @Override
        public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light,
                           PracticeDummyRenderState state, float yRot, float xRot) {
            if (!state.isInvisible) {
                collector.submitModel(post, state, poseStack, post.renderType(TEXTURE), light,
                        OverlayTexture.NO_OVERLAY, state.outlineColor);
            }
        }
    }

    @Override
    public Identifier getTextureLocation(PracticeDummyRenderState state) {
        return state.skin == null ? TEXTURE : state.skin;
    }

    @Override
    public PracticeDummyRenderState createRenderState() {
        return new PracticeDummyRenderState();
    }

    @Override
    public void extractRenderState(PracticeDummy dummy, PracticeDummyRenderState state, float partialTick) {
        super.extractRenderState(dummy, state, partialTick);
        state.torsoPitch = dummy.torsoPitch.get(partialTick);
        state.torsoRoll = dummy.torsoRoll.get(partialTick);
        state.headPitch = dummy.headPitch.get(partialTick);
        state.headRoll = dummy.headRoll.get(partialTick);
        state.armSwing = dummy.armSwing.get(partialTick);
        state.armFlail = dummy.armFlail.get(partialTick);

        PlayerSkin skin = skinFor(dummy);
        state.skin = skin == null ? null : skin.body().texturePath();
        state.slim = skin != null && skin.model() == PlayerModelType.SLIM;
        state.playerSkin = skin;
    }

    private PlayerSkin skinFor(PracticeDummy dummy) {
        if (!dummy.hasCustomName()) {
            return null;
        }

        String name = dummy.getCustomName().getString();

        if (!name.matches("[A-Za-z0-9_]{3,16}")) {
            return null;
        }

        PlayerSkin skin = skins.computeIfAbsent(name, key -> skinCache.lookup(ResolvableProfile.createUnresolved(key))
                        .thenApply(info -> info.map(PlayerSkinRenderCache.RenderInfo::playerSkin)))
                .getNow(Optional.empty())
                .orElse(null);

        return skin != null && skin.body() instanceof ClientAsset.DownloadedTexture ? skin : null;
    }

    @Override
    protected boolean shouldShowName(PracticeDummy dummy, double distanceSquared) {
        return dummy.hasCustomName();
    }
}