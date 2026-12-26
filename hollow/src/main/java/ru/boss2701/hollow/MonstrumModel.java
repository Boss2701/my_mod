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
                .texOffs(0, 0).addBox(-3F, -2F, -1.5F, 6F, 4F, 3F)
                .texOffs(18, 0).addBox(-4.5F, -4F, -1F, 2F, 5F, 2F)
                .texOffs(26, 0).addBox(2.5F, -4F, -1F, 2F, 5F, 2F),
                PartPose.offsetAndRotation(0F, -24F, 0F, 0F, 0F, 0F));
        PartDefinition thigh_l = hips.addOrReplaceChild("thigh_l", CubeListBuilder.create()
                .texOffs(34, 0).addBox(-1.5F, 0F, -1.5F, 3F, 13F, 3F)
                .texOffs(46, 0).addBox(-1F, 12F, -1F, 2F, 11F, 2F)
                .texOffs(54, 0).addBox(-1.5F, 22F, -3F, 3F, 3F, 4F),
                PartPose.offsetAndRotation(3F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition shin_l = thigh_l.addOrReplaceChild("shin_l", CubeListBuilder.create()
                .texOffs(68, 0).addBox(-1F, 0F, -1F, 2F, 23F, 2F)
                .texOffs(76, 0).addBox(-1.5F, 22F, -4F, 3F, 2F, 5F)
                .texOffs(92, 0).addBox(-2F, 23F, -8F, 1F, 1F, 4F)
                .texOffs(102, 0).addBox(-0.5F, 23F, -8F, 1F, 1F, 4F)
                .texOffs(112, 0).addBox(1F, 23F, -8F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        PartDefinition thigh_r = hips.addOrReplaceChild("thigh_r", CubeListBuilder.create()
                .texOffs(122, 0).addBox(-1.5F, 0F, -1.5F, 3F, 13F, 3F)
                .texOffs(134, 0).addBox(-1F, 12F, -1F, 2F, 11F, 2F)
                .texOffs(142, 0).addBox(-1.5F, 22F, -3F, 3F, 3F, 4F),
                PartPose.offsetAndRotation(-3F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition shin_r = thigh_r.addOrReplaceChild("shin_r", CubeListBuilder.create()
                .texOffs(156, 0).addBox(-1F, 0F, -1F, 2F, 23F, 2F)
                .texOffs(164, 0).addBox(-1.5F, 22F, -4F, 3F, 2F, 5F)
                .texOffs(180, 0).addBox(-2F, 23F, -8F, 1F, 1F, 4F)
                .texOffs(190, 0).addBox(-0.5F, 23F, -8F, 1F, 1F, 4F)
                .texOffs(200, 0).addBox(1F, 23F, -8F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        PartDefinition torso = hips.addOrReplaceChild("torso", CubeListBuilder.create()
                .texOffs(210, 0).addBox(-1F, -12F, 0F, 2F, 12F, 2F)
                .texOffs(218, 0).addBox(-1.5F, -10F, 0F, 3F, 1F, 3F)
                .texOffs(230, 0).addBox(-1.5F, -7F, 0F, 3F, 1F, 3F)
                .texOffs(242, 0).addBox(-1.5F, -4F, 0F, 3F, 1F, 3F)
                .texOffs(0, 25).addBox(-3.5F, -23F, 0F, 7F, 12F, 3F)
                .texOffs(20, 25).addBox(1.2F, -22F, -2F, 4.3F, 1F, 2F)
                .texOffs(33, 25).addBox(4.5F, -22F, 0F, 1F, 1F, 3F)
                .texOffs(41, 25).addBox(-5.5F, -21.4F, -2F, 4.8F, 1F, 2F)
                .texOffs(55, 25).addBox(-5.5F, -21.4F, 0F, 1F, 1F, 3F)
                .texOffs(63, 25).addBox(0.7F, -19F, -2F, 4.3F, 1F, 2F)
                .texOffs(76, 25).addBox(4F, -19F, 0F, 1F, 1F, 3F)
                .texOffs(84, 25).addBox(-5F, -18.4F, -2F, 3.8F, 1F, 2F)
                .texOffs(96, 25).addBox(-5F, -18.4F, 0F, 1F, 1F, 3F)
                .texOffs(104, 25).addBox(1.2F, -16F, -2F, 3.3F, 1F, 2F)
                .texOffs(115, 25).addBox(3.5F, -16F, 0F, 1F, 1F, 3F)
                .texOffs(123, 25).addBox(-4.5F, -15.4F, -2F, 3.8F, 1F, 2F)
                .texOffs(135, 25).addBox(-4.5F, -15.4F, 0F, 1F, 1F, 3F)
                .texOffs(143, 25).addBox(0.7F, -13F, -2F, 2.8F, 1F, 2F)
                .texOffs(153, 25).addBox(2.5F, -13F, 0F, 1F, 1F, 3F)
                .texOffs(161, 25).addBox(-3.5F, -12.4F, -2F, 2.3F, 1F, 2F)
                .texOffs(170, 25).addBox(-3.5F, -12.4F, 0F, 1F, 1F, 3F)
                .texOffs(178, 25).addBox(-0.5F, -23F, 3F, 1F, 2F, 3F)
                .texOffs(186, 25).addBox(-0.5F, -19F, 3F, 1F, 2F, 3F)
                .texOffs(194, 25).addBox(-0.5F, -15F, 3F, 1F, 2F, 3F)
                .texOffs(202, 25).addBox(-0.5F, -11F, 2F, 1F, 2F, 2F)
                .texOffs(208, 25).addBox(-0.5F, -7F, 2F, 1F, 2F, 2F)
                .texOffs(214, 25).addBox(-6F, -25F, -1F, 12F, 2F, 3F)
                .texOffs(244, 25).addBox(5F, -28F, 0F, 2F, 4F, 2F)
                .texOffs(0, 40).addBox(-6.5F, -26F, 0F, 2F, 2F, 2F)
                .texOffs(8, 40).addBox(-1F, -33F, -1.5F, 2F, 9F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition head = torso.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(16, 40).addBox(-3.5F, -9F, -5F, 7F, 10F, 7F)
                .texOffs(44, 40).addBox(-3F, -11F, -3.5F, 6F, 2F, 5F)
                .texOffs(66, 40).addBox(-4F, -6.5F, -5.4F, 8F, 1F, 1F)
                .texOffs(84, 40).addBox(-3F, 1F, -4.8F, 0.6F, 3F, 0.6F)
                .texOffs(87, 40).addBox(-1.8F, 1F, -4.8F, 0.6F, 1.5F, 0.6F)
                .texOffs(90, 40).addBox(-0.7F, 1F, -4.8F, 0.6F, 2.5F, 0.6F)
                .texOffs(93, 40).addBox(0.5F, 1F, -4.8F, 0.6F, 1.5F, 0.6F)
                .texOffs(96, 40).addBox(1.5F, 1F, -4.8F, 0.6F, 2F, 0.6F)
                .texOffs(99, 40).addBox(2.4F, 1F, -4.8F, 0.6F, 3.5F, 0.6F)
                .texOffs(102, 40).addBox(-4F, -10F, -2F, 0.6F, 17F, 0.6F)
                .texOffs(105, 40).addBox(-3.8F, -10F, 0.5F, 0.6F, 23F, 0.6F)
                .texOffs(108, 40).addBox(3.4F, -10F, -1F, 0.6F, 14F, 0.6F)
                .texOffs(111, 40).addBox(3.2F, -10F, 1F, 0.6F, 21F, 0.6F)
                .texOffs(114, 40).addBox(-1.5F, -10F, 2F, 0.6F, 19F, 0.6F)
                .texOffs(117, 40).addBox(1F, -10F, 2F, 0.6F, 25F, 0.6F),
                PartPose.offsetAndRotation(0F, -32F, -1F, -0.12F, 0F, 0.12F));
        PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(120, 40).addBox(-2.5F, 3F, -6F, 5F, 2F, 6F)
                .texOffs(142, 40).addBox(-3F, -1F, -2F, 1F, 6F, 2F)
                .texOffs(148, 40).addBox(2F, -1F, -2F, 1F, 6F, 2F)
                .texOffs(154, 40).addBox(-2.3F, 0.5F, -5.8F, 0.6F, 2.5F, 0.6F)
                .texOffs(157, 40).addBox(-1F, 1.5F, -5.8F, 0.6F, 1.5F, 0.6F)
                .texOffs(160, 40).addBox(0.4F, 1F, -5.8F, 0.6F, 2F, 0.6F)
                .texOffs(163, 40).addBox(1.7F, 0F, -5.8F, 0.6F, 3F, 0.6F),
                PartPose.offsetAndRotation(0F, 0F, 1F, 0.42F, 0F, 0F));
        PartDefinition tongue = jaw.addOrReplaceChild("tongue", CubeListBuilder.create()
                .texOffs(166, 40).addBox(-1F, -0.5F, -9F, 2F, 1F, 9F),
                PartPose.offsetAndRotation(0F, 3F, -2F, 0F, 0F, 0F));
        PartDefinition arm_l = torso.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(188, 40).addBox(-1F, -23F, -1F, 2F, 23F, 2F)
                .texOffs(196, 40).addBox(-1.5F, -2F, -1.5F, 3F, 3F, 3F)
                .texOffs(208, 40).addBox(-1.5F, -25F, -1.5F, 3F, 3F, 3F),
                PartPose.offsetAndRotation(5.5F, -23F, 0F, 0F, 0F, 0.75F));
        PartDefinition fore_l = arm_l.addOrReplaceChild("fore_l", CubeListBuilder.create()
                .texOffs(220, 40).addBox(-1F, 0F, -1F, 2F, 20F, 2F)
                .texOffs(228, 40).addBox(-0.5F, -5F, 0F, 1F, 5F, 1F),
                PartPose.offsetAndRotation(0F, -23F, 0F, 0F, 0F, -0.95F));
        PartDefinition hand_l = fore_l.addOrReplaceChild("hand_l", CubeListBuilder.create()
                .texOffs(232, 40).addBox(-1.5F, -1F, -1.5F, 3F, 20F, 3F)
                .texOffs(244, 40).addBox(-2F, 19F, -1F, 4F, 4F, 2F)
                .texOffs(0, 66).addBox(-2F, 23F, -1F, 0.8F, 8F, 0.8F)
                .texOffs(4, 66).addBox(-2F, 30F, -2.6F, 0.8F, 1F, 1.6F)
                .texOffs(9, 66).addBox(-0.7F, 23F, -0.5F, 0.8F, 10F, 0.8F)
                .texOffs(13, 66).addBox(-0.7F, 32F, -2.1F, 0.8F, 1F, 1.6F)
                .texOffs(18, 66).addBox(0.6F, 23F, -1F, 0.8F, 9F, 0.8F)
                .texOffs(22, 66).addBox(0.6F, 31F, -2.6F, 0.8F, 1F, 1.6F)
                .texOffs(27, 66).addBox(1.2F, 23F, 0.5F, 0.8F, 6F, 0.8F)
                .texOffs(31, 66).addBox(1.2F, 28F, -1.1F, 0.8F, 1F, 1.6F),
                PartPose.offsetAndRotation(0F, 20F, 0F, 0F, 0F, 0F));
        PartDefinition arm_r = torso.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(36, 66).addBox(-1F, -23F, -1F, 2F, 23F, 2F)
                .texOffs(44, 66).addBox(-1.5F, -2F, -1.5F, 3F, 3F, 3F)
                .texOffs(56, 66).addBox(-1.5F, -25F, -1.5F, 3F, 3F, 3F),
                PartPose.offsetAndRotation(-5.5F, -23F, 0F, 0F, 0F, -0.75F));
        PartDefinition fore_r = arm_r.addOrReplaceChild("fore_r", CubeListBuilder.create()
                .texOffs(68, 66).addBox(-1F, 0F, -1F, 2F, 20F, 2F)
                .texOffs(76, 66).addBox(-0.5F, -5F, 0F, 1F, 5F, 1F),
                PartPose.offsetAndRotation(0F, -23F, 0F, 0F, 0F, 0.95F));
        PartDefinition hand_r = fore_r.addOrReplaceChild("hand_r", CubeListBuilder.create()
                .texOffs(80, 66).addBox(-1.5F, -1F, -1.5F, 3F, 20F, 3F)
                .texOffs(92, 66).addBox(-2F, 19F, -1F, 4F, 4F, 2F)
                .texOffs(104, 66).addBox(-2F, 23F, -1F, 0.8F, 8F, 0.8F)
                .texOffs(108, 66).addBox(-2F, 30F, -2.6F, 0.8F, 1F, 1.6F)
                .texOffs(113, 66).addBox(-0.7F, 23F, -0.5F, 0.8F, 10F, 0.8F)
                .texOffs(117, 66).addBox(-0.7F, 32F, -2.1F, 0.8F, 1F, 1.6F)
                .texOffs(122, 66).addBox(0.6F, 23F, -1F, 0.8F, 9F, 0.8F)
                .texOffs(126, 66).addBox(0.6F, 31F, -2.6F, 0.8F, 1F, 1.6F)
                .texOffs(131, 66).addBox(1.2F, 23F, 0.5F, 0.8F, 6F, 0.8F)
                .texOffs(135, 66).addBox(1.2F, 28F, -1.1F, 0.8F, 1F, 1.6F),
                PartPose.offsetAndRotation(0F, 20F, 0F, 0F, 0F, 0F));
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
            arms[1].xRot = 0.439F;
            arms[1].yRot = 0.19F;
            arms[1].zRot = -2.488F;
            fore.xRot = -1.583F;
            fore.zRot = 3.066F;
            hand.xRot = -1.817F + lick * 0.12F;
            hand.zRot = -0.118F;
            head.xRot += 0.3F + lick * 0.18F;
            jaw.xRot += 0.25F;
            tongue.z += lick * 2.5F;
        }
    }
}
