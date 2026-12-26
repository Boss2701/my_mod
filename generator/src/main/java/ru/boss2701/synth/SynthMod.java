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

    /** нижняя часть */
    public static final RegistryObject<PartBlock> BASE = BLOCKS.register("synth",
            () -> new PartBlock.Base(props("synth")));
    /** круг, рычаг и выдача */
    public static final RegistryObject<PartBlock.Core> CORE = BLOCKS.register("core",
            () -> new PartBlock.Core(props("core").noLootTable()));
    /** таймер и лампа */
    public static final RegistryObject<PartBlock.Top> TOP = BLOCKS.register("top",
            () -> new PartBlock.Top(props("top").noLootTable()
                    .lightLevel(state -> state.getValue(PartBlock.ON) ? 10 : 0)));

    public static final RegistryObject<Item> SYNTH_ITEM = ITEMS.register("synth",
            () -> new BlockItem(BASE.get(), new Item.Properties().setId(ITEMS.key("synth")).useBlockDescriptionPrefix()));

    private static BlockBehaviour.Properties props(String name) {
        return BlockBehaviour.Properties.of()
                .setId(BLOCKS.key(name))
                .strength(3.0F)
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
        }
    }
}
