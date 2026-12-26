package ru.boss2701.bandage;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;

/** Сервер сам отсчитывает 5 секунд и лечит игрока. */
public final class BandageServer {
    private static final Map<UUID, Progress> ACTIVE = new HashMap<>();

    private static final class Progress {
        final ItemStack stack;
        int ticks;

        Progress(ItemStack stack) {
            this.stack = stack;
        }
    }

    static void init() {
        TickEvent.PlayerTickEvent.Post.BUS.addListener(BandageServer::onPlayerTick);
    }

    static boolean canUse(Player player) {
        return player.isAlive()
                && !player.isSpectator()
                && player.getMainHandItem().is(BandageMod.BANDAGE.get())
                && player.getHealth() < player.getMaxHealth();
    }

    static void handle(ServerPlayer player, boolean holding) {
        if (player == null) {
            return;
        }
        if (holding && canUse(player)) {
            ACTIVE.put(player.getUUID(), new Progress(player.getMainHandItem()));
        } else {
            ACTIVE.remove(player.getUUID());
        }
    }

    private static void onPlayerTick(TickEvent.PlayerTickEvent.Post event) {
        if (!(event.player() instanceof ServerPlayer player)) {
            return;
        }
        Progress progress = ACTIVE.get(player.getUUID());
        if (progress == null) {
            return;
        }
        if (!canUse(player) || player.getMainHandItem() != progress.stack) {
            ACTIVE.remove(player.getUUID());
            return;
        }
        player.setSprinting(false);
        if (++progress.ticks >= BandageMod.USE_TICKS) {
            ACTIVE.remove(player.getUUID());
            player.heal(BandageMod.HEAL_AMOUNT);
            if (!player.isCreative()) {
                progress.stack.shrink(1);
            }
        }
    }
}
