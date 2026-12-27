package net.eeebsiekat.dungeonry.client.render.entity;

import net.eeebsiekat.dungeonry.Dungeonry;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public class PracticeDummyModel extends EntityModel<PracticeDummyRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Dungeonry.id("practice_dummy"), "main");

    private final ModelPart waist;
    private final ModelPart head;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightArmSlim;
    private final ModelPart leftArmSlim;

    public PracticeDummyModel(ModelPart root, boolean postOnly) {
        super(root);
        waist = root.getChild("waist");
        head = waist.getChild("head");
        rightArm = waist.getChild("right_arm");
        leftArm = waist.getChild("left_arm");
        rightArmSlim = waist.getChild("right_arm_slim");
        leftArmSlim = waist.getChild("left_arm_slim");
        waist.visible = !postOnly;
        root.getChild("post").visible = postOnly;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition waist = root.addOrReplaceChild("waist", CubeListBuilder.create(), PartPose.offset(0, 12, 0));
        CubeDeformation outer = new CubeDeformation(0.25F);

        waist.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4, -8, -4, 8, 8, 8)
                        .texOffs(32, 0).addBox(-4, -8, -4, 8, 8, 8, new CubeDeformation(0.5F)),
                PartPose.offset(0, -12, 0));
        waist.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(16, 16).addBox(-4, 0, -2, 8, 12, 4)
                        .texOffs(16, 32).addBox(-4, 0, -2, 8, 12, 4, outer),
                PartPose.offset(0, -12, 0));

        waist.addOrReplaceChild("right_arm", CubeListBuilder.create()
                        .texOffs(40, 16).addBox(-3, -2, -2, 4, 12, 4)
                        .texOffs(40, 32).addBox(-3, -2, -2, 4, 12, 4, outer),
                PartPose.offset(-5, -10, 0));
        waist.addOrReplaceChild("left_arm", CubeListBuilder.create()
                        .texOffs(32, 48).addBox(-1, -2, -2, 4, 12, 4)
                        .texOffs(48, 48).addBox(-1, -2, -2, 4, 12, 4, outer),
                PartPose.offset(5, -10, 0));
        waist.addOrReplaceChild("right_arm_slim", CubeListBuilder.create()
                        .texOffs(40, 16).addBox(-2, -2, -2, 3, 12, 4)
                        .texOffs(40, 32).addBox(-2, -2, -2, 3, 12, 4, outer),
                PartPose.offset(-5, -10, 0));
        waist.addOrReplaceChild("left_arm_slim", CubeListBuilder.create()
                        .texOffs(32, 48).addBox(-1, -2, -2, 3, 12, 4)
                        .texOffs(48, 48).addBox(-1, -2, -2, 3, 12, 4, outer),
                PartPose.offset(5, -10, 0));

        root.addOrReplaceChild("post", CubeListBuilder.create().texOffs(19, 48).addBox(-1, -2, -1, 2, 14, 2),
                PartPose.offset(-0.1F, 12, 0));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(PracticeDummyRenderState state) {
        super.setupAnim(state);
        waist.xRot = state.torsoPitch;
        waist.zRot = state.torsoRoll;
        head.xRot = state.headPitch;
        head.zRot = state.headRoll;

        rightArm.visible = leftArm.visible = !state.slim;
        rightArmSlim.visible = leftArmSlim.visible = state.slim;

        rightArm.xRot = rightArmSlim.xRot = state.armSwing;
        leftArm.xRot = leftArmSlim.xRot = state.armSwing;
        rightArm.zRot = rightArmSlim.zRot = Math.abs(state.armFlail);
        leftArm.zRot = leftArmSlim.zRot = -Math.abs(state.armFlail);
    }
}