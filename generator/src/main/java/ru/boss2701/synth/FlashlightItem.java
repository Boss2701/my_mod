package ru.boss2701.synth;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;

/** Ручной фонарь со съёмной батареей и отдельным зарядом. */
public final class FlashlightItem extends Item {
    private static final String INSTALLED = "BatteryInstalled";
    private static final String CHARGE = "BatteryCharge";
    private static final String ON = "FlashlightOn";

    public FlashlightItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    private static CompoundTag data(ItemStack stack) {
        CustomData custom = stack.get(DataComponents.CUSTOM_DATA);
        return custom == null ? new CompoundTag() : custom.copyTag();
    }

    private static void save(ItemStack stack, CompoundTag tag) {
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    public static boolean hasBattery(ItemStack stack) {
        return data(stack).getBooleanOr(INSTALLED, false);
    }

    public static boolean isOn(ItemStack stack) {
        CompoundTag tag = data(stack);
        return tag.getBooleanOr(INSTALLED, false)
                && tag.getBooleanOr(ON, false)
                && tag.getIntOr(CHARGE, 0) > 0;
    }

    public static int charge(ItemStack stack) {
        return data(stack).getIntOr(CHARGE, 0);
    }

    public static boolean installBattery(ItemStack flashlight, int charge) {
        CompoundTag tag = data(flashlight);
        if (tag.getBooleanOr(INSTALLED, false)) return false;
        tag.putBoolean(INSTALLED, true);
        tag.putBoolean(ON, false);
        tag.putInt(CHARGE, Math.max(0, Math.min(100, charge)));
        save(flashlight, tag);
        return true;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        // Shift + right click safely removes the installed battery for recharging or replacement.
        if (player.isShiftKeyDown()) {
            CompoundTag tag = data(stack);
            if (!tag.getBooleanOr(INSTALLED, false)) {
                if (player instanceof ServerPlayer serverPlayer) {
                    serverPlayer.sendOverlayMessage(Component.translatable("message.synth.flashlight_no_battery"));
                }
                return InteractionResult.FAIL;
            }
            int remainingCharge = Math.max(0, Math.min(100, tag.getIntOr(CHARGE, 0)));
            tag.putBoolean(ON, false);
            tag.putBoolean(INSTALLED, false);
            tag.remove(CHARGE);
            save(stack, tag);
            if (!level.isClientSide()) {
                ItemStack returnedBattery = new ItemStack(SynthMod.BATTERY.get());
                returnedBattery.setDamageValue(100 - remainingCharge);
                if (!player.getInventory().add(returnedBattery)) {
                    player.drop(returnedBattery, false);
                }
                if (player instanceof ServerPlayer serverPlayer) {
                    serverPlayer.sendOverlayMessage(Component.translatable("message.synth.flashlight_battery_removed"));
                }
                level.playSound(null, player.blockPosition(), SoundEvents.IRON_TRAPDOOR_OPEN,
                        SoundSource.PLAYERS, 0.8F, 1.2F);
            }
            player.swing(hand);
            return InteractionResult.SUCCESS;
        }

        if (!hasBattery(stack)) {
            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.sendOverlayMessage(Component.translatable("message.synth.flashlight_no_battery"));
            }
            return InteractionResult.FAIL;
        }
        CompoundTag tag = data(stack);
        int charge = tag.getIntOr(CHARGE, 0);
        if (charge <= 0) {
            tag.putBoolean(ON, false);
            save(stack, tag);
            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.sendOverlayMessage(Component.translatable("message.synth.flashlight_empty"));
            }
            return InteractionResult.FAIL;
        }
        boolean next = !tag.getBooleanOr(ON, false);
        tag.putBoolean(ON, next);
        save(stack, tag);
        if (!level.isClientSide()) {
            level.playSound(null, player.blockPosition(),
                    next ? SoundEvents.LEVER_CLICK : SoundEvents.STONE_BUTTON_CLICK_OFF,
                    SoundSource.PLAYERS, 0.7F, next ? 1.35F : 0.9F);
        }
        player.swing(hand);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity holder, EquipmentSlot slot) {
        super.inventoryTick(stack, level, holder, slot);
        if (!(holder instanceof Player player) || !isOn(stack) || level.getGameTime() % 20 != 0) return;
        if (player.getMainHandItem() != stack && player.getOffhandItem() != stack) return;

        CompoundTag tag = data(stack);
        int nextCharge = Math.max(0, tag.getIntOr(CHARGE, 0) - 1);
        tag.putInt(CHARGE, nextCharge);
        if (nextCharge == 0) tag.putBoolean(ON, false);
        save(stack, tag);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return hasBattery(stack);
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * charge(stack) / 100.0F);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0xDDEEFF;
    }
}
