package ru.boss2701.hollow;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;

/** Заморозка игрока во время кат-сцены и редкое появление девушки. */
public final class Events {
    private static final Identifier FREEZE = Identifier.fromNamespaceAndPath(HollowMod.MODID, "cutscene");
    private static final Map<UUID, Integer> HELD = new HashMap<>();

    static void init() {
        TickEvent.PlayerTickEvent.Post.BUS.addListener(Events::onPlayerTick);
        LivingDamageEvent.BUS.addListener(Events::onDamage);
    }

    static void holdCutscene(Player player) {
        HELD.put(player.getUUID(), 3);
    }

    /** Во время кат-сцены игрок неуязвим. */
    private static void onDamage(LivingDamageEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity instanceof ServerPlayer && HELD.containsKey(entity.getUUID())) {
            event.setAmount(0);
        }
    }

    private static void onPlayerTick(TickEvent.PlayerTickEvent.Post event) {
        if (!(event.player() instanceof ServerPlayer player)) {
            return;
        }
        Integer left = HELD.get(player.getUUID());
        boolean frozen = left != null && left > 0;
        if (frozen) {
            HELD.put(player.getUUID(), left - 1);
        } else {
            HELD.remove(player.getUUID());
        }
        freeze(player.getAttribute(Attributes.MOVEMENT_SPEED), frozen);
        freeze(player.getAttribute(Attributes.JUMP_STRENGTH), frozen);
        // примерно раз в 20 минут
        if (player.tickCount % 1200 == 0 && player.getRandom().nextInt(20) == 0) {
            trySpawn(player);
        }
    }

    private static void freeze(AttributeInstance attribute, boolean frozen) {
        if (attribute == null) {
            return;
        }
        if (!frozen) {
            attribute.removeModifier(FREEZE);
        } else if (!attribute.hasModifier(FREEZE)) {
            attribute.addTransientModifier(new AttributeModifier(FREEZE, -1.0,
                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    private static void trySpawn(ServerPlayer player) {
        ServerLevel level = (ServerLevel) player.level();
        if (player.isCreative() || player.isSpectator() || level.dimension() != Level.OVERWORLD
                || !level.canSeeSky(player.blockPosition().above())) {
            return;
        }
        AABB area = player.getBoundingBox().inflate(128);
        if (!level.getEntitiesOfClass(Girl.class, area).isEmpty()
                || !level.getEntitiesOfClass(Monstrum.class, area).isEmpty()) {
            return;
        }
        double angle = player.getRandom().nextDouble() * Math.PI * 2;
        BlockPos around = BlockPos.containing(player.getX() + Math.cos(angle) * 20, player.getY(),
                player.getZ() + Math.sin(angle) * 20);
        BlockPos pos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, around);
        if (!level.getFluidState(pos.below()).isEmpty()) {
            return;
        }
        Girl girl = HollowMod.GIRL.get().create(level, EntitySpawnReason.EVENT);
        if (girl != null) {
            girl.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
            level.addFreshEntity(girl);
        }
    }
}
