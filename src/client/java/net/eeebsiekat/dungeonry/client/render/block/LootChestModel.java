package net.eeebsiekat.dungeonry.client.render.block;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.rendertype.RenderTypes;

import net.eeebsiekat.dungeonry.Dungeonry;

public class LootChestModel extends Model<LootChestRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Dungeonry.id("loot_chest"), "main");

    private final ModelPart lid;
    private final ModelPart lock;

    public LootChestModel(ModelPart root) {
        super(root, RenderTypes::entityCutout);
        lid = root.getChild("lid");
        lock = root.getChild("lock");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("bottom", CubeListBuilder.create().texOffs(0, 19).addBox(1, 0, 1, 14, 10, 14),
                PartPose.ZERO);
        root.addOrReplaceChild("lid", CubeListBuilder.create().texOffs(0, 0).addBox(1, 0, 0, 14, 5, 14),
                PartPose.offset(0, 9, 1));
        root.addOrReplaceChild("lock", CubeListBuilder.create().texOffs(0, 0).addBox(7, -2, 14, 2, 4, 1),
                PartPose.offset(0, 9, 1));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(LootChestRenderState state) {
        super.setupAnim(state);
        float eased = 1 - (float) Math.pow(1 - state.openness, 3);
        lid.xRot = -eased * (float) Math.PI / 2;
        lock.xRot = lid.xRot;
    }
}