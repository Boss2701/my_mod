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

public class MonstrumModel extends EntityModel<MonstrumRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(HollowMod.MODID, "monster"), "main");
    private final ModelPart hips;
    private final ModelPart torso;
    private final ModelPart head;
    private final ModelPart[] thighs = new ModelPart[2];
    private final ModelPart[] shins = new ModelPart[2];
    private final ModelPart[] arms = new ModelPart[2];

    public MonstrumModel(ModelPart root) {
        super(root);
        hips = root.getChild("hips");
        torso = hips.getChild("torso");
        head = torso.getChild("head");
        thighs[0] = hips.getChild("thigh_l");
        thighs[1] = hips.getChild("thigh_r");
        shins[0] = thighs[0].getChild("shin_l");
        shins[1] = thighs[1].getChild("shin_r");
        arms[0] = torso.getChild("arm_l");
        arms[1] = torso.getChild("arm_r");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition hips = root.addOrReplaceChild("hips", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, -24F, 0F, 0F, 0F, 0F));
        PartDefinition thigh_l = hips.addOrReplaceChild("thigh_l", CubeListBuilder.create().texOffs(94, 0).addBox(-2F, 0F, -2F, 4F, 24F, 4F),
                PartPose.offsetAndRotation(3F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition shin_l = thigh_l.addOrReplaceChild("shin_l", CubeListBuilder.create().texOffs(110, 0).addBox(-1.5F, 0F, -1.5F, 3F, 24F, 3F),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        PartDefinition thigh_r = hips.addOrReplaceChild("thigh_r", CubeListBuilder.create().texOffs(94, 0).addBox(-2F, 0F, -2F, 4F, 24F, 4F),
                PartPose.offsetAndRotation(-3F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition shin_r = thigh_r.addOrReplaceChild("shin_r", CubeListBuilder.create().texOffs(110, 0).addBox(-1.5F, 0F, -1.5F, 3F, 24F, 3F),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        PartDefinition torso = hips.addOrReplaceChild("torso", CubeListBuilder.create().texOffs(68, 0).addBox(-4F, -22F, -2.5F, 8F, 22F, 5F).texOffs(52, 0).addBox(-2F, -32F, -2F, 4F, 12F, 4F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition head = torso.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-7F, -19F, -7F, 14F, 19F, 12F),
                PartPose.offsetAndRotation(0F, -30F, 0F, 0.12F, 0F, 0F));
        PartDefinition arm_l = torso.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(122, 0).addBox(-1.5F, -24F, -1.5F, 3F, 24F, 3F),
                PartPose.offsetAndRotation(4F, -19F, 0F, 0F, 0F, 0.75F));
        PartDefinition fore_l = arm_l.addOrReplaceChild("fore_l", CubeListBuilder.create().texOffs(134, 0).addBox(-1.5F, 0F, -1.5F, 3F, 44F, 3F).texOffs(146, 0).addBox(-2.5F, 42F, -2F, 2F, 8F, 2F).texOffs(146, 0).addBox(0.5F, 42F, 0F, 2F, 8F, 2F),
                PartPose.offsetAndRotation(0F, -23F, 0F, 0F, 0F, -0.95F));
        PartDefinition arm_r = torso.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(122, 0).addBox(-1.5F, -24F, -1.5F, 3F, 24F, 3F),
                PartPose.offsetAndRotation(-4F, -19F, 0F, 0F, 0F, -0.75F));
        PartDefinition fore_r = arm_r.addOrReplaceChild("fore_r", CubeListBuilder.create().texOffs(134, 0).addBox(-1.5F, 0F, -1.5F, 3F, 44F, 3F).texOffs(146, 0).addBox(-2.5F, 42F, -2F, 2F, 8F, 2F).texOffs(146, 0).addBox(0.5F, 42F, 0F, 2F, 8F, 2F),
                PartPose.offsetAndRotation(0F, -23F, 0F, 0F, 0F, 0.95F));
        return LayerDefinition.create(mesh, 256, 128);
    }

    @Override
    public void setupAnim(MonstrumRenderState state) {
        super.setupAnim(state);
        float bend = state.bend;
        // приседает и наклоняется, чтобы пролезть
        float thigh = 1.3F * bend;
        float knee = 2.4F * bend;
        float hipHeight = 24.0F * Mth.cos(thigh) + 24.0F * Mth.cos(knee - thigh);
        hips.y = 24.0F - hipHeight;
        torso.xRot = 0.1F + 1.45F * bend;
        head.xRot -= 1.3F * bend;
        float walk = state.walkAnimationSpeed;
        for (int i = 0; i < 2; i++) {
            float swing = Mth.cos(state.walkAnimationPos * 0.5F + i * Mth.PI) * walk;
            thighs[i].xRot = -thigh + swing * 0.7F;
            shins[i].xRot = knee + Math.max(0.0F, -swing) * 0.6F;
            arms[i].xRot = -torso.xRot * 0.7F - swing * 0.4F + Mth.sin(state.ageInTicks * 0.08F + i) * 0.05F;
        }
        head.zRot = Mth.sin(state.ageInTicks * 0.9F) * 0.06F;
    }
}
