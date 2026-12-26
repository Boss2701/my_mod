package ru.boss2701.hypno;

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

public class HypnotizerModel extends EntityModel<HypnotizerRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(HypnoMod.MODID, "hypnotizer"), "main");

    private final ModelPart beakTop;
    private final ModelPart beakBottom;
    private final ModelPart beakPx;
    private final ModelPart beakNx;
    private final ModelPart crystal;
    private final ModelPart crystalCore;
    private final ModelPart[] wingsP = new ModelPart[3];
    private final ModelPart[] wingsN = new ModelPart[3];

    public HypnotizerModel(ModelPart root) {
        super(root);
        beakTop = root.getChild("beak_top");
        beakBottom = root.getChild("beak_bottom");
        beakPx = root.getChild("beak_px");
        beakNx = root.getChild("beak_nx");
        crystal = root.getChild("crystal");
        crystalCore = root.getChild("crystal_core");
        for (int i = 0; i < 3; i++) {
            wingsP[i] = root.getChild("wing_p" + i);
            wingsN[i] = root.getChild("wing_n" + i);
        }
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-16F, -14F, -12F, 32F, 28F, 24F),
                PartPose.offsetAndRotation(0F, 8F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("beak_top", CubeListBuilder.create().texOffs(0, 56).addBox(-7.0F, 0F, 0.0F, 14F, 2F, 1.0F).texOffs(32, 56).addBox(-5.0F, 2F, 0.0F, 10F, 2F, 1.0F).texOffs(64, 56).addBox(-3.0F, 4F, 0.0F, 6F, 2F, 1.0F).texOffs(96, 56).addBox(-1.0F, 6F, 0.0F, 2F, 1F, 1.0F),
                PartPose.offset(0F, 1.0F, -13.2F));
        root.addOrReplaceChild("beak_bottom", CubeListBuilder.create().texOffs(0, 56).addBox(-7.0F, -2F, 0.0F, 14F, 2F, 1.0F).texOffs(32, 56).addBox(-5.0F, -4F, 0.0F, 10F, 2F, 1.0F).texOffs(64, 56).addBox(-3.0F, -6F, 0.0F, 6F, 2F, 1.0F).texOffs(96, 56).addBox(-1.0F, -7F, 0.0F, 2F, 1F, 1.0F),
                PartPose.offset(0F, 15.0F, -13.2F));
        root.addOrReplaceChild("beak_px", CubeListBuilder.create().texOffs(128, 56).addBox(-2F, -7.0F, 0.0F, 2F, 14F, 1.0F).texOffs(136, 56).addBox(-4F, -5.0F, 0.0F, 2F, 10F, 1.0F).texOffs(144, 56).addBox(-6F, -3.0F, 0.0F, 2F, 6F, 1.0F).texOffs(152, 56).addBox(-7F, -1.0F, 0.0F, 1F, 2F, 1.0F),
                PartPose.offset(7F, 8.0F, -13.25F));
        root.addOrReplaceChild("beak_nx", CubeListBuilder.create().texOffs(128, 56).addBox(0F, -7.0F, 0.0F, 2F, 14F, 1.0F).texOffs(136, 56).addBox(2F, -5.0F, 0.0F, 2F, 10F, 1.0F).texOffs(144, 56).addBox(4F, -3.0F, 0.0F, 2F, 6F, 1.0F).texOffs(152, 56).addBox(6F, -1.0F, 0.0F, 1F, 2F, 1.0F),
                PartPose.offset(-7F, 8.0F, -13.25F));
        root.addOrReplaceChild("crystal", CubeListBuilder.create().texOffs(112, 80).addBox(-3F, -3F, -1.5F, 6F, 6F, 3F),
                PartPose.offsetAndRotation(0F, 8.0F, -13.5F, 0F, 0F, 0.7854F));
        root.addOrReplaceChild("crystal_core", CubeListBuilder.create().texOffs(132, 80).addBox(-2F, -2F, -1F, 4F, 4F, 2F),
                PartPose.offsetAndRotation(0F, 8.0F, -15.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("wing_p0", CubeListBuilder.create().texOffs(0, 80).addBox(0F, -3.0F, -1.0F, 14.0F, 6.0F, 2.0F).texOffs(40, 80).addBox(14F, -3.0F, -1.0F, 9.0F, 4.0F, 2.0F).texOffs(72, 80).addBox(23F, -3.0F, -1.0F, 5.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(16F, 0F, -1.0F, 0.0F, 0.0F, -0.45F));
        root.addOrReplaceChild("wing_n0", CubeListBuilder.create().texOffs(0, 80).addBox(-14F, -3.0F, -1.0F, 14.0F, 6.0F, 2.0F).texOffs(40, 80).addBox(-23F, -3.0F, -1.0F, 9.0F, 4.0F, 2.0F).texOffs(72, 80).addBox(-28F, -3.0F, -1.0F, 5.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(-16F, 0F, -1.0F, 0.0F, 0.0F, 0.45F));
        root.addOrReplaceChild("wing_p1", CubeListBuilder.create().texOffs(0, 80).addBox(0F, -3.0F, -1.0F, 14.0F, 6.0F, 2.0F).texOffs(40, 80).addBox(14F, -3.0F, -1.0F, 9.0F, 4.0F, 2.0F).texOffs(72, 80).addBox(23F, -3.0F, -1.0F, 5.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(16F, 7F, 0.0F, 0.0F, 0.0F, -0.22F));
        root.addOrReplaceChild("wing_n1", CubeListBuilder.create().texOffs(0, 80).addBox(-14F, -3.0F, -1.0F, 14.0F, 6.0F, 2.0F).texOffs(40, 80).addBox(-23F, -3.0F, -1.0F, 9.0F, 4.0F, 2.0F).texOffs(72, 80).addBox(-28F, -3.0F, -1.0F, 5.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(-16F, 7F, 0.0F, 0.0F, 0.0F, 0.22F));
        root.addOrReplaceChild("wing_p2", CubeListBuilder.create().texOffs(0, 80).addBox(0F, -3.0F, -1.0F, 14.0F, 6.0F, 2.0F).texOffs(40, 80).addBox(14F, -3.0F, -1.0F, 9.0F, 4.0F, 2.0F).texOffs(72, 80).addBox(23F, -3.0F, -1.0F, 5.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(16F, 14F, 1.0F, 0.0F, 0.0F, 0.05F));
        root.addOrReplaceChild("wing_n2", CubeListBuilder.create().texOffs(0, 80).addBox(-14F, -3.0F, -1.0F, 14.0F, 6.0F, 2.0F).texOffs(40, 80).addBox(-23F, -3.0F, -1.0F, 9.0F, 4.0F, 2.0F).texOffs(72, 80).addBox(-28F, -3.0F, -1.0F, 5.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(-16F, 14F, 1.0F, 0.0F, 0.0F, -0.05F));
        root.addOrReplaceChild("claw_0", CubeListBuilder.create().texOffs(96, 80).addBox(0F, 0F, 0F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(-10F, 22F, -9F, 0F, 0F, 0F));
        root.addOrReplaceChild("claw_1", CubeListBuilder.create().texOffs(96, 80).addBox(0F, 0F, 0F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(8F, 22F, -9F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, 256, 128);
    }

    @Override
    public void setupAnim(HypnotizerRenderState state) {
        super.setupAnim(state);
        float open = state.mouth * 1.9F;
        beakTop.xRot = -open;
        beakBottom.xRot = open;
        beakPx.yRot = -open;
        beakNx.yRot = open;
        crystal.visible = state.mouth > 0.1F;
        crystalCore.visible = state.mouth > 0.1F;
        for (int i = 0; i < 3; i++) {
            float flap = Mth.sin(state.ageInTicks * 0.35F - i * 0.6F) * 0.22F;
            wingsP[i].zRot += -flap;
            wingsN[i].zRot += flap;
        }
    }
}
