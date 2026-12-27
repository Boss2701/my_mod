package ru.boss2701.bandage;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import org.lwjgl.glfw.GLFW;

/** Следит за удержанием E, блокирует открытие инвентаря с бинтом и рисует шкалу лечения. */
public final class BandageClient {
    private static final KeyMapping HEAL_KEY = new KeyMapping(
            "key.bandage.heal",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_E,
            KeyMapping.Category.MISC
    );

    private static InputConstants.Key savedInventoryKey;
    private static boolean inventoryKeyBlocked;
    private static int ticks;
    private static boolean active;
    /** После перевязки нужно отпустить E, чтобы начать следующую. */
    private static boolean waitRelease;

    static void init() {
        RegisterKeyMappingsEvent.BUS.addListener(BandageClient::registerKeyMappings);
        TickEvent.ClientTickEvent.Pre.BUS.addListener(BandageClient::onClientTick);
        TickEvent.PlayerTickEvent.Post.BUS.addListener(BandageClient::onPlayerTick);
        AddGuiOverlayLayersEvent.BUS.addListener(BandageClient::addLayer);
    }

    private static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(HEAL_KEY);
    }

    /**
     * E по умолчанию открывает инвентарь. Пока бинт в основной руке,
     * временно отвязываем стандартную клавишу инвентаря, чтобы E запускала лечение.
     * Пользовательская настройка клавиши восстанавливается после смены предмета.
     */
    private static void updateInventoryBinding(Minecraft mc, LocalPlayer player) {
        boolean holdingBandage = player != null
                && player.getMainHandItem().is(BandageMod.BANDAGE.get());
        KeyMapping inventoryKey = mc.options.keyInventory;

        if (holdingBandage && !inventoryKeyBlocked) {
            savedInventoryKey = InputConstants.getKey(inventoryKey.saveString());
            inventoryKey.setKey(InputConstants.UNKNOWN);
            inventoryKeyBlocked = true;
        } else if (!holdingBandage && inventoryKeyBlocked) {
            inventoryKey.setKey(savedInventoryKey != null
                    ? savedInventoryKey
                    : inventoryKey.getDefaultKey());
            savedInventoryKey = null;
            inventoryKeyBlocked = false;
        }
    }

    private static void onClientTick(TickEvent.ClientTickEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        updateInventoryBinding(mc, player);

        if (player == null) {
            reset();
            return;
        }

        boolean healingKeyDown = HEAL_KEY.isDown();
        if (!healingKeyDown) {
            waitRelease = false;
        }
        boolean wants = healingKeyDown && !waitRelease
                && mc.screen == null && BandageServer.canUse(player);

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

    private static void reset() {
        active = false;
        ticks = 0;
    }

    private static void addLayer(AddGuiOverlayLayersEvent event) {
        event.getLayeredDraw().add(
                Identifier.fromNamespaceAndPath(BandageMod.MODID, "progress"),
                BandageClient::draw
        );
    }

    private static void draw(GuiGraphicsExtractor graphics, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;

        if (player != null && !active && mc.screen == null
                && player.getMainHandItem().is(BandageMod.BANDAGE.get())) {
            String hint = "Hold E to heal";
            graphics.centeredText(
                    mc.font,
                    hint,
                    graphics.guiWidth() / 2,
                    graphics.guiHeight() - 84,
                    0xFFFFFFFF
            );
        }

        if (!active) {
            return;
        }

        int width = 91;
        int x = (graphics.guiWidth() - width) / 2;
        int y = graphics.guiHeight() - 68;
        int filled = width * ticks / BandageMod.USE_TICKS;
        graphics.fill(x - 1, y - 1, x + width + 1, y + 6, 0xFF000000);
        graphics.fill(x, y, x + width, y + 5, 0xFF808080);
        graphics.fill(x, y, x + filled, y + 5, 0xFFFFD800);
    }
}
