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
    private final ModelPart jaw;
    private final ModelPart[] thighs = new ModelPart[2];
    private final ModelPart[] shins = new ModelPart[2];
    private final ModelPart[] arms = new ModelPart[2];

    public MonstrumModel(ModelPart root) {
        super(root);
        hips = root.getChild("hips");
        torso = hips.getChild("torso");
        head = torso.getChild("head");
        jaw = head.getChild("jaw");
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
        PartDefinition hips = root.addOrReplaceChild("hips", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4F, -2F, -2F, 8F, 5F, 4F),
                PartPose.offsetAndRotation(0F, -24F, 0F, 0F, 0F, 0F));
        PartDefinition thigh_l = hips.addOrReplaceChild("thigh_l", CubeListBuilder.create()
                .texOffs(24, 0).addBox(-1.5F, 0F, -1.5F, 3F, 23F, 3F)
                .texOffs(36, 0).addBox(-2F, 21F, -2.5F, 4F, 4F, 5F),
                PartPose.offsetAndRotation(3F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition shin_l = thigh_l.addOrReplaceChild("shin_l", CubeListBuilder.create()
                .texOffs(54, 0).addBox(-1F, 0F, -1F, 2F, 23F, 2F)
                .texOffs(62, 0).addBox(-2F, 22F, -5F, 4F, 2F, 7F),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        PartDefinition thigh_r = hips.addOrReplaceChild("thigh_r", CubeListBuilder.create()
                .texOffs(84, 0).addBox(-1.5F, 0F, -1.5F, 3F, 23F, 3F)
                .texOffs(96, 0).addBox(-2F, 21F, -2.5F, 4F, 4F, 5F),
                PartPose.offsetAndRotation(-3F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition shin_r = thigh_r.addOrReplaceChild("shin_r", CubeListBuilder.create()
                .texOffs(114, 0).addBox(-1F, 0F, -1F, 2F, 23F, 2F)
                .texOffs(122, 0).addBox(-2F, 22F, -5F, 4F, 2F, 7F),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        PartDefinition torso = hips.addOrReplaceChild("torso", CubeListBuilder.create()
                .texOffs(144, 0).addBox(-1.5F, -11F, -1F, 3F, 11F, 3F)
                .texOffs(156, 0).addBox(-4.5F, -22F, -3F, 9F, 12F, 6F)
                .texOffs(186, 0).addBox(-5.5F, -23F, -2F, 11F, 3F, 4F)
                .texOffs(216, 0).addBox(-0.5F, -21F, 3F, 1F, 2F, 3F)
                .texOffs(224, 0).addBox(-0.5F, -17F, 3F, 1F, 2F, 3F)
                .texOffs(232, 0).addBox(-0.5F, -13F, 3F, 1F, 2F, 3F)
                .texOffs(240, 0).addBox(-0.5F, -9F, 2F, 1F, 2F, 2F)
                .texOffs(246, 0).addBox(-0.5F, -5F, 2F, 1F, 2F, 2F)
                .texOffs(0, 26).addBox(-1.5F, -32F, -1.5F, 3F, 10F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition head = torso.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(12, 26).addBox(-6F, -16F, -7F, 12F, 14F, 11F)
                .texOffs(58, 26).addBox(-5F, -18F, -6F, 10F, 2F, 9F)
                .texOffs(96, 26).addBox(-3.5F, -4F, -7.6F, 1F, 3F, 1F)
                .texOffs(100, 26).addBox(-1.8F, -4F, -7.6F, 1F, 2F, 1F)
                .texOffs(104, 26).addBox(0F, -4F, -7.6F, 1F, 2F, 1F)
                .texOffs(108, 26).addBox(1.8F, -4F, -7.6F, 1F, 3F, 1F)
                .texOffs(112, 26).addBox(3F, -4F, -7.6F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(0F, -31F, 0F, 0.14F, 0F, 0F));
        PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(116, 26).addBox(-5F, 0F, -9F, 10F, 3F, 9F)
                .texOffs(154, 26).addBox(-4F, -2F, -8.8F, 1F, 2F, 1F)
                .texOffs(158, 26).addBox(-2F, -2F, -8.8F, 1F, 2F, 1F)
                .texOffs(162, 26).addBox(1F, -2F, -8.8F, 1F, 2F, 1F)
                .texOffs(166, 26).addBox(3F, -2F, -8.8F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(0F, -3F, 2F, 0.25F, 0F, 0F));
        PartDefinition arm_l = torso.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(170, 26).addBox(-1.5F, -23F, -1.5F, 3F, 24F, 3F)
                .texOffs(182, 26).addBox(-2F, -25F, -2F, 4F, 4F, 4F),
                PartPose.offsetAndRotation(5F, -21F, 0F, 0F, 0F, 0.8F));
        PartDefinition fore_l = arm_l.addOrReplaceChild("fore_l", CubeListBuilder.create()
                .texOffs(198, 26).addBox(-1F, 0F, -1F, 2F, 40F, 2F)
                .texOffs(206, 26).addBox(-2F, 39F, -1.5F, 4F, 5F, 3F)
                .texOffs(220, 26).addBox(-2F, 44F, -1.5F, 1F, 11F, 1F)
                .texOffs(224, 26).addBox(-0.5F, 44F, -1F, 1F, 13F, 1F)
                .texOffs(228, 26).addBox(1F, 44F, -1.5F, 1F, 11F, 1F)
                .texOffs(232, 26).addBox(-0.5F, 44F, 1F, 1F, 8F, 1F),
                PartPose.offsetAndRotation(0F, -23F, 0F, 0F, 0F, -1.0F));
        PartDefinition arm_r = torso.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(236, 26).addBox(-1.5F, -23F, -1.5F, 3F, 24F, 3F)
                .texOffs(0, 68).addBox(-2F, -25F, -2F, 4F, 4F, 4F),
                PartPose.offsetAndRotation(-5F, -21F, 0F, 0F, 0F, -0.8F));
        PartDefinition fore_r = arm_r.addOrReplaceChild("fore_r", CubeListBuilder.create()
                .texOffs(16, 68).addBox(-1F, 0F, -1F, 2F, 40F, 2F)
                .texOffs(24, 68).addBox(-2F, 39F, -1.5F, 4F, 5F, 3F)
                .texOffs(38, 68).addBox(-2F, 44F, -1.5F, 1F, 11F, 1F)
                .texOffs(42, 68).addBox(-0.5F, 44F, -1F, 1F, 13F, 1F)
                .texOffs(46, 68).addBox(1F, 44F, -1.5F, 1F, 11F, 1F)
                .texOffs(50, 68).addBox(-0.5F, 44F, 1F, 1F, 8F, 1F),
                PartPose.offsetAndRotation(0F, -23F, 0F, 0F, 0F, 1.0F));
        return LayerDefinition.create(mesh, 256, 256);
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
        if (state.chasing) {
            // в погоне разевает пасть, тянет руки вперёд и дёргает головой
            jaw.xRot += 0.55F + Mth.sin(state.ageInTicks * 1.7F) * 0.12F;
            arms[0].xRot -= 0.9F;
            arms[1].xRot -= 0.9F;
            head.zRot = Mth.sin(state.ageInTicks * 2.1F) * 0.16F;
        }
    }
}
