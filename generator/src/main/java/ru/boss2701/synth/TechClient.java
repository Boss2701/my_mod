package ru.boss2701.synth;

import net.minecraft.client.CameraType;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.event.TickEvent;

/** Камера от третьего лица и приборы глайдера. */
public final class TechClient {
    private static CameraType previous;

    static void init() {
        Glider.clientInput = () -> Minecraft.getInstance().player.input.keyPresses;
        EntityRenderersEvent.RegisterLayerDefinitions.BUS.addListener(TechClient::layers);
        EntityRenderersEvent.RegisterRenderers.BUS.addListener(TechClient::renderers);
        AddGuiOverlayLayersEvent.BUS.addListener(TechClient::overlay);
        TickEvent.ClientTickEvent.Post.BUS.addListener(TechClient::tick);
    }

    private static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(GliderModel.LAYER, GliderModel::createLayer);
    }

    private static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(SynthMod.GLIDER.get(), GliderRenderer::new);
    }

    private static void overlay(AddGuiOverlayLayersEvent event) {
        event.getLayeredDraw().add(Identifier.fromNamespaceAndPath(SynthMod.MODID, "glider"), TechClient::draw);
    }

    private static void tick(TickEvent.ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player != null && player.getVehicle() instanceof Glider) {
            if (previous == null) {
                previous = mc.options.getCameraType();
                // вместо ванильной подсказки «Shift - спешиться», здесь Shift это нитро
                player.sendOverlayMessage(Component.translatable("message.synth.controls"));
            }
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        } else if (previous != null) {
            mc.options.setCameraType(previous);
            previous = null;
        }
    }

    private static void draw(GuiGraphicsExtractor graphics, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !(mc.player.getVehicle() instanceof Glider glider)) {
            return;
        }
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();

        // справа внизу: скорость и батарея
        double dx = glider.getX() - glider.xo;
        double dy = glider.getY() - glider.yo;
        double dz = glider.getZ() - glider.zo;
        int speed = (int) Math.round(Math.sqrt(dx * dx + dy * dy + dz * dz) * 20 * 3.6);
        String text = speed + " км/ч";
        graphics.text(mc.font, text, width - 8 - mc.font.width(text), height - 34, 0xFFFFFFFF, true);
        int percent = Math.max(0, glider.percent());
        int color = percent <= 25 ? 0xFFFF3B30 : percent < 50 ? 0xFFFF9500 : 0xFF2A9DFF;
        int x = width - 52;
        int y = height - 22;
        graphics.fill(x - 1, y - 1, x + 41, y + 13, 0xFFFFFFFF);
        graphics.fill(x, y, x + 40, y + 12, 0xFF101418);
        graphics.fill(x + 41, y + 3, x + 44, y + 9, 0xFFFFFFFF);
        graphics.fill(x + 2, y + 2, x + 2 + (int) Math.ceil(36 * percent / 100.0), y + 10, color);
        if (percent == 0) {
            String warn = "НЕТ ЗАРЯДА";
            graphics.text(mc.font, warn, width - 8 - mc.font.width(warn), height - 46, 0xFFFF3B30, true);
        }

        // слева внизу: нитро
        graphics.text(mc.font, "НИТРО", 8, height - 28, 0xFF7FD4FF, true);
        graphics.fill(7, height - 17, 109, height - 9, 0xFFFFFFFF);
        graphics.fill(8, height - 16, 108, height - 10, 0xFF101418);
        graphics.fill(8, height - 16, 8 + glider.nitro(), height - 10, 0xFF00E5FF);
    }
}
