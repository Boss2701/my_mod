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
        PartDefinition half_l = root.addOrReplaceChild("half_l", CubeListBuilder.create().texOffs(24, 0).addBox(0F, -12F, -2F, 4F, 12F, 4F),
                PartPose.offsetAndRotation(0F, 12F, 0F, 0F, 0F, 0F));
        PartDefinition head_l = half_l.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(0F, -8F, -4F, 4F, 8F, 8F).texOffs(68, 0).addBox(0F, -6F, 4F, 4F, 9F, 2F),
                PartPose.offsetAndRotation(0F, -12F, 0F, 0F, 0F, 0F));
        PartDefinition leg_l = half_l.addOrReplaceChild("leg", CubeListBuilder.create().texOffs(40, 0).addBox(0.5F, 0F, -2F, 3F, 12F, 4F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition arm_l = half_l.addOrReplaceChild("arm", CubeListBuilder.create().texOffs(54, 0).addBox(0F, 0F, -2F, 3F, 12F, 4F),
                PartPose.offsetAndRotation(4F, -12F, 0F, 0F, 0F, -0.06F));
        PartDefinition half_r = root.addOrReplaceChild("half_r", CubeListBuilder.create().texOffs(104, 0).addBox(-4F, -12F, -2F, 4F, 12F, 4F),
                PartPose.offsetAndRotation(0F, 12F, 0F, 0F, 0F, 0F));
        PartDefinition head_r = half_r.addOrReplaceChild("head", CubeListBuilder.create().texOffs(80, 0).addBox(-4F, -8F, -4F, 4F, 8F, 8F).texOffs(28, 16).addBox(-4F, -6F, 4F, 4F, 9F, 2F),
                PartPose.offsetAndRotation(0F, -12F, 0F, 0F, 0F, 0F));
        PartDefinition leg_r = half_r.addOrReplaceChild("leg", CubeListBuilder.create().texOffs(0, 16).addBox(-3.5F, 0F, -2F, 3F, 12F, 4F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition arm_r = half_r.addOrReplaceChild("arm", CubeListBuilder.create().texOffs(14, 16).addBox(-3F, 0F, -2F, 3F, 12F, 4F),
                PartPose.offsetAndRotation(-4F, -12F, 0F, 0F, 0F, 0.06F));
        return LayerDefinition.create(mesh, 128, 64);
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
