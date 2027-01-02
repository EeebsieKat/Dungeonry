package net.eeebsiekat.dungeonry.client.render.block;

import com.mojang.blaze3d.vertex.PoseStack;
import net.eeebsiekat.dungeonry.Dungeonry;
import org.joml.Quaternionf;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

import net.eeebsiekat.dungeonry.block.custom.LootChestBlock;
import net.eeebsiekat.dungeonry.block.entity.LootChestBlockEntity;

public class LootChestRenderer implements BlockEntityRenderer<LootChestBlockEntity, LootChestRenderState> {
    private static final Identifier[] TEXTURES = {
            Identifier.fromNamespaceAndPath(Dungeonry.MOD_ID, "textures/entity/chest/t1.png"),
            Identifier.fromNamespaceAndPath(Dungeonry.MOD_ID, "textures/entity/chest/t2.png"),
            Identifier.fromNamespaceAndPath(Dungeonry.MOD_ID, "textures/entity/chest/t3.png")
    };

    private final LootChestModel model;

    public LootChestRenderer(BlockEntityRendererProvider.Context context) {
        model = new LootChestModel(context.bakeLayer(LootChestModel.LAYER));
    }

    @Override
    public LootChestRenderState createRenderState() {
        return new LootChestRenderState();
    }

    @Override
    public void extractRenderState(LootChestBlockEntity chest, LootChestRenderState state, float partialTick,
                                   Vec3 camera, ModelFeatureRenderer.CrumblingOverlay breaking) {
        BlockEntityRenderer.super.extractRenderState(chest, state, partialTick, camera, breaking);
        state.facing = chest.getBlockState().getValue(LootChestBlock.FACING);
        state.openness = chest.openness(partialTick);

        if (chest.getBlockState().getBlock() instanceof LootChestBlock block) {
            state.tier = block.tier;
        }
    }

    @Override
    public void submit(LootChestRenderState state, PoseStack poseStack, SubmitNodeCollector collector,
                       CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.translate(0.5, 0, 0.5);
        poseStack.rotate(new Quaternionf().rotationY((float) Math.toRadians(-state.facing.toYRot())));
        poseStack.translate(-0.5, 0, -0.5);
        collector.submitModel(model, state, poseStack, model.renderType(TEXTURES[state.tier - 1]),
                state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        poseStack.popPose();
    }
}