package ru.boss2701.synth;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;

import java.lang.invoke.MethodHandles;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Поддерживает временный источник обычного белого Minecraft-света рядом
 * с игроком, пока включённый фонарик находится в одной из рук.
 */
public final class FlashlightLightManager {
    private static final int LIGHT_LEVEL = 15;
    private static final Map<UUID, ActiveLight> ACTIVE_LIGHTS = new HashMap<>();

    private record ActiveLight(ServerLevel level, BlockPos pos, Player player) {}

    public static void initEvents() {
        BusGroup.DEFAULT.register(MethodHandles.lookup(), new FlashlightLightManager());
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent.Post event) {
        if (event.side() != net.minecraftforge.fml.LogicalSide.SERVER) {
            return;
        }

        Player player = event.player();
        if (!(player.level() instanceof ServerLevel level) || !player.isAlive()) {
            remove(player.getUUID());
            return;
        }

        ItemStack flashlight = player.getMainHandItem();
        if (!FlashlightItem.isOn(flashlight)) {
            flashlight = player.getOffhandItem();
        }

        if (!FlashlightItem.isOn(flashlight)) {
            remove(player.getUUID());
            return;
        }

        UUID id = player.getUUID();
        ActiveLight previous = ACTIVE_LIGHTS.get(id);
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        BlockPos beamOrigin = BlockPos.containing(
                eye.x + look.x * 1.25,
                eye.y + look.y * 1.25,
                eye.z + look.z * 1.25);
        BlockPos target = findFreePosition(level, beamOrigin, previous);
        if (target == null) {
            remove(id);
            return;
        }
        BlockState desiredState = SynthMod.FLASHLIGHT_LIGHT.get().defaultBlockState()
                .setValue(BlockStateProperties.POWER, LIGHT_LEVEL);

        if (previous != null && previous.level() == level && previous.pos().equals(target)
                && level.getBlockState(target).is(SynthMod.FLASHLIGHT_LIGHT.get())) {
            if (!level.getBlockState(target).equals(desiredState)) {
                level.setBlock(target, desiredState, 3);
            }
            ACTIVE_LIGHTS.put(id, new ActiveLight(level, target, player));
            return;
        }

        remove(id);
        if (level.setBlock(target, desiredState, 3)) {
            ACTIVE_LIGHTS.put(id, new ActiveLight(level, target, player));
        }
    }

    @SubscribeEvent
    public void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        remove(event.getEntity().getUUID());
    }

    private static BlockPos findFreePosition(ServerLevel level, BlockPos base, ActiveLight previous) {
        int[][] offsets = {
                {0, 0, 0}, {0, 1, 0}, {0, 0, 1}, {0, 0, -1},
                {1, 0, 0}, {-1, 0, 0}, {0, -1, 0}
        };

        for (int[] offset : offsets) {
            BlockPos candidate = base.offset(offset[0], offset[1], offset[2]);
            BlockState state = level.getBlockState(candidate);
            boolean isOurPreviousLight = previous != null && previous.level() == level
                    && previous.pos().equals(candidate) && state.is(SynthMod.FLASHLIGHT_LIGHT.get());
            if (state.isAir() && (!state.is(SynthMod.FLASHLIGHT_LIGHT.get()) || isOurPreviousLight)) {
                return candidate;
            }
        }
        return null;
    }

    private static void remove(UUID id) {
        ActiveLight previous = ACTIVE_LIGHTS.remove(id);
        if (previous != null
                && previous.level().getBlockState(previous.pos()).is(SynthMod.FLASHLIGHT_LIGHT.get())) {
            previous.level().setBlock(previous.pos(), Blocks.AIR.defaultBlockState(), 3);
        }
    }

    static boolean isActiveAt(ServerLevel level, BlockPos pos) {
        for (ActiveLight light : ACTIVE_LIGHTS.values()) {
            if (light.level() == level && light.pos().equals(pos)
                    && light.player().isAlive() && hasActiveFlashlight(light.player())) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasActiveFlashlight(Player player) {
        return FlashlightItem.isOn(player.getMainHandItem())
                || FlashlightItem.isOn(player.getOffhandItem());
    }
}