package ru.boss2701.synth;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraftforge.event.TickEvent;

/** Только для проверки в CI. */
final class AutoTest {
    private static int menu;
    private static int t;
    private static final BlockPos ORE = new BlockPos(0, -59, 3);

    static void init() {
        TickEvent.ClientTickEvent.Post.BUS.addListener(AutoTest::tick);
    }

    private static void shot(Minecraft mc, String name) {
        Screenshot.grab(mc.gameDirectory, name + ".png", mc.getMainRenderTarget(), 1, c -> {});
    }

    private static void server(Minecraft mc, java.util.function.BiConsumer<ServerLevel, ServerPlayer> action) {
        var server = mc.getSingleplayerServer();
        server.execute(() -> action.accept(server.overworld(), server.getPlayerList().getPlayers().get(0)));
    }

    private static void tick(TickEvent.ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        mc.options.pauseOnLostFocus = false;
        if (mc.player == null) {
            if (++menu == 200) {
                mc.createWorldOpenFlows().createFreshLevel("t", new LevelSettings("t", GameType.SURVIVAL,
                                new LevelSettings.DifficultySettings(Difficulty.PEACEFUL, false, false), true,
                                WorldDataConfiguration.DEFAULT),
                        new WorldOptions(1L, false, false), WorldPresets::createFlatWorldDimensions, mc.screen);
            }
            return;
        }
        t++;
        if (t == 60) {
            server(mc, (level, player) -> {
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(SynthMod.HAMMER.get()));
                player.getInventory().setItem(1, new ItemStack(SynthMod.HAMMER.get()));
                level.setBlockAndUpdate(ORE, Blocks.STONE.defaultBlockState());
                player.connection.teleport(0.5, -60, 0.5, 0.0F, 12.0F);
            });
        }
        if (t == 120) shot(mc, "1_first");
        if (t == 125) mc.options.keyAttack.setDown(true);
        if (t == 155) {
            mc.options.keyAttack.setDown(false);
            System.out.println("TEST stone after attack=" + mc.level.getBlockState(ORE));
            server(mc, (level, player) -> level.setBlockAndUpdate(ORE, Blocks.IRON_ORE.defaultBlockState()));
        }
        if (t == 185) net.minecraft.client.KeyMapping.click(mc.options.keyAttack.getKey());
        if (t == 185) mc.options.keyAttack.setDown(true);
        if (t == 188) { mc.options.keyAttack.setDown(false); }
        if (t == 200) System.out.println("TEST ore after click=" + mc.level.getBlockState(ORE));
        if (t == 210) mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
        if (t == 240) shot(mc, "2_third");
        if (t == 245) { mc.options.setCameraType(CameraType.FIRST_PERSON); mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)); }
        if (t == 265) shot(mc, "3_inventory");
        if (t == 280) mc.stop();
    }
}
