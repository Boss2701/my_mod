package ru.boss2701.synth;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public class GliderRenderer extends MobRenderer<Glider, LivingEntityRenderState, GliderModel> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(SynthMod.MODID, "textures/entity/glider.png");
    private static final RenderType GLOW = RenderTypes.eyes(
            Identifier.fromNamespaceAndPath(SynthMod.MODID, "textures/entity/glider_glow.png"));

    public GliderRenderer(EntityRendererProvider.Context context) {
        super(context, new GliderModel(context.bakeLayer(GliderModel.LAYER)), 0.8F);
        // неоновая подсветка светится в темноте
        addLayer(new EyesLayer<LivingEntityRenderState, GliderModel>(this) {
            @Override
            public RenderType renderType() {
                return GLOW;
            }
        });
    }

    @Override
    public LivingEntityRenderState createRenderState() {
        return new LivingEntityRenderState();
    }

    @Override
    public Identifier getTextureLocation(LivingEntityRenderState state) {
        return TEXTURE;
    }
}
