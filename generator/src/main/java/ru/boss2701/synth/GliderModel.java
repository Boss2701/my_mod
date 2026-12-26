package ru.boss2701.synth;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.Identifier;

public class GliderModel extends EntityModel<GliderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(SynthMod.MODID, "glider"), "main");

    private final ModelPart flameL;
    private final ModelPart flameR;

    public GliderModel(ModelPart root) {
        super(root);
        flameL = root.getChild("flame_l");
        flameR = root.getChild("flame_r");
    }

    @Override
    public void setupAnim(GliderState state) {
        super.setupAnim(state);
        flameL.visible = state.boost;
        flameR.visible = state.boost;
        flameL.zScale = 1.0F + 0.3F * (float) Math.sin(state.ageInTicks * 2.1F);
        flameR.zScale = 1.0F + 0.3F * (float) Math.sin(state.ageInTicks * 1.7F + 2.0F);
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("deck", CubeListBuilder.create().texOffs(0, 0).addBox(-9F, 18F, -10F, 18F, 3F, 21F).texOffs(78, 0).addBox(-7F, 18F, -13F, 14F, 3F, 3F).texOffs(0, 24).addBox(-7F, 18F, 11F, 14F, 3F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("keel", CubeListBuilder.create().texOffs(34, 24).addBox(-8F, 21F, -9F, 16F, 1F, 19F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("stripe", CubeListBuilder.create().texOffs(0, 44).addBox(-1F, 17.6F, -5F, 2F, 1F, 14F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("bar", CubeListBuilder.create().texOffs(32, 44).addBox(-9F, -4F, -2F, 18F, 4F, 3F).texOffs(74, 44).addBox(-3F, -5F, -3F, 6F, 6F, 2F).texOffs(90, 44).addBox(-2F, -4F, -4F, 4F, 4F, 1F),
                PartPose.offsetAndRotation(0F, 18F, -11F, -0.2F, 0F, 0F));
        root.addOrReplaceChild("wing_l", CubeListBuilder.create().texOffs(0, 59).addBox(0F, 0F, -11F, 7F, 3F, 22F).texOffs(58, 59).addBox(7F, 0F, -7F, 4F, 3F, 19F).texOffs(0, 84).addBox(11F, 0F, -1F, 3F, 3F, 14F).texOffs(34, 84).addBox(2F, -1F, -6F, 2F, 1F, 16F).texOffs(70, 84).addBox(2F, 3F, -6F, 6F, 1F, 15F),
                PartPose.offsetAndRotation(8F, 18F, 0F, 0F, 0F, -0.6F));
        root.addOrReplaceChild("pad_l", CubeListBuilder.create().texOffs(0, 101).addBox(-2F, 0F, -5F, 4F, 1F, 10F).texOffs(28, 101).addBox(-1F, 0F, -6F, 2F, 1F, 1F).texOffs(34, 101).addBox(-1F, 0F, 5F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(3.2F, 17F, 0F, 0F, -0.08F, 0F));
        root.addOrReplaceChild("flame_l", CubeListBuilder.create().texOffs(40, 101).addBox(-2F, 0F, 0F, 4F, 3F, 5F).texOffs(58, 101).addBox(-1F, 0.5F, 5F, 2F, 2F, 5F).texOffs(72, 101).addBox(-0.5F, 1F, 10F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(5F, 18F, 20F, 0F, 0F, 0F));
        root.addOrReplaceChild("engine_l", CubeListBuilder.create().texOffs(82, 101).addBox(-3F, -1F, 0F, 6F, 5F, 4F).texOffs(102, 101).addBox(-2F, 0F, 4F, 4F, 3F, 2F).texOffs(114, 101).addBox(-1F, 0.5F, 6F, 2F, 2F, 1F),
                PartPose.offsetAndRotation(5F, 18F, 13F, 0F, 0F, 0F));
        root.addOrReplaceChild("wing_r", CubeListBuilder.create().texOffs(0, 112).addBox(-7F, 0F, -11F, 7F, 3F, 22F).texOffs(58, 112).addBox(-11F, 0F, -7F, 4F, 3F, 19F).texOffs(0, 137).addBox(-14F, 0F, -1F, 3F, 3F, 14F).texOffs(34, 137).addBox(-4F, -1F, -6F, 2F, 1F, 16F).texOffs(70, 137).addBox(-8F, 3F, -6F, 6F, 1F, 15F),
                PartPose.offsetAndRotation(-8F, 18F, 0F, 0F, 0F, 0.6F));
        root.addOrReplaceChild("pad_r", CubeListBuilder.create().texOffs(0, 154).addBox(-2F, 0F, -5F, 4F, 1F, 10F).texOffs(28, 154).addBox(-1F, 0F, -6F, 2F, 1F, 1F).texOffs(34, 154).addBox(-1F, 0F, 5F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(-3.2F, 17F, 0F, 0F, 0.08F, 0F));
        root.addOrReplaceChild("flame_r", CubeListBuilder.create().texOffs(40, 154).addBox(-2F, 0F, 0F, 4F, 3F, 5F).texOffs(58, 154).addBox(-1F, 0.5F, 5F, 2F, 2F, 5F).texOffs(72, 154).addBox(-0.5F, 1F, 10F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(-5F, 18F, 20F, 0F, 0F, 0F));
        root.addOrReplaceChild("engine_r", CubeListBuilder.create().texOffs(82, 154).addBox(-3F, -1F, 0F, 6F, 5F, 4F).texOffs(102, 154).addBox(-2F, 0F, 4F, 4F, 3F, 2F).texOffs(114, 154).addBox(-1F, 0.5F, 6F, 2F, 2F, 1F),
                PartPose.offsetAndRotation(-5F, 18F, 13F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, 128, 256);
    }
}
