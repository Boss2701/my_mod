package ru.boss2701.hollow;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

/** Девушка в белой майке. Подошедший игрок попадает в кат-сцену. */
public class Girl extends PathfinderMob {
    /** id игрока, который смотрит кат-сцену, или -1 */
    private static final EntityDataAccessor<Integer> VICTIM =
            SynchedEntityData.defineId(Girl.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SCENE =
            SynchedEntityData.defineId(Girl.class, EntityDataSerializers.INT);

    public static final int SPLIT_AT = 90;
    public static final int END_AT = 140;
    private static final double TRIGGER = 6.0;

    public Girl(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(VICTIM, -1);
        builder.define(SCENE, 0);
    }

    public int victimId() {
        return entityData.get(VICTIM);
    }

    public int scene() {
        return entityData.get(SCENE);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return source.is(DamageTypes.GENERIC_KILL) && super.hurtServer(level, source, amount);
    }

    private static boolean canWatch(Player player) {
        return player.isAlive() && !player.isCreative() && !player.isSpectator();
    }

    private void face(Player player) {
        float yaw = (float) (Math.atan2(player.getZ() - getZ(), player.getX() - getX()) * 180.0 / Math.PI) - 90.0F;
        setYRot(yaw);
        setYBodyRot(yaw);
        setYHeadRot(yaw);
    }

    private static void say(Player player, String key) {
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.sendSystemMessage(Component.translatable(key));
        }
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (victimId() == -1) {
            Player near = level.getNearestPlayer(this, TRIGGER);
            if (near != null && canWatch(near) && hasLineOfSight(near)) {
                entityData.set(VICTIM, near.getId());
                entityData.set(SCENE, 0);
                face(near);
            } else if (tickCount > 20 * 60 * 10 && level.getNearestPlayer(this, 48) == null) {
                discard();
            }
            return;
        }
        if (!(level.getEntity(victimId()) instanceof Player player) || !canWatch(player) || distanceTo(player) > 12) {
            entityData.set(VICTIM, -1);
            entityData.set(SCENE, 0);
            return;
        }
        face(player);
        Events.holdCutscene(player);
        int t = scene() + 1;
        entityData.set(SCENE, t);
        if (t == 5) {
            say(player, "message.hollow.help1");
            playSound(HollowMod.HELP1.get(), 1.5F, 1.0F);
        } else if (t == 45) {
            say(player, "message.hollow.help2");
            playSound(HollowMod.HELP2.get(), 1.5F, 1.0F);
        } else if (t == 75) {
            say(player, "message.hollow.help3");
            playSound(HollowMod.HELP3.get(), 1.5F, 1.0F);
        }
        if (t >= SPLIT_AT) {
            if (t == SPLIT_AT) {
                playSound(SoundEvents.ENDERMAN_SCREAM, 2.0F, 0.5F);
            }
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.REDSTONE_BLOCK.defaultBlockState()),
                    getX(), getY() + 1.1, getZ(), 25, 0.3, 0.5, 0.3, 0.15);
        }
        if (t >= END_AT) {
            Monstrum monster = HollowMod.MONSTER.get().create(level, EntitySpawnReason.EVENT);
            if (monster != null) {
                monster.snapTo(getX(), getY(), getZ(), getYRot(), 0.0F);
                monster.pause(50);
                level.addFreshEntity(monster);
                monster.playSound(SoundEvents.ENDERMAN_SCREAM, 3.0F, 0.6F);
            }
            discard();
        }
    }
}
