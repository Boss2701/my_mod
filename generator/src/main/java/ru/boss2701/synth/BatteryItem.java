package ru.boss2701.synth;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Батарея: заряд 0-100% хранится как «прочность», полоска всегда видна и синяя. */
public class BatteryItem extends Item {
    public BatteryItem(Item.Properties properties) {
        super(properties);
    }

    public static int charge(ItemStack stack) {
        return Math.max(0, 100 - stack.getDamageValue());
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * charge(stack) / 100.0F);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0x2A9DFF;
    }
}
