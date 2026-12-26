package ru.boss2701.hollow;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class GirlModel extends EntityModel<GirlRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(HollowMod.MODID, "girl"), "main");
    private final ModelPart halfL;
    private final ModelPart halfR;

    public GirlModel(ModelPart root) {
        super(root);
        halfL = root.getChild("half_l");
        halfR = root.getChild("half_r");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition half_l = root.addOrReplaceChild("half_l", CubeListBuilder.create()
                .texOffs(80, 0).addBox(0F, -12F, -2F, 4F, 12F, 4F),
                PartPose.offsetAndRotation(0F, 12F, 0F, 0F, 0F, 0F));
        PartDefinition head_l = half_l.addOrReplaceChild("head_l", CubeListBuilder.create()
                .texOffs(0, 0).addBox(0F, -8F, -4F, 4F, 8F, 8F)
                .texOffs(24, 0).addBox(0F, -9F, -4.5F, 5F, 1F, 9F)
                .texOffs(52, 0).addBox(4F, -8F, -3.5F, 1F, 11F, 8F)
                .texOffs(70, 0).addBox(0F, -8F, 4F, 4F, 15F, 1F),
                PartPose.offsetAndRotation(0F, -12F, 0F, 0F, 0F, 0F));
        PartDefinition leg_l = half_l.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(96, 0).addBox(0F, 0F, -2F, 4F, 11F, 4F)
                .texOffs(0, 19).addBox(0F, 10F, -3F, 4F, 2F, 5F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition arm_l = half_l.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(18, 19).addBox(0F, 0F, -1.5F, 3F, 12F, 3F),
                PartPose.offsetAndRotation(4F, -12F, 0F, 0F, 0F, -0.07F));
        PartDefinition half_r = root.addOrReplaceChild("half_r", CubeListBuilder.create()
                .texOffs(110, 19).addBox(-4F, -12F, -2F, 4F, 12F, 4F),
                PartPose.offsetAndRotation(0F, 12F, 0F, 0F, 0F, 0F));
        PartDefinition head_r = half_r.addOrReplaceChild("head_r", CubeListBuilder.create()
                .texOffs(30, 19).addBox(-4F, -8F, -4F, 4F, 8F, 8F)
                .texOffs(54, 19).addBox(-5F, -9F, -4.5F, 5F, 1F, 9F)
                .texOffs(82, 19).addBox(-5F, -8F, -3.5F, 1F, 11F, 8F)
                .texOffs(100, 19).addBox(-4F, -8F, 4F, 4F, 15F, 1F),
                PartPose.offsetAndRotation(0F, -12F, 0F, 0F, 0F, 0F));
        PartDefinition leg_r = half_r.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(0, 38).addBox(-4F, 0F, -2F, 4F, 11F, 4F)
                .texOffs(16, 38).addBox(-4F, 10F, -3F, 4F, 2F, 5F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition arm_r = half_r.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(34, 38).addBox(-3F, 0F, -1.5F, 3F, 12F, 3F),
                PartPose.offsetAndRotation(-4F, -12F, 0F, 0F, 0F, 0.07F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(GirlRenderState state) {
        super.setupAnim(state);
        // половины расходятся в стороны
        float split = state.split;
        halfL.zRot += split * 0.9F;
        halfR.zRot -= split * 0.9F;
        halfL.x += split * 6.0F;
        halfR.x -= split * 6.0F;
        // пока целая, дрожит
        float shake = Mth.sin(state.ageInTicks * 2.3F) * state.shake * 0.6F;
        halfL.x += shake;
        halfR.x += shake;
    }
}
