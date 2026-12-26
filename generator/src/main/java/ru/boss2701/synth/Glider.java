package ru.boss2701.synth;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.EntityMountEvent;

/**
 * Летающая доска. Управление: WASD, пробел - вверх, Ctrl - вниз, Shift - нитро.
 * Слезть: приземлиться, остановиться и нажать Shift.
 */
public class Glider extends Mob {
    /** заряд в тиках полёта (200 тиков = 1%), -1 - батареи нет */
    private static final EntityDataAccessor<Integer> ENERGY =
            SynchedEntityData.defineId(Glider.class, EntityDataSerializers.INT);
    /** запас нитро 0..100 */
    private static final EntityDataAccessor<Integer> NITRO =
            SynchedEntityData.defineId(Glider.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> BOOST =
            SynchedEntityData.defineId(Glider.class, EntityDataSerializers.BOOLEAN);

    private static final int TICKS_PER_PERCENT = 200;
    /** скорость полёта с бегом в креативе, блоков за тик */
    private static final double SPEED = 1.08;
    private static final double NITRO_FACTOR = 1.5;

    public Glider(EntityType<? extends Mob> type, Level level) {
        super(type, level);
        setNoGravity(true);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 20.0);
    }

    static void initEvents() {
        EntityMountEvent.BUS.addListener(Glider::onMount);
    }

    /** Shift в полёте - это нитро, а не «слезть». */
    private static boolean onMount(EntityMountEvent event) {
        if (event.isMounting() || event.getLevel().isClientSide()
                || !(event.getEntityBeingMounted() instanceof Glider glider)
                || !(event.getEntityMounting() instanceof Player player)) {
            return false;
        }
        boolean landed = glider.landed() && glider.getDeltaMovement().horizontalDistance() < 0.08;
        return player.isAlive() && glider.isAlive() && !glider.isRemoved() && !landed;
    }

    /** onGround() не годится: у неподвижно стоящего глайдера без гравитации он всегда false. */
    private boolean landed() {
        return !level().noCollision(this, getBoundingBox().move(0.0, -0.2, 0.0));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ENERGY, -1);
        builder.define(NITRO, 100);
        builder.define(BOOST, false);
    }

    /** Заряд в процентах, -1 - нет батареи. */
    public int percent() {
        int energy = entityData.get(ENERGY);
        return energy < 0 ? -1 : (energy + TICKS_PER_PERCENT - 1) / TICKS_PER_PERCENT;
    }

    public int nitro() {
        return entityData.get(NITRO);
    }

    public boolean isBoosting() {
        return entityData.get(BOOST);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Energy", entityData.get(ENERGY));
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        entityData.set(ENERGY, input.getIntOr("Energy", -1));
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
    public LivingEntity getControllingPassenger() {
        return null;
    }

    private ItemStack battery() {
        ItemStack stack = new ItemStack(SynthMod.BATTERY.get());
        stack.setDamageValue(100 - percent());
        return stack;
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (held.is(SynthMod.BATTERY.get())) {
            if (!level().isClientSide()) {
                ItemStack old = percent() >= 0 ? battery() : ItemStack.EMPTY;
                entityData.set(ENERGY, BatteryItem.charge(held) * TICKS_PER_PERCENT);
                held.shrink(1);
                if (!old.isEmpty()) {
                    player.getInventory().placeItemBackInInventory(old);
                }
                playSound(SoundEvents.LEVER_CLICK, 0.8F, 1.4F);
            }
            return InteractionResult.SUCCESS;
        }
        if (getPassengers().isEmpty()) {
            if (!level().isClientSide()) {
                player.startRiding(this);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    /** Удар по пустому глайдеру возвращает его (и батарею) в предметы. */
    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypes.GENERIC_KILL)) {
            return super.hurtServer(level, source, amount);
        }
        if (isRemoved() || !(source.getEntity() instanceof Player player) || getPassengers().contains(player)) {
            return false;
        }
        if (percent() >= 0) {
            spawnAtLocation(level, battery());
        }
        spawnAtLocation(level, new ItemStack(SynthMod.GLIDER_ITEM.get()));
        discard();
        return true;
    }

    @Override
    public void travel(Vec3 input) {
        move(net.minecraft.world.entity.MoverType.SELF, getDeltaMovement());
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        Entity rider = getFirstPassenger();
        int energy = entityData.get(ENERGY);
        int nitro = nitro();
        Vec3 old = getDeltaMovement();
        Vec3 target = new Vec3(0, -0.08, 0);
        double response = 0.15;
        boolean boost = false;

        if (rider instanceof ServerPlayer player) {
            player.resetFallDistance();
            setYRot(player.getYRot());
            setYBodyRot(player.getYRot());
            setYHeadRot(player.getYRot());
            Input keys = player.getLastClientInput();
            double forward = (keys.forward() ? 1 : 0) - (keys.backward() ? 1 : 0);
            double side = (keys.left() ? 1 : 0) - (keys.right() ? 1 : 0);
            boolean moving = forward != 0 || side != 0;
            if (energy > 0) {
                double yaw = Math.toRadians(player.getYRot());
                Vec3 dir = new Vec3(-Math.sin(yaw) * forward + Math.cos(yaw) * side, 0,
                        Math.cos(yaw) * forward + Math.sin(yaw) * side);
                boost = keys.shift() && moving && nitro > 0;
                double speed = SPEED * (boost ? NITRO_FACTOR : 1.0);
                double vy = keys.jump() ? 0.45 : keys.sprint() ? -0.45 : 0.0;
                Vec3 flat = moving ? dir.normalize().scale(speed) : Vec3.ZERO;
                target = new Vec3(flat.x, vy, flat.z);
                if (!landed() || moving || vy > 0) {
                    entityData.set(ENERGY, Math.max(0, energy - (boost ? 2 : 1)));
                }
            }
        }
        if (boost) {
            entityData.set(NITRO, nitro - 1);
        } else if (nitro < 100 && tickCount % 2 == 0) {
            entityData.set(NITRO, nitro + 1);
        }
        entityData.set(BOOST, boost);
        setDeltaMovement(old.add(target.subtract(old).scale(response)));
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide() && isBoosting()) {
            double yaw = Math.toRadians(getYRot());
            double bx = Math.sin(yaw);
            double bz = -Math.cos(yaw);
            for (int i = 0; i < 6; i++) {
                double side = (i % 2 == 0 ? 0.3 : -0.3);
                double back = 1.0 + random.nextDouble() * 0.6;
                level().addParticle(ParticleTypes.SOUL_FIRE_FLAME,
                        getX() + bx * back + Math.cos(yaw) * side, getY() + 0.2,
                        getZ() + bz * back + Math.sin(yaw) * side, bx * 0.15, 0.0, bz * 0.15);
            }
        }
    }
}
