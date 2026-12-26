package ru.boss2701.bandage;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.TickEvent;

/** Следит за зажатой ЛКМ, запрещает бег и рисует шкалу. */
public final class BandageClient {
    private static int ticks;
    private static boolean active;
    /** после перевязки нужно отпустить ЛКМ, чтобы начать следующую */
    private static boolean waitRelease;

    static void init() {
        TickEvent.ClientTickEvent.Pre.BUS.addListener(BandageClient::onClientTick);
        TickEvent.PlayerTickEvent.Post.BUS.addListener(BandageClient::onPlayerTick);
        InputEvent.InteractionKeyMappingTriggered.BUS.addListener(BandageClient::onInteraction);
        AddGuiOverlayLayersEvent.BUS.addListener(BandageClient::addLayer);
    }

    private static void onClientTick(TickEvent.ClientTickEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) {
            reset();
            return;
        }
        boolean attack = bandageKey(mc).isDown();
        if (!attack) {
            waitRelease = false;
        }
        boolean wants = attack && !waitRelease && mc.screen == null && BandageServer.canUse(player);

        if (wants && !active) {
            active = true;
            ticks = 0;
            BandageNetwork.send(true);
        } else if (!wants && active) {
            reset();
            BandageNetwork.send(false);
            return;
        }

        if (active) {
            mc.options.keySprint.setDown(false);
            player.setSprinting(false);
            if (++ticks >= BandageMod.USE_TICKS) {
                reset();
                waitRelease = true;
            }
        }
    }

    private static void onPlayerTick(TickEvent.PlayerTickEvent.Post event) {
        if (active && event.player() == Minecraft.getInstance().player) {
            event.player().setSprinting(false);
        }
    }

    /** Та кнопка, что назначена на ЛКМ: «ставить», если кнопки поменяны местами, иначе «ломать». */
    private static KeyMapping bandageKey(Minecraft mc) {
        return "key.mouse.left".equals(mc.options.keyUse.saveString()) ? mc.options.keyUse : mc.options.keyAttack;
    }

    /** С бинтом в руке ЛКМ занята перевязкой. */
    private static boolean onInteraction(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || !player.getMainHandItem().is(BandageMod.BANDAGE.get())) {
            return false;
        }
        KeyMapping key = bandageKey(mc);
        boolean matches = key == mc.options.keyUse
                // при полном здоровье сундуки и двери открываются как обычно
                ? event.isUseItem() && BandageServer.canUse(player)
                : event.isAttack();
        if (matches) {
            event.setSwingHand(false);
        }
        return matches;
    }

    private static void reset() {
        active = false;
        ticks = 0;
    }

    private static void addLayer(AddGuiOverlayLayersEvent event) {
        event.getLayeredDraw().add(Identifier.fromNamespaceAndPath(BandageMod.MODID, "progress"), BandageClient::draw);
    }

    private static void draw(GuiGraphicsExtractor graphics, DeltaTracker delta) {
        if (!active) {
            return;
        }
        int width = 182;
        int x = (graphics.guiWidth() - width) / 2;
        int y = graphics.guiHeight() - 68;
        int filled = width * ticks / BandageMod.USE_TICKS;
        graphics.fill(x - 1, y - 1, x + width + 1, y + 6, 0xFF000000);
        graphics.fill(x, y, x + width, y + 5, 0xFF808080);
        graphics.fill(x, y, x + filled, y + 5, 0xFFFFD800);
    }
}
