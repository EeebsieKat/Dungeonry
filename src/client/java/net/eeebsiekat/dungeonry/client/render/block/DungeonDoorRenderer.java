package net.eeebsiekat.dungeonry.client.render.block;

import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import org.joml.Quaternionf;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

import net.eeebsiekat.badgelib.Badge;
import net.eeebsiekat.badgelib.client.BadgeText;
import net.eeebsiekat.dungeonry.block.custom.DungeonDoorBlock;
import net.eeebsiekat.dungeonry.block.entity.DungeonDoorBlockEntity;
import net.eeebsiekat.dungeonry.badge.DungeonBadges;
import net.eeebsiekat.dungeonry.Dungeonry;

public class DungeonDoorRenderer implements BlockEntityRenderer<DungeonDoorBlockEntity, DungeonDoorRenderState> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
            Dungeonry.MOD_ID, "textures/entity/dungeon_door.png");

    private final DungeonDoorModel model;

    public DungeonDoorRenderer(BlockEntityRendererProvider.Context context) {
        model = new DungeonDoorModel(context.bakeLayer(DungeonDoorModel.LAYER));
    }

    @Override
    public DungeonDoorRenderState createRenderState() {
        return new DungeonDoorRenderState();
    }

    @Override
    public void extractRenderState(DungeonDoorBlockEntity door, DungeonDoorRenderState state, float partialTick,
                                   Vec3 camera, ModelFeatureRenderer.CrumblingOverlay breaking) {
        BlockEntityRenderer.super.extractRenderState(door, state, partialTick, camera, breaking);
        state.facing = door.getBlockState().getValue(DungeonDoorBlock.FACING);
        state.openness = door.openness(partialTick);
        state.requiredLevel = door.requiredLevel();
        state.locked = door.isLocked();
        state.secondsLeft = door.secondsLeft();
    }

    @Override
    public void submit(DungeonDoorRenderState state, PoseStack poseStack, SubmitNodeCollector collector,
                       CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.translate(0.5, 1.5, 0.5);
        poseStack.rotate(new Quaternionf().rotationY((float) Math.toRadians(180 - state.facing.toYRot())));
        poseStack.scale(-1, -1, 1); // Entity models are built upside down
        collector.submitModel(model, state, poseStack, model.renderType(TEXTURE), state.lightCoords,
                OverlayTexture.NO_OVERLAY, 0);
        poseStack.popPose();

        Component card = BadgeText.build(List.of(
                new Badge(DungeonBadges.id("level_" + state.requiredLevel), 0xFFFFFF)));

        if (card != null) {
            poseStack.pushPose();
            poseStack.translate(0.5, 3.5, 0.5);
            poseStack.rotate(new Quaternionf().rotationY((float) Math.toRadians(-state.facing.toYRot())));
            poseStack.translate(0, 0, 0.52);
            poseStack.scale(0.08F, -0.08F, 0.08F);
            collector.submitText(poseStack, -Minecraft.getInstance().font.width(card) / 2.0F, -4,
                    card.getVisualOrderText(), false, Font.DisplayMode.POLYGON_OFFSET, state.lightCoords,
                    0xFFFFFFFF, 0, 0);
            poseStack.popPose();
        }
        if (state.locked) {
            Component lock = Component.literal("\uE006")
                    .withStyle(Style.EMPTY.withFont(new FontDescription.Resource(Dungeonry.id("badges"))));
            label(state, poseStack, collector, lock, 2.0, 0.12F);

            if (state.secondsLeft > 0) {
                String time = String.format("%d:%02d", state.secondsLeft / 60, state.secondsLeft % 60);
                label(state, poseStack, collector, Component.literal(time), 1.3, 0.06F);
            }
        }
    }

    private static void label(DungeonDoorRenderState state, PoseStack poseStack, SubmitNodeCollector collector,
                              Component text, double y, float scale) {
        poseStack.pushPose();
        poseStack.translate(0.5, y, 0.5);
        poseStack.rotate(new Quaternionf().rotationY((float) Math.toRadians(-state.facing.toYRot())));
        poseStack.translate(0, 0, 0.52);
        poseStack.scale(scale, -scale, scale);
        collector.submitText(poseStack, -Minecraft.getInstance().font.width(text) / 2.0F, -4,
                text.getVisualOrderText(), false, Font.DisplayMode.POLYGON_OFFSET, state.lightCoords,
                0xFFFFFFFF, 0, 0);
        poseStack.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }
}