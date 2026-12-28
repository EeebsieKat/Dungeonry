package net.eeebsiekat.dungeonry.client.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Quaternionf;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;

import net.eeebsiekat.dungeonry.client.render.entity.PracticeDummyModel;
import net.eeebsiekat.dungeonry.client.render.entity.PracticeDummyRenderState;

public class EarsDummyLayer extends RenderLayer<PracticeDummyRenderState, PracticeDummyModel> {
    private static final Logger LOGGER = LoggerFactory.getLogger("dungeonry/ears");
    private static final float WAIST = 12.0F / 16.0F;

    private record Body(PlayerModel model, RenderLayer<AvatarRenderState, PlayerModel> ears) { }

    private final Body wide;
    private final Body slim;

    public EarsDummyLayer(RenderLayerParent<PracticeDummyRenderState, PracticeDummyModel> parent,
                          EntityRendererProvider.Context context) {
        super(parent);
        Body wideBody = null;
        Body slimBody = null;

        try {
            wideBody = createBody(context, false);
            slimBody = createBody(context, true);
        } catch (ReflectiveOperationException | LinkageError e) {
            LOGGER.warn("Couldn't hook into Ears, practice dummies won't show Ears features", e);
        }

        wide = wideBody;
        slim = slimBody;
    }

    @SuppressWarnings("unchecked")
    private static Body createBody(EntityRendererProvider.Context context, boolean slim)
            throws ReflectiveOperationException {
        AvatarRenderer<LocalPlayer> renderer = new AvatarRenderer<>(context, slim);
        Class<?> type = Class.forName("diy.y2k.five.kelvin.EarsLayerRenderer");
        RenderLayer<AvatarRenderState, PlayerModel> ears = (RenderLayer<AvatarRenderState, PlayerModel>)
                type.getConstructor(AvatarRenderer.class).newInstance(renderer);

        PlayerModel model = renderer.getModel();
        model.leftLeg.visible = false;
        model.rightLeg.visible = false;
        return new Body(model, ears);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light,
                       PracticeDummyRenderState state, float yRot, float xRot) {
        Body body = state.slim ? slim : wide;

        if (body == null || state.playerSkin == null || state.isInvisible) {
            return;
        }

        pose(body.model(), state);

        poseStack.pushPose();
        poseStack.translate(0.0F, WAIST, 0.0F);
        poseStack.rotate(new Quaternionf().rotationZYX(state.torsoRoll, 0.0F, state.torsoPitch));
        poseStack.translate(0.0F, -WAIST, 0.0F);
        body.ears().submit(poseStack, collector, light, avatarState(state, light), yRot, xRot);
        poseStack.popPose();
    }

    private static void pose(PlayerModel model, PracticeDummyRenderState state) {
        model.resetPose();
        model.head.xRot = state.headPitch;
        model.head.zRot = state.headRoll;
        model.rightArm.xRot = state.armSwing;
        model.leftArm.xRot = state.armSwing;
        model.rightArm.zRot = Math.abs(state.armFlail);
        model.leftArm.zRot = -Math.abs(state.armFlail);
    }

    private static AvatarRenderState avatarState(PracticeDummyRenderState state, int light) {
        AvatarRenderState avatar = new AvatarRenderState();
        avatar.skin = state.playerSkin;
        avatar.ageInTicks = state.ageInTicks;
        avatar.bodyRot = state.bodyRot;
        avatar.x = state.x;
        avatar.y = state.y;
        avatar.z = state.z;
        avatar.lightCoords = light;
        avatar.outlineColor = state.outlineColor;
        avatar.showHat = true;
        avatar.showJacket = true;
        avatar.showLeftSleeve = true;
        avatar.showRightSleeve = true;
        avatar.showLeftPants = true;
        avatar.showRightPants = true;
        return avatar;
    }
}