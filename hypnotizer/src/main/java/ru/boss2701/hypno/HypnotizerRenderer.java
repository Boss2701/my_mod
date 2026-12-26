package ru.boss2701.hypno;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class HypnotizerRenderer extends MobRenderer<Hypnotizer, HypnotizerRenderState, HypnotizerModel> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(HypnoMod.MODID, "textures/entity/hypnotizer.png");

    public HypnotizerRenderer(EntityRendererProvider.Context context) {
        super(context, new HypnotizerModel(context.bakeLayer(HypnotizerModel.LAYER)), 0.9F);
    }

    @Override
    public HypnotizerRenderState createRenderState() {
        return new HypnotizerRenderState();
    }

    @Override
    public void extractRenderState(Hypnotizer entity, HypnotizerRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.mouth = Mth.lerp(partialTick, entity.mouthOld, entity.mouth);
    }

    @Override
    public Identifier getTextureLocation(HypnotizerRenderState state) {
        return TEXTURE;
    }
}
