package ru.boss2701.synth;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

public class GliderModel extends EntityModel<LivingEntityRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(SynthMod.MODID, "glider"), "main");

    public GliderModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("deck", CubeListBuilder.create().texOffs(0, 0).addBox(-9F, 18F, -12F, 18F, 3F, 24F).texOffs(0, 27).addBox(-7F, 21F, -10F, 14F, 1F, 20F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(68, 27).addBox(-7F, -2F, -3F, 14F, 4F, 3F).texOffs(102, 27).addBox(-2F, -1F, -4F, 4F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 17F, -12F, -0.15F, 0F, 0F));
        root.addOrReplaceChild("wing_l", CubeListBuilder.create().texOffs(0, 48).addBox(0F, 0F, -11F, 11F, 2F, 23F).texOffs(68, 48).addBox(1F, 2F, -9F, 9F, 1F, 18F).texOffs(0, 73).addBox(10F, -4F, 4F, 1F, 4F, 8F),
                PartPose.offsetAndRotation(9F, 18F, 0F, 0F, 0F, -0.55F));
        root.addOrReplaceChild("pad_l", CubeListBuilder.create().texOffs(18, 73).addBox(-2F, 0F, -4F, 4F, 2F, 8F).texOffs(42, 73).addBox(-1F, -1F, -3F, 2F, 1F, 6F),
                PartPose.offsetAndRotation(4F, 16F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("engine_l", CubeListBuilder.create().texOffs(58, 73).addBox(-2F, 0F, 0F, 4F, 4F, 3F).texOffs(72, 73).addBox(-1F, 1F, 3F, 2F, 2F, 1F),
                PartPose.offsetAndRotation(5F, 17F, 12F, 0F, 0F, 0F));
        root.addOrReplaceChild("wing_r", CubeListBuilder.create().texOffs(0, 85).addBox(-11F, 0F, -11F, 11F, 2F, 23F).texOffs(68, 85).addBox(-10F, 2F, -9F, 9F, 1F, 18F).texOffs(0, 110).addBox(-11F, -4F, 4F, 1F, 4F, 8F),
                PartPose.offsetAndRotation(-9F, 18F, 0F, 0F, 0F, 0.55F));
        root.addOrReplaceChild("pad_r", CubeListBuilder.create().texOffs(18, 110).addBox(-2F, 0F, -4F, 4F, 2F, 8F).texOffs(42, 110).addBox(-1F, -1F, -3F, 2F, 1F, 6F),
                PartPose.offsetAndRotation(-4F, 16F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("engine_r", CubeListBuilder.create().texOffs(58, 110).addBox(-2F, 0F, 0F, 4F, 4F, 3F).texOffs(72, 110).addBox(-1F, 1F, 3F, 2F, 2F, 1F),
                PartPose.offsetAndRotation(-5F, 17F, 12F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
