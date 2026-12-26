package ru.boss2701.hollow;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class GirlRenderer extends MobRenderer<Girl, GirlRenderState, GirlModel> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(HollowMod.MODID, "textures/entity/girl.png");

    public GirlRenderer(EntityRendererProvider.Context context) {
        super(context, new GirlModel(context.bakeLayer(GirlModel.LAYER)), 0.5F);
    }

    @Override
    public GirlRenderState createRenderState() {
        return new GirlRenderState();
    }

    @Override
    public void extractRenderState(Girl entity, GirlRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        int scene = entity.scene();
        state.split = Mth.clamp((scene + partialTick - Girl.SPLIT_AT) / 30.0F, 0.0F, 1.0F);
        state.shake = scene > 60 && scene < Girl.SPLIT_AT ? 1.0F : 0.0F;
    }

    @Override
    public Identifier getTextureLocation(GirlRenderState state) {
        return TEXTURE;
    }
}
