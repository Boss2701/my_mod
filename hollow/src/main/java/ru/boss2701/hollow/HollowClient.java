package ru.boss2701.hollow;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.TickEvent;

/** Кат-сцена на стороне игрока и регистрация моделей. */
public final class HollowClient {
    private static boolean cutscene;
    private static int bars;

    static void init() {
        EntityRenderersEvent.RegisterLayerDefinitions.BUS.addListener(HollowClient::layers);
        EntityRenderersEvent.RegisterRenderers.BUS.addListener(HollowClient::renderers);
        AddGuiOverlayLayersEvent.BUS.addListener(HollowClient::overlay);
        TickEvent.ClientTickEvent.Post.BUS.addListener(HollowClient::tick);
        InputEvent.InteractionKeyMappingTriggered.BUS.addListener(HollowClient::interaction);
    }

    private static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(GirlModel.LAYER, GirlModel::createLayer);
        event.registerLayerDefinition(MonstrumModel.LAYER, MonstrumModel::createLayer);
    }

    private static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(HollowMod.GIRL.get(), GirlRenderer::new);
        event.registerEntityRenderer(HollowMod.MONSTER.get(), MonstrumRenderer::new);
    }

    private static void overlay(AddGuiOverlayLayersEvent event) {
        event.getLayeredDraw().add(Identifier.fromNamespaceAndPath(HollowMod.MODID, "cutscene"), HollowClient::draw);
    }

    private static boolean interaction(InputEvent.InteractionKeyMappingTriggered event) {
        if (cutscene) {
            event.setSwingHand(false);
        }
        return cutscene;
    }

    private static void tick(TickEvent.ClientTickEvent.Post event) {
        LocalPlayer player = Minecraft.getInstance().player;
        Girl girl = null;
        if (player != null) {
            for (Girl other : player.level().getEntitiesOfClass(Girl.class, player.getBoundingBox().inflate(14))) {
                if (other.victimId() == player.getId()) {
                    girl = other;
                }
            }
        }
        cutscene = girl != null;
        bars = Mth.clamp(bars + (cutscene ? 2 : -3), 0, 30);
        if (girl != null) {
            // камера сама поворачивается к девушке
            Vec3 to = girl.position().add(0, 1.3, 0).subtract(player.getEyePosition());
            float yaw = (float) (Math.atan2(to.z, to.x) * 180.0 / Math.PI) - 90.0F;
            float pitch = (float) -(Math.atan2(to.y, Math.sqrt(to.x * to.x + to.z * to.z)) * 180.0 / Math.PI);
            player.setYRot(player.getYRot() + Mth.wrapDegrees(yaw - player.getYRot()) * 0.5F);
            player.setXRot(player.getXRot() + (pitch - player.getXRot()) * 0.5F);
        }
    }

    private static void draw(GuiGraphicsExtractor graphics, DeltaTracker delta) {
        if (bars > 0) {
            graphics.fill(0, 0, graphics.guiWidth(), bars, 0xFF000000);
            graphics.fill(0, graphics.guiHeight() - bars, graphics.guiWidth(), graphics.guiHeight(), 0xFF000000);
        }
    }
}
