package ru.boss2701.hollow;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class MonstrumRenderer extends MobRenderer<Monstrum, MonstrumRenderState, MonstrumModel> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(HollowMod.MODID, "textures/entity/monster.png");

    public MonstrumRenderer(EntityRendererProvider.Context context) {
        super(context, new MonstrumModel(context.bakeLayer(MonstrumModel.LAYER)), 0.5F);
    }

    @Override
    public MonstrumRenderState createRenderState() {
        return new MonstrumRenderState();
    }

    @Override
    public void extractRenderState(Monstrum entity, MonstrumRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.bend = Mth.lerp(partialTick, entity.bendOld, entity.bend);
        state.chasing = entity.isChasing();
        state.licking = entity.isLicking();
    }

    @Override
    public Identifier getTextureLocation(MonstrumRenderState state) {
        return TEXTURE;
    }
}
