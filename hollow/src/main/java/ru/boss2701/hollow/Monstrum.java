package ru.boss2701.hollow;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Длинный тонкий монстр. Ранить можно только особым мечом. */
public class Monstrum extends Monster {
    /** высота в десятых долях блока: 19..39 */
    private static final EntityDataAccessor<Integer> HEIGHT =
            SynchedEntityData.defineId(Monstrum.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> CHASING =
            SynchedEntityData.defineId(Monstrum.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> LICKING =
            SynchedEntityData.defineId(Monstrum.class, EntityDataSerializers.BOOLEAN);
    private static final double CHASE_SPEED = 1.0;
    /** скорость согнувшись относительно обычной */
    private static final double CROUCH_SPEED = 0.45;
    private static final int LICK_TICKS = 70;
    private static final int TALL = 39;
    private static final int LOW = 19;

    private int pause;
    private Vec3 goal;

    /** 0 - стоит прямо, 1 - полностью согнулся; только для отрисовки */
    public float bend;
    public float bendOld;

    public Monstrum(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 60.0)
                .add(Attributes.ATTACK_DAMAGE, 6.0)
                .add(Attributes.MOVEMENT_SPEED, 0.23)
                .add(Attributes.STEP_HEIGHT, 1.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8)
                .add(Attributes.FOLLOW_RANGE, 48.0);
    }

    public boolean isLicking() {
        return entityData.get(LICKING);
    }

    /** чем сильнее согнулся, тем медленнее */
    private double currentSpeed() {
        double low = (TALL - entityData.get(HEIGHT)) / (double) (TALL - LOW);
        return CHASE_SPEED * (1.0 - (1.0 - CROUCH_SPEED) * low);
    }

    public boolean isChasing() {
        return entityData.get(CHASING);
    }

    private void setChasing(boolean chasing) {
        if (chasing && !isChasing()) {
            playSound(SoundEvents.ENDERMAN_SCREAM, 3.0F, 0.5F);
        }
        entityData.set(CHASING, chasing);
    }

    public void pause(int ticks) {
        pause = ticks;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(HEIGHT, TALL);
        builder.define(CHASING, false);
        builder.define(LICKING, false);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        if (HEIGHT.equals(accessor)) {
            refreshDimensions();
        }
    }

    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        float height = entityData.get(HEIGHT) / 10.0F;
        return EntityDimensions.scalable(0.9F, height).withEyeHeight(height - 0.4F);
    }

    @Override
    public void tick() {
        super.tick();
        bendOld = bend;
        float wanted = (TALL - entityData.get(HEIGHT)) / (float) (TALL - LOW);
        bend += Math.clamp(wanted - bend, -0.1F, 0.1F);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean blade = source.getEntity() instanceof Player player
                && source.getDirectEntity() == player
                && player.getMainHandItem().is(HollowMod.BLADE.get());
        if (blade || source.is(DamageTypes.GENERIC_KILL) || source.is(DamageTypes.FELL_OUT_OF_WORLD)) {
            return super.hurtServer(level, source, amount);
        }
        return false;
    }

    /** Сколько свободных блоков над точкой (не больше 4). */
    private int headroom(double x, double z) {
        BlockPos pos = BlockPos.containing(x, getY() + 0.1, z);
        // ступенька впереди - считаем высоту над ней
        if (!level().getBlockState(pos).getCollisionShape(level(), pos).isEmpty()) {
            pos = pos.above();
        }
        for (int i = 0; i < 4; i++) {
            BlockPos up = pos.above(i);
            if (!level().getBlockState(up).getCollisionShape(level(), up).isEmpty()) {
                return i;
            }
        }
        return 4;
    }

    private void updateHeight(Vec3 to) {
        int free = headroom(getX(), getZ());
        if (to != null) {
            Vec3 dir = to.subtract(position()).multiply(1, 0, 1).normalize();
            for (double d = 0.6; d <= 1.6; d += 0.5) {
                int ahead = headroom(getX() + dir.x * d, getZ() + dir.z * d);
                // совсем низко - это стена, а не проход
                if (ahead >= 2) {
                    free = Math.min(free, ahead);
                }
            }
        }
        int height = Math.clamp(free * 10 - 1, LOW, TALL);
        if (height != entityData.get(HEIGHT)) {
            entityData.set(HEIGHT, height);
        }
    }

    /** Самое близкое к игроку пятно крови из мода "Бинт и ранения". */
    private Vec3 findBlood(Player prey) {
        BlockPos best = null;
        double bestScore = Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.betweenClosed(blockPosition().offset(-16, -4, -16), blockPosition().offset(16, 4, 16))) {
            if (level().getBlockState(pos).isAir()) {
                continue;
            }
            if (!BuiltInRegistries.BLOCK.getKey(level().getBlockState(pos).getBlock()).toString().equals("bandage:blood")) {
                continue;
            }
            double score = pos.distSqr(prey.blockPosition());
            if (score < bestScore) {
                bestScore = score;
                best = pos.immutable();
            }
        }
        return best == null ? null : Vec3.atBottomCenterOf(best);
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (pause > 0) {
            pause--;
            setChasing(false);
            if (pause == 0) {
                entityData.set(LICKING, false);
            } else if (isLicking() && pause % 18 == 0) {
                playSound(SoundEvents.GENERIC_DRINK.value(), 1.2F, 0.6F);
            }
            getNavigation().stop();
            updateHeight(null);
            return;
        }
        Player prey = level.getNearestPlayer(this, 48.0);
        if (prey == null || prey.isCreative() || prey.isSpectator() || !prey.isAlive()) {
            goal = null;
            setChasing(false);
            updateHeight(null);
            return;
        }
        getLookControl().setLookAt(prey, 30.0F, 30.0F);
        boolean sees = hasLineOfSight(prey);
        if (sees) {
            goal = prey.position();
        } else if (tickCount % 20 == 0) {
            Vec3 blood = findBlood(prey);
            if (blood != null) {
                goal = blood;
            }
        }
        updateHeight(goal);
        // погоня: видит жертву или идёт по крови
        boolean chasing = goal != null && distanceToSqr(goal) > 2.0;
        setChasing(chasing);
        if (chasing && tickCount % 80 == 0) {
            playSound(SoundEvents.ENDERMAN_SCREAM, 3.0F, 0.45F + random.nextFloat() * 0.25F);
        }
        if (goal != null && tickCount % 5 == 0) {
            boolean path = getNavigation().moveTo(goal.x, goal.y, goal.z, currentSpeed());
            // путь не найден (низкий проход) - идём напрямую
            if (!path || (sees && distanceTo(prey) < 5)) {
                getNavigation().stop();
                getMoveControl().setWantedPosition(goal.x, goal.y, goal.z, currentSpeed());
            }
        }
        double dx = prey.getX() - getX();
        double dz = prey.getZ() - getZ();
        double dy = prey.getY() - getY();
        if (sees && dx * dx + dz * dz < 2.6 * 2.6 && dy > -2 && dy < 4) {
            swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            if (prey.hurtServer(level, damageSources().mobAttack(this), 6.0F)) {
                pause = LICK_TICKS;
                entityData.set(LICKING, true);
                getNavigation().stop();
                getMoveControl().setWantedPosition(getX(), getY(), getZ(), 0.0);
            }
        }
    }
}
