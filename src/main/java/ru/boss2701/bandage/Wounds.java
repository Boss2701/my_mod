package ru.boss2701.bandage;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;

/** Раны: брызги, замедление и кровавый след. Всё считает сервер. */
public final class Wounds {
    /** 8 сердец = 16 единиц здоровья */
    private static final float BLEED_LIMIT = 16.0F;
    private static final int SLOW_TICKS = 100;
    /** 5 сердец = 10 единиц здоровья */
    private static final float BLIND_LIMIT = 10.0F;
    private static final int BLIND_TICKS = 60;
    /** сколько после удара капает кровь, даже если здоровья много */
    private static final int DRIP_TICKS = 40;

    private static final Map<UUID, State> STATES = new HashMap<>();

    private static final class State {
        boolean bleeding;
        int hitTicks;
        boolean wasLow;
        int cooldown;
        Vec3 lastDrop = Vec3.ZERO;
    }

    static void init() {
        LivingDamageEvent.BUS.addListener(Wounds::onDamage);
        TickEvent.PlayerTickEvent.Post.BUS.addListener(Wounds::onPlayerTick);
    }

    private static void onDamage(LivingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        if (event.getAmount() <= 0 || !(victim.level() instanceof ServerLevel level)) {
            return;
        }
        // 1. брызги при ударе игрока
        if (event.getSource().getEntity() instanceof Player) {
            spray(level, victim, 25, 0.12);
        }
        // 2 и 3. кровь и замедление после удара или падения
        if (victim instanceof ServerPlayer player && !player.isCreative() && !player.isSpectator()) {
            boolean attacked = event.getSource().getEntity() instanceof LivingEntity;
            if (attacked || event.getSource().is(DamageTypeTags.IS_FALL)) {
                player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, SLOW_TICKS, 1, false, false, true));
                STATES.computeIfAbsent(player.getUUID(), id -> new State()).hitTicks = DRIP_TICKS;
                spray(level, player, 15, 0.08);
                placeBlood(level, player.blockPosition(), 2);
            }
        }
    }

    private static void onPlayerTick(TickEvent.PlayerTickEvent.Post event) {
        if (!(event.player() instanceof ServerPlayer player)) {
            return;
        }
        if (!player.isAlive() || player.isCreative() || player.isSpectator()) {
            STATES.remove(player.getUUID());
            return;
        }
        State state = STATES.computeIfAbsent(player.getUUID(), id -> new State());
        float health = player.getHealth();
        // начинается ниже 8 сердец, проходит только когда их больше 8
        if (health < BLEED_LIMIT) {
            state.bleeding = true;
        } else if (health > BLEED_LIMIT) {
            state.bleeding = false;
        }
        // слепота один раз, когда здоровье опускается ниже 5 сердец
        boolean low = health < BLIND_LIMIT;
        if (low && !state.wasLow) {
            player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, BLIND_TICKS, 0, false, false, true));
        }
        state.wasLow = low;
        if (state.hitTicks > 0) {
            state.hitTicks--;
        }
        if (!state.bleeding && state.hitTicks == 0) {
            return;
        }
        if (state.cooldown > 0) {
            state.cooldown--;
            return;
        }

        // чем меньше здоровья, тем чаще капли и жирнее пятна
        int size;
        int delay;
        if (!state.bleeding || health > 10) {
            size = 1;
            delay = 10;
        } else if (health > 5) {
            size = 2;
            delay = 6;
        } else {
            size = 3;
            delay = 3;
        }
        state.cooldown = delay;

        ServerLevel level = (ServerLevel) player.level();
        spray(level, player, size * 2, 0.02);
        if (player.onGround() && player.position().distanceToSqr(state.lastDrop) > 0.25) {
            placeBlood(level, player.blockPosition(), size);
            state.lastDrop = player.position();
        }
    }

    private static void spray(ServerLevel level, LivingEntity entity, int count, double speed) {
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.REDSTONE_BLOCK.defaultBlockState()),
                entity.getX(), entity.getY() + entity.getBbHeight() * 0.6, entity.getZ(),
                count, 0.2, 0.25, 0.2, speed);
    }

    private static void placeBlood(ServerLevel level, BlockPos pos, int size) {
        BlockState current = level.getBlockState(pos);
        BlockState blood = BandageMod.BLOOD.get().defaultBlockState();
        if (current.is(blood.getBlock())) {
            if (current.getValue(BloodBlock.SIZE) < size) {
                level.setBlockAndUpdate(pos, current.setValue(BloodBlock.SIZE, size));
            }
            return;
        }
        BlockPos below = pos.below();
        if (current.isAir() && level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)) {
            level.setBlockAndUpdate(pos, blood.setValue(BloodBlock.SIZE, size));
        }
    }
}
