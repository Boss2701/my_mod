package ru.boss2701.synth;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public class GliderRenderer extends MobRenderer<Glider, GliderState, GliderModel> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(SynthMod.MODID, "textures/entity/glider.png");
    private static final RenderType GLOW = RenderTypes.eyes(
            Identifier.fromNamespaceAndPath(SynthMod.MODID, "textures/entity/glider_glow.png"));

    public GliderRenderer(EntityRendererProvider.Context context) {
        super(context, new GliderModel(context.bakeLayer(GliderModel.LAYER)), 0.8F);
        // неоновая подсветка светится в темноте
        addLayer(new EyesLayer<GliderState, GliderModel>(this) {
            @Override
            public RenderType renderType() {
                return GLOW;
            }
        });
    }

    @Override
    public GliderState createRenderState() {
        return new GliderState();
    }

    @Override
    public void extractRenderState(Glider glider, GliderState state, float partialTick) {
        super.extractRenderState(glider, state, partialTick);
        state.boost = glider.isBoosting();
    }

    @Override
    public Identifier getTextureLocation(GliderState state) {
        return TEXTURE;
    }
}
