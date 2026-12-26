package ru.boss2701.hypno;

import java.util.List;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;

/** Кто сейчас под гипнозом. Условие одинаковое на сервере и клиенте. */
public final class Hypnosis {
    private static final Identifier FREEZE = Identifier.fromNamespaceAndPath(HypnoMod.MODID, "hypnosis");

    static void init() {
        TickEvent.PlayerTickEvent.Post.BUS.addListener(Hypnosis::onPlayerTick);
    }

    /** Монстр с открытым клювом, на которого смотрит игрок, или null. */
    static Hypnotizer source(Player player) {
        if (!player.isAlive() || player.isCreative() || player.isSpectator()) {
            return null;
        }
        List<Hypnotizer> near = player.level().getEntitiesOfClass(Hypnotizer.class,
                player.getBoundingBox().inflate(7.0));
        for (Hypnotizer mob : near) {
            if (!mob.isAlive() || !mob.isMouthOpen()) {
                continue;
            }
            Vec3 to = mob.getBoundingBox().getCenter().subtract(player.getEyePosition());
            if (to.length() <= 7.0 && player.getViewVector(1.0F).dot(to.normalize()) > 0.82
                    && player.hasLineOfSight(mob)) {
                return mob;
            }
        }
        return null;
    }

    private static void onPlayerTick(TickEvent.PlayerTickEvent.Post event) {
        if (!(event.player() instanceof ServerPlayer player)) {
            return;
        }
        boolean frozen = source(player) != null;
        freeze(player.getAttribute(Attributes.MOVEMENT_SPEED), frozen);
        freeze(player.getAttribute(Attributes.JUMP_STRENGTH), frozen);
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
}
