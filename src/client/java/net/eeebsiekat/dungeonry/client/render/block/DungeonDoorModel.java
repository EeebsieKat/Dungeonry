package net.eeebsiekat.dungeonry.client.render.block;

import net.eeebsiekat.dungeonry.Dungeonry;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.rendertype.RenderTypes;

public class DungeonDoorModel extends Model<DungeonDoorRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Dungeonry.id("dungeon_door"), "main");

    private final ModelPart left;
    private final ModelPart right;

    public DungeonDoorModel(ModelPart root) {
        super(root, RenderTypes::entityCutout);
        left = root.getChild("doors").getChild("left");
        right = root.getChild("doors").getChild("right");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("frame", CubeListBuilder.create()
                .texOffs(0, 32).addBox(-15, -48, 1, 15, 48, 14)
                .texOffs(58, 32).addBox(48, -48, 1, 15, 48, 14)
                .texOffs(0, 0).addBox(-16, -64, 0, 80, 16, 16), PartPose.offset(-24, 24, -8));

        PartDefinition doors = root.addOrReplaceChild("doors", CubeListBuilder.create(), PartPose.offset(0, 24, 0));
        // Pivots sit on the outer edges, where hinges would be
        doors.addOrReplaceChild("left", CubeListBuilder.create().texOffs(116, 32).addBox(-24, -24, -2, 24, 48, 4),
                PartPose.offset(24, -24, 0));
        doors.addOrReplaceChild("right", CubeListBuilder.create().texOffs(172, 32).addBox(0, -24, -2, 24, 48, 4),
                PartPose.offset(-24, -24, 0));

        return LayerDefinition.create(mesh, 256, 128);
    }

    @Override
    public void setupAnim(DungeonDoorRenderState state) {
        super.setupAnim(state);
        left.yRot = state.openness * 1.6F;
        right.yRot = -state.openness * 1.6F;
    }
}