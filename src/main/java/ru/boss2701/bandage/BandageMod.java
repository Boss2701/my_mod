package ru.boss2701.bandage;

import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(BandageMod.MODID)
public final class BandageMod {
    public static final String MODID = "bandage";
    /** 5 секунд */
    public static final int USE_TICKS = 100;
    /** 4 сердца = 8 единиц здоровья */
    public static final float HEAL_AMOUNT = 8.0F;

    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);

    public static final RegistryObject<Item> BANDAGE = ITEMS.register("bandage",
            () -> new Item(new Item.Properties().setId(ITEMS.key("bandage")).stacksTo(16)));

    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);

    public static final RegistryObject<BloodBlock> BLOOD = BLOCKS.register("blood",
            () -> new BloodBlock(BlockBehaviour.Properties.of()
                    .setId(BLOCKS.key("blood"))
                    .noCollision()
                    .instabreak()
                    .replaceable()
                    .noLootTable()
                    .pushReaction(PushReaction.DESTROY)));

    public BandageMod(FMLJavaModLoadingContext context) {
        BLOCKS.register(context.getModBusGroup());
        ITEMS.register(context.getModBusGroup());
        BuildCreativeModeTabContentsEvent.BUS.addListener(BandageMod::addToCreativeTab);
        BandageNetwork.init();
        BandageServer.init();
        Wounds.init();
        if (FMLEnvironment.dist == Dist.CLIENT) {
            BandageClient.init();
        }
    }

    private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(BANDAGE.get());
        }
    }
}
