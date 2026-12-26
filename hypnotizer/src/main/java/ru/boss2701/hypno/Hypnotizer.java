package ru.boss2701.hypno;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Медленный летающий монстр: не выше 3 блоков, гипнотизирует кристаллом в клюве. */
public class Hypnotizer extends Monster {
    private static final EntityDataAccessor<Boolean> MOUTH_OPEN =
            SynchedEntityData.defineId(Hypnotizer.class, EntityDataSerializers.BOOLEAN);

    private static final double SPEED = 0.07;
    private static final double SEE_RANGE = 16.0;
    private static final double OPEN_RANGE = 5.0;
    private static final double MAX_HEIGHT = 3.0;

    private int attackCooldown;
    /** после удара клюв закрыт, чтобы игрок мог убежать */
    private int rest;

    /** 0 - клюв закрыт, 1 - открыт; только для отрисовки */
    public float mouth;
    public float mouthOld;

    public Hypnotizer(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 24.0)
                .add(Attributes.ATTACK_DAMAGE, 6.0)
                .add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.FOLLOW_RANGE, SEE_RANGE);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(MOUTH_OPEN, false);
    }

    public boolean isMouthOpen() {
        return entityData.get(MOUTH_OPEN);
    }

    @Override
    public void tick() {
        super.tick();
        mouthOld = mouth;
        mouth = Math.clamp(mouth + (isMouthOpen() ? 0.12F : -0.12F), 0.0F, 1.0F);
    }

    /** Высота над ближайшей опорой снизу. */
    private double heightAboveGround() {
        BlockPos pos = blockPosition();
        for (int i = 0; i <= 8; i++) {
            BlockPos below = pos.below(i);
            if (!level().getBlockState(below).getCollisionShape(level(), below).isEmpty()) {
                return getY() - (below.getY() + 1);
            }
        }
        return 8.0;
    }

    private Player findPlayer() {
        Player player = level().getNearestPlayer(this, SEE_RANGE);
        if (player == null || player.isCreative() || player.isSpectator() || !player.isAlive()
                || !hasLineOfSight(player)) {
            return null;
        }
        return player;
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (attackCooldown > 0) {
            attackCooldown--;
        }
        if (rest > 0) {
            rest--;
        }
        Player player = findPlayer();
        double height = heightAboveGround();
        double vx = 0;
        double vz = 0;
        double wantedHeight = 1.2 + Math.sin(tickCount * 0.08) * 0.3;
        double vy = (wantedHeight - height) * 0.1;

        if (player != null) {
            double dx = player.getX() - getX();
            double dz = player.getZ() - getZ();
            double flat = Math.sqrt(dx * dx + dz * dz);
            float yaw = (float) (Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F;
            setYRot(yaw);
            setYBodyRot(yaw);
            setYHeadRot(yaw);
            if (flat > 1.4 && rest == 0) {
                vx = dx / flat * SPEED;
                vz = dz / flat * SPEED;
            }
            // подлетает на высоту игрока, но не выше 3 блоков от земли
            double targetY = player.getY();
            vy = (targetY - getY()) * 0.1;
            entityData.set(MOUTH_OPEN, rest == 0 && distanceTo(player) <= OPEN_RANGE + 1.0);
            if (attackCooldown == 0 && rest == 0
                    && getBoundingBox().inflate(0.6).intersects(player.getBoundingBox())) {
                if (player.hurtServer(level, damageSources().mobAttack(this), 6.0F)) {
                    attackCooldown = 30;
                    rest = 80;
                    entityData.set(MOUTH_OPEN, false);
                }
            }
        } else {
            entityData.set(MOUTH_OPEN, false);
        }

        vy = Math.clamp(vy, -0.08, 0.08);
        if (height >= MAX_HEIGHT && vy > -0.05) {
            vy = -0.05;
        }
        Vec3 old = getDeltaMovement();
        // сохраняем отбрасывание от ударов, пока существо «ранено»
        if (hurtTime == 0) {
            setDeltaMovement(vx, vy, vz);
        } else {
            setDeltaMovement(old.x, Math.min(old.y, vy), old.z);
        }
    }
}
