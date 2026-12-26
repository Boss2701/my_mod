package ru.boss2701.synth;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(SynthMod.MODID)
public final class SynthMod {
    public static final String MODID = "synth";

    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);

    public static final RegistryObject<MachineBlock.Base> BASE = BLOCKS.register("synth",
            () -> new MachineBlock.Base(props("synth")));
    public static final RegistryObject<MachineBlock.Part> PART = BLOCKS.register("part",
            () -> new MachineBlock.Part(props("part").noLootTable()));
    public static final RegistryObject<MachineBlock.Screen> SCREEN = BLOCKS.register("core",
            () -> new MachineBlock.Screen(props("core").noLootTable()));
    public static final RegistryObject<MachineBlock.Timer> TIMER = BLOCKS.register("top",
            () -> new MachineBlock.Timer(props("top").noLootTable()));
    public static final RegistryObject<MachineBlock.Lever> LEVER = BLOCKS.register("lever",
            () -> new MachineBlock.Lever(props("lever").noLootTable()));
    public static final RegistryObject<MachineBlock.Lamp> LAMP = BLOCKS.register("lamp",
            () -> new MachineBlock.Lamp(props("lamp").noLootTable()
                    .lightLevel(state -> state.getValue(MachineBlock.LIT) ? 12 : 0)));
    public static final RegistryObject<MachineBlock.Slot> SLOT = BLOCKS.register("slot",
            () -> new MachineBlock.Slot(props("slot").noLootTable()));

    public static final RegistryObject<Item> SYNTH_ITEM = ITEMS.register("synth",
            () -> new BlockItem(BASE.get(), new Item.Properties().setId(ITEMS.key("synth")).useBlockDescriptionPrefix()));
    public static final RegistryObject<Item> BATTERY = ITEMS.register("battery",
            () -> new BatteryItem(new Item.Properties().setId(ITEMS.key("battery")).durability(100)));

    private static BlockBehaviour.Properties props(String name) {
        return BlockBehaviour.Properties.of()
                .setId(BLOCKS.key(name))
                .strength(3.0F)
                .noOcclusion()
                .pushReaction(PushReaction.BLOCK);
    }

    public SynthMod(FMLJavaModLoadingContext context) {
        BLOCKS.register(context.getModBusGroup());
        ITEMS.register(context.getModBusGroup());
        BuildCreativeModeTabContentsEvent.BUS.addListener(SynthMod::addToCreativeTab);
    }

    private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(SYNTH_ITEM.get());
            event.accept(BATTERY.get());
        }
    }
}
