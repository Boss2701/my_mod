package ru.boss2701.revolver;

import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Separate, fictional game-prop mod. This first milestone registers the
 * display model and collectible arcane cartridges; gameplay animation is
 * added in the next development pass.
 */
@Mod(RevolverMod.MODID)
public final class RevolverMod {
    public static final String MODID = "revolver";

    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MODID);

    public static final RegistryObject<Item> REVOLVER = ITEMS.register("revolver",
            () -> new Item(new Item.Properties()
                    .setId(ITEMS.key("revolver"))
                    .stacksTo(1)));

    public static final RegistryObject<Item> ARCANE_CARTRIDGE = ITEMS.register("arcane_cartridge",
            () -> new Item(new Item.Properties()
                    .setId(ITEMS.key("arcane_cartridge"))
                    .stacksTo(16)));

    public RevolverMod(FMLJavaModLoadingContext context) {
        ITEMS.register(context.getModBusGroup());
        BuildCreativeModeTabContentsEvent.BUS.addListener(event -> {
            if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
                event.accept(REVOLVER.get());
                event.accept(ARCANE_CARTRIDGE.get());
            }
        });
    }
}
