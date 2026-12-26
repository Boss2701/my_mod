package ru.boss2701.synth;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.Tags;

/** Молоток-мультитул: руду ломает с одного нажатия, остальные блоки не ломает вовсе. */
public class HammerItem extends Item {
    private static final int COOLDOWN = 8;

    public HammerItem(Item.Properties properties) {
        super(properties);
    }

    private static boolean isOre(BlockState state) {
        return state.is(Tags.Blocks.ORES);
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        return isOre(state) ? 10000.0F : 0.0F;
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        return isOre(state);
    }

    @Override
    public boolean canDestroyBlock(ItemStack stack, BlockState state, Level level, BlockPos pos, LivingEntity entity) {
        return isOre(state) && !(entity instanceof Player player && player.getCooldowns().isOnCooldown(stack));
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
        if (!level.isClientSide()) {
            stack.hurtAndBreak(1, miner, EquipmentSlot.MAINHAND);
        }
        if (miner instanceof Player player) {
            player.getCooldowns().addCooldown(stack, COOLDOWN);
        }
        return true;
    }
}
