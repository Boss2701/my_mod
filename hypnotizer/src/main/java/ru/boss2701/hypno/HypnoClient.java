package ru.boss2701.hypno;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.event.TickEvent;

/** Синие края экрана, притягивание взгляда и регистрация модели. */
public final class HypnoClient {
    private static int strength;

    static void init() {
        EntityRenderersEvent.RegisterLayerDefinitions.BUS.addListener(HypnoClient::layers);
        EntityRenderersEvent.RegisterRenderers.BUS.addListener(HypnoClient::renderers);
        AddGuiOverlayLayersEvent.BUS.addListener(HypnoClient::overlay);
        TickEvent.ClientTickEvent.Post.BUS.addListener(HypnoClient::tick);
    }

    private static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(HypnotizerModel.LAYER, HypnotizerModel::createLayer);
    }

    private static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(HypnoMod.HYPNOTIZER.get(), HypnotizerRenderer::new);
    }

    private static void overlay(AddGuiOverlayLayersEvent event) {
        event.getLayeredDraw().add(Identifier.fromNamespaceAndPath(HypnoMod.MODID, "hypnosis"), HypnoClient::draw);
    }

    private static void tick(TickEvent.ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.isPaused()) {
            if (player == null) {
                strength = 0;
            }
            return;
        }
        Hypnotizer mob = Hypnosis.source(player);
        strength = Mth.clamp(strength + (mob != null ? 1 : -2), 0, 20);
        if (mob != null) {
            // взгляд тянет к кристаллу; резким движением мыши можно вырваться
            Vec3 to = mob.getBoundingBox().getCenter().subtract(player.getEyePosition());
            float yaw = (float) (Math.atan2(to.z, to.x) * 180.0 / Math.PI) - 90.0F;
            float pitch = (float) -(Math.atan2(to.y, Math.sqrt(to.x * to.x + to.z * to.z)) * 180.0 / Math.PI);
            player.setYRot(player.getYRot() + Mth.clamp(Mth.wrapDegrees(yaw - player.getYRot()), -3.0F, 3.0F));
            player.setXRot(player.getXRot() + Mth.clamp(pitch - player.getXRot(), -3.0F, 3.0F));
        }
    }

    private static void draw(GuiGraphicsExtractor graphics, DeltaTracker delta) {
        if (strength == 0) {
            return;
        }
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        int edge = width / 4;
        int steps = 24;
        float pulse = 0.85F + 0.15F * Mth.sin(System.currentTimeMillis() % 1000000L / 180.0F);
        for (int i = 0; i < steps; i++) {
            float k = 1.0F - (float) i / steps;
            int alpha = (int) (200 * k * k * pulse * strength / 20.0F);
            int color = alpha << 24 | 0x1E8CFF;
            int x0 = edge * i / steps;
            int x1 = edge * (i + 1) / steps;
            graphics.fill(x0, 0, x1, height, color);
            graphics.fill(width - x1, 0, width - x0, height, color);
        }
    }
}
