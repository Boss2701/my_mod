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
    private final ModelPart tongue;
    private final ModelPart fore;
    private final ModelPart hand;
    private final ModelPart[] thighs = new ModelPart[2];
    private final ModelPart[] shins = new ModelPart[2];
    private final ModelPart[] arms = new ModelPart[2];

    public MonstrumModel(ModelPart root) {
        super(root);
        hips = root.getChild("hips");
        torso = hips.getChild("torso");
        head = torso.getChild("head");
        jaw = head.getChild("jaw");
        tongue = jaw.getChild("tongue");
        thighs[0] = hips.getChild("thigh_l");
        thighs[1] = hips.getChild("thigh_r");
        shins[0] = thighs[0].getChild("shin_l");
        shins[1] = thighs[1].getChild("shin_r");
        arms[0] = torso.getChild("arm_l");
        arms[1] = torso.getChild("arm_r");
        fore = arms[1].getChild("fore_r");
        hand = fore.getChild("hand_r");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition hips = root.addOrReplaceChild("hips", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3F, -2F, -2F, 6F, 4F, 4F),
                PartPose.offsetAndRotation(0F, -6F, 0F, 0F, 0F, 0F));
        PartDefinition thigh_l = hips.addOrReplaceChild("thigh_l", CubeListBuilder.create()
                .texOffs(20, 0).addBox(-1.5F, 0F, -1.5F, 3F, 15F, 3F),
                PartPose.offsetAndRotation(2F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition shin_l = thigh_l.addOrReplaceChild("shin_l", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-1F, 0F, -1F, 2F, 14F, 2F)
                .texOffs(40, 0).addBox(-1.5F, 13F, -4F, 3F, 2F, 5F),
                PartPose.offsetAndRotation(0F, 15F, 0F, 0F, 0F, 0F));
        PartDefinition thigh_r = hips.addOrReplaceChild("thigh_r", CubeListBuilder.create()
                .texOffs(56, 0).addBox(-1.5F, 0F, -1.5F, 3F, 15F, 3F),
                PartPose.offsetAndRotation(-2F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition shin_r = thigh_r.addOrReplaceChild("shin_r", CubeListBuilder.create()
                .texOffs(68, 0).addBox(-1F, 0F, -1F, 2F, 14F, 2F)
                .texOffs(76, 0).addBox(-1.5F, 13F, -4F, 3F, 2F, 5F),
                PartPose.offsetAndRotation(0F, 15F, 0F, 0F, 0F, 0F));
        PartDefinition torso = hips.addOrReplaceChild("torso", CubeListBuilder.create()
                .texOffs(92, 0).addBox(-2F, -9F, -1.5F, 4F, 9F, 3F)
                .texOffs(106, 0).addBox(-3F, -14F, -2F, 6F, 6F, 4F)
                .texOffs(126, 0).addBox(-4F, -19F, -2.5F, 8F, 6F, 5F)
                .texOffs(152, 0).addBox(-3F, -21F, -2F, 6F, 2F, 5F)
                .texOffs(174, 0).addBox(-1.5F, -25F, -1.5F, 3F, 6F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition head = torso.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(186, 0).addBox(-3F, -10F, -3.5F, 6F, 10F, 6F)
                .texOffs(210, 0).addBox(-1.1F, -5.1F, -3.65F, 0.5F, 1.1F, 0.2F)
                .texOffs(212, 0).addBox(-0.2F, -5.3F, -3.65F, 0.5F, 0.8F, 0.2F)
                .texOffs(214, 0).addBox(0.7F, -5.1F, -3.65F, 0.5F, 1.2F, 0.2F)
                .texOffs(216, 0).addBox(-0.7F, -1.5F, -3.65F, 0.5F, 0.8F, 0.2F)
                .texOffs(218, 0).addBox(0.3F, -1.7F, -3.65F, 0.5F, 0.9F, 0.2F),
                PartPose.offsetAndRotation(0F, -24F, -0.5F, -0.1F, 0F, 0.1F));
        PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(220, 0).addBox(-2F, 0F, -3.3F, 4F, 2F, 3F),
                PartPose.offsetAndRotation(0F, -1F, 0F, 0.12F, 0F, 0F));
        PartDefinition tongue = jaw.addOrReplaceChild("tongue", CubeListBuilder.create()
                .texOffs(234, 0).addBox(-1F, -0.5F, -7F, 2F, 1F, 7F),
                PartPose.offsetAndRotation(0F, 0F, -1F, 0F, 0F, 0F));
        PartDefinition arm_l = torso.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(0, 18).addBox(-1.5F, -9F, -1.5F, 3F, 10F, 3F)
                .texOffs(12, 18).addBox(-1F, -17F, -1F, 2F, 9F, 2F),
                PartPose.offsetAndRotation(3.8F, -17F, 0F, 0F, 0F, 0.85F));
        PartDefinition fore_l = arm_l.addOrReplaceChild("fore_l", CubeListBuilder.create()
                .texOffs(20, 18).addBox(-1F, -1F, -1F, 2F, 13F, 2F)
                .texOffs(28, 18).addBox(-1.5F, 11F, -1.5F, 3F, 8F, 3F),
                PartPose.offsetAndRotation(0F, -16F, 0F, 0F, 0F, -1.0F));
        PartDefinition hand_l = fore_l.addOrReplaceChild("hand_l", CubeListBuilder.create()
                .texOffs(40, 18).addBox(-2F, 0F, -1F, 4F, 5F, 2F)
                .texOffs(52, 18).addBox(-2F, 5F, -0.5F, 0.8F, 7F, 0.8F)
                .texOffs(56, 18).addBox(-0.4F, 5F, -0.5F, 0.8F, 9F, 0.8F)
                .texOffs(60, 18).addBox(1.2F, 5F, -0.5F, 0.8F, 7F, 0.8F),
                PartPose.offsetAndRotation(0F, 18F, 0F, 0F, 0F, 0F));
        PartDefinition arm_r = torso.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(64, 18).addBox(-1.5F, -9F, -1.5F, 3F, 10F, 3F)
                .texOffs(76, 18).addBox(-1F, -17F, -1F, 2F, 9F, 2F),
                PartPose.offsetAndRotation(-3.8F, -17F, 0F, 0F, 0F, -0.85F));
        PartDefinition fore_r = arm_r.addOrReplaceChild("fore_r", CubeListBuilder.create()
                .texOffs(84, 18).addBox(-1F, -1F, -1F, 2F, 13F, 2F)
                .texOffs(92, 18).addBox(-1.5F, 11F, -1.5F, 3F, 8F, 3F),
                PartPose.offsetAndRotation(0F, -16F, 0F, 0F, 0F, 1.0F));
        PartDefinition hand_r = fore_r.addOrReplaceChild("hand_r", CubeListBuilder.create()
                .texOffs(104, 18).addBox(-2F, 0F, -1F, 4F, 5F, 2F)
                .texOffs(116, 18).addBox(-2F, 5F, -0.5F, 0.8F, 7F, 0.8F)
                .texOffs(120, 18).addBox(-0.4F, 5F, -0.5F, 0.8F, 9F, 0.8F)
                .texOffs(124, 18).addBox(1.2F, 5F, -0.5F, 0.8F, 7F, 0.8F),
                PartPose.offsetAndRotation(0F, 18F, 0F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, 256, 256);
    }

    @Override
    public void setupAnim(MonstrumRenderState state) {
        super.setupAnim(state);
        float bend = state.bend;
        // приседает и наклоняется, чтобы пролезть
        float thigh = 1.3F * bend;
        float knee = 2.4F * bend;
        float hipHeight = 15.0F * Mth.cos(thigh) + 15.0F * Mth.cos(knee - thigh);
        hips.y = 24.0F - hipHeight;
        torso.xRot = 0.12F + 1.4F * bend;
        head.xRot -= 1.3F * bend;
        float walk = state.walkAnimationSpeed;
        for (int i = 0; i < 2; i++) {
            float swing = Mth.cos(state.walkAnimationPos * 0.5F + i * Mth.PI) * walk;
            thighs[i].xRot = -thigh + swing * 0.7F;
            shins[i].xRot = knee + Math.max(0.0F, -swing) * 0.6F;
            arms[i].xRot = -torso.xRot * 0.7F - swing * 0.4F + Mth.sin(state.ageInTicks * 0.08F + i) * 0.05F;
        }
        head.zRot += Mth.sin(state.ageInTicks * 0.9F) * 0.04F;
        if (state.chasing) {
            // в погоне разевает пасть, тянет руки вперёд и дёргает головой
            jaw.xRot += 0.55F + Mth.sin(state.ageInTicks * 1.7F) * 0.12F;
            arms[0].xRot -= 0.9F;
            arms[1].xRot -= 0.9F;
            head.zRot += Mth.sin(state.ageInTicks * 2.1F) * 0.14F;
        }
        tongue.visible = state.licking;
        if (state.licking) {
            // подносит когти к пасти и слизывает кровь
            float lick = Mth.sin(state.ageInTicks * 0.55F);
            arms[1].xRot = -0.222F;
            arms[1].yRot = 2.99F;
            arms[1].zRot = -2.163F;
            fore.xRot = 2.37F;
            fore.zRot = 3.109F;
            hand.xRot = 0.94F + lick * 0.12F;
            hand.zRot = -0.982F;
            head.xRot += 0.3F + lick * 0.18F;
            jaw.xRot += 0.25F;
            tongue.z += lick * 2.5F;
        }
    }
}
