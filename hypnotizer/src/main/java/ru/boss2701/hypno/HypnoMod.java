package ru.boss2701.hypno;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(HypnoMod.MODID)
public final class HypnoMod {
    public static final String MODID = "hypno";

    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);

    public static final RegistryObject<EntityType<Hypnotizer>> HYPNOTIZER = ENTITIES.register("hypnotizer",
            () -> EntityType.Builder.of(Hypnotizer::new, MobCategory.MONSTER)
                    .sized(2.0F, 2.0F)
                    .eyeHeight(1.0F)
                    .clientTrackingRange(10)
                    .build(ENTITIES.key("hypnotizer")));

    public static final RegistryObject<Item> SPAWN_EGG = ITEMS.register("hypnotizer_spawn_egg",
            () -> new SpawnEggItem(new Item.Properties()
                    .setId(ITEMS.key("hypnotizer_spawn_egg"))
                    .spawnEgg(HYPNOTIZER.get())));

    public HypnoMod(FMLJavaModLoadingContext context) {
        ENTITIES.register(context.getModBusGroup());
        ITEMS.register(context.getModBusGroup());
        EntityAttributeCreationEvent.BUS.addListener(HypnoMod::attributes);
        BuildCreativeModeTabContentsEvent.BUS.addListener(HypnoMod::creativeTab);
        Hypnosis.init();
        if (FMLEnvironment.dist == Dist.CLIENT) {
            HypnoClient.init();
        }
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(HYPNOTIZER.get(), Hypnotizer.createAttributes().build());
    }

    private static void creativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(SPAWN_EGG.get());
        }
    }
}
