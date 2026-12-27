package ru.boss2701.synth;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
/** Съёмная батарея со шкалой заряда. */
public class BatteryItem extends Item {
 public BatteryItem(Item.Properties properties){super(properties);}
 public static int charge(ItemStack stack){return Math.max(0,100-stack.getDamageValue());}
 @Override public InteractionResult use(Level level,Player player,InteractionHand hand){
  ItemStack battery=player.getItemInHand(hand);
  InteractionHand other=hand==InteractionHand.MAIN_HAND?InteractionHand.OFF_HAND:InteractionHand.MAIN_HAND;
  ItemStack flashlight=player.getItemInHand(other);
  if(!flashlight.is(SynthMod.FLASHLIGHT.get())) return InteractionResult.PASS;
  if(FlashlightItem.hasBattery(flashlight)){
   if(player instanceof ServerPlayer serverPlayer){
    serverPlayer.sendOverlayMessage(Component.translatable("message.synth.flashlight_battery_already_installed"));
   }
   return InteractionResult.FAIL;
  }
  if(!level.isClientSide()){
   FlashlightItem.installBattery(flashlight,charge(battery)); battery.shrink(1);
   level.playSound(null,player.blockPosition(),net.minecraft.sounds.SoundEvents.IRON_TRAPDOOR_CLOSE,net.minecraft.sounds.SoundSource.PLAYERS,0.8F,1.25F);
  }
  player.swing(hand); return InteractionResult.SUCCESS;
 }
 @Override public boolean isBarVisible(ItemStack stack){return true;}
 @Override public int getBarWidth(ItemStack stack){return Math.round(13.0F*charge(stack)/100.0F);}
 @Override public int getBarColor(ItemStack stack){return 0xDDEEFF;}
}