package net.eeebsiekat.dungeonry.client.render.block;

import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Quaternionf;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import net.eeebsiekat.dungeonry.block.custom.WeaponRackBlock;
import net.eeebsiekat.dungeonry.block.entity.WeaponRackBlockEntity;
import net.eeebsiekat.dungeonry.item.ModItems;

public class WeaponRackRenderer implements BlockEntityRenderer<WeaponRackBlockEntity, WeaponRackRenderState> {
    private static final float[][] SLOTS = {
            {3.5F, -1.0F, 35},
            {9.2F, 3.0F, 35},
            {3.5F, 17.0F, -35},
            {9.2F, 13.0F, -35}
    };
    private static final float LIFT = 2.0F;

    public record Display(ItemDisplayContext context, Quaternionf turn, float scale, float x, float y, float z) {}

    private static final Display SPRITE = new Display(ItemDisplayContext.FIXED,
            new Quaternionf().rotationZ((float) Math.toRadians(45)), 1.3F, 8, 8, 8);

    private static final Map<Item, Display> OVERRIDES = Map.of(
            ModItems.SWORDBOARD, new Display(ItemDisplayContext.NONE,
                    new Quaternionf()
                            .rotationX((float) Math.PI)
                            .rotateY((float) Math.PI / 2)
                            .rotateZ((float) Math.PI / 2),
                    0.65F, 8, 0.8F, 6)
    );

    private final ItemModelResolver itemModels;

    public WeaponRackRenderer(BlockEntityRendererProvider.Context context) {
        itemModels = context.itemModelResolver();
    }

    @Override
    public WeaponRackRenderState createRenderState() {
        return new WeaponRackRenderState();
    }

    @Override
    public void extractRenderState(WeaponRackBlockEntity rack, WeaponRackRenderState state, float partialTick,
                                   Vec3 camera, ModelFeatureRenderer.CrumblingOverlay breaking) {
        BlockEntityRenderer.super.extractRenderState(rack, state, partialTick, camera, breaking);
        state.facing = rack.getBlockState().getValue(WeaponRackBlock.FACING);

        for (int i = 0; i < SLOTS.length; i++) {
            ItemStack stack = rack.get(i);
            state.displays[i] = OVERRIDES.getOrDefault(stack.getItem(), SPRITE);
            itemModels.updateForTopItem(state.items[i], stack, state.displays[i].context(),
                    rack.getLevel(), null, i);
        }
    }

    @Override
    public void submit(WeaponRackRenderState state, PoseStack poseStack, SubmitNodeCollector collector,
                       CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.translate(0.5, 0, 0.5);
        poseStack.rotate(new Quaternionf().rotationY((float) Math.toRadians(180 - state.facing.toYRot())));
        poseStack.translate(-0.5, 0, -0.5);

        for (int i = 0; i < SLOTS.length; i++) {
            Display display = state.displays[i];

            if (display == null) {
                continue;
            }

            poseStack.pushPose();
            poseStack.translate(0.5, SLOTS[i][0] / 16.0, SLOTS[i][1] / 16.0);
            poseStack.rotate(new Quaternionf().rotationX((float) Math.toRadians(SLOTS[i][2])));
            poseStack.translate(0, LIFT / 16.0, 0);

            if (i >= 2 && display != SPRITE) {
                poseStack.rotate(new Quaternionf().rotationY((float) Math.PI));
            }

            poseStack.rotate(display.turn());
            poseStack.scale(display.scale(), display.scale(), display.scale());
            poseStack.translate((8 - display.x()) / 16.0, (8 - display.y()) / 16.0, (8 - display.z()) / 16.0);
            state.items[i].submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            poseStack.popPose();
        }

        poseStack.popPose();
    }
}