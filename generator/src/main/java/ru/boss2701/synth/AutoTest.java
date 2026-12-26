package ru.boss2701.synth;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySpawnReason;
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
    private static Glider glider;

    static void init() {
        TickEvent.ClientTickEvent.Post.BUS.addListener(AutoTest::tick);
    }

    private static void shot(Minecraft mc, String name) {
        Screenshot.grab(mc.gameDirectory, name + ".png", mc.getMainRenderTarget(), 1, c -> {});
    }

    private static void log(Minecraft mc, String what) {
        System.out.println("TEST " + what + " pos=" + mc.player.position() + " vehicle=" + mc.player.getVehicle()
                + (glider == null ? "" : " percent=" + glider.percent() + " nitro=" + glider.nitro()));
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
                System.out.println("TEST creating world, screen=" + mc.screen);
                mc.createWorldOpenFlows().createFreshLevel("t", new LevelSettings("t", GameType.CREATIVE,
                                new LevelSettings.DifficultySettings(Difficulty.PEACEFUL, false, false), true,
                                WorldDataConfiguration.DEFAULT),
                        new WorldOptions(1L, false, false), WorldPresets::createFlatWorldDimensions, mc.screen);
            }
            return;
        }
        t++;
        var keys = mc.options;
        BlockPos o = new BlockPos(0, -60, 0);
        if (t == 60) {
            server(mc, (level, player) -> {
                for (int x = -3; x <= 3; x++) {
                    for (int y = 0; y < 4; y++) {
                        level.setBlockAndUpdate(o.offset(x, y, 4), Blocks.STONE_BRICKS.defaultBlockState());
                    }
                }
                var panel = SynthMod.PANEL.get().defaultBlockState().setValue(PanelBlock.FACING, Direction.NORTH);
                level.setBlockAndUpdate(o.offset(-1, 1, 3), panel);
                level.setBlockAndUpdate(o.offset(1, 1, 3), panel.setValue(PanelBlock.ON, true));
                player.connection.teleport(0.5, -60, 1.3, 0.0F, 10.0F);
            });
        }
        if (t == 150) shot(mc, "1_panel");
        if (t == 160) {
            server(mc, (level, player) -> {
                player.connection.teleport(20.5, -60, 0.5, 0.0F, 15.0F);
                Glider g = SynthMod.GLIDER.get().create(level, EntitySpawnReason.EVENT);
                g.snapTo(20.5, -59.9, 3.5, 30.0F, 0.0F);
                g.setCharge(100);
                level.addFreshEntity(g);
                glider = g;
            });
        }
        if (t == 220) shot(mc, "2_glider");
        if (t == 230) server(mc, (level, player) -> player.startRiding(glider));
        if (t > 235 && mc.player.getVehicle() instanceof Glider client) glider = client;
        if (t == 260) { log(mc, "mounted"); shot(mc, "3_back"); mc.player.setXRot(10.0F); }
        if (t > 262 && t < 290) mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
        if (t == 285) shot(mc, "4_front");
        if (t == 300) keys.keyJump.setDown(true);
        if (t == 320) { keys.keyJump.setDown(false); log(mc, "after up"); keys.keyUp.setDown(true); }
        if (t == 340) { log(mc, "after forward"); shot(mc, "5_fly"); keys.keyShift.setDown(true); }
        if (t == 360) { log(mc, "after nitro"); shot(mc, "6_nitro"); keys.keyShift.setDown(false); keys.keyUp.setDown(false); }
        if (t == 362) mc.player.setXRot(-55.0F);
        if (t == 378) { shot(mc, "6b_under"); mc.player.setXRot(10.0F); }
        if (t == 380) keys.keySprint.setDown(true);
        if (t == 460) { log(mc, "after down"); keys.keySprint.setDown(false); }
        if (t == 480) keys.keyShift.setDown(true);
        if (t == 485) keys.keyShift.setDown(false);
        if (t == 500) { log(mc, "after dismount"); shot(mc, "7_end"); }
        if (t == 530) mc.stop();
    }
}
