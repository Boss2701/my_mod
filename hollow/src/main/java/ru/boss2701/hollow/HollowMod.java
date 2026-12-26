package ru.boss2701.hollow;

import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.ToolMaterial;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(HollowMod.MODID)
public final class HollowMod {
    public static final String MODID = "hollow";

    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);

    public static final RegistryObject<EntityType<Girl>> GIRL = ENTITIES.register("girl",
            () -> EntityType.Builder.of(Girl::new, MobCategory.MISC)
                    .sized(0.6F, 1.8F).eyeHeight(1.62F).clientTrackingRange(8)
                    .build(ENTITIES.key("girl")));
    public static final RegistryObject<EntityType<Monstrum>> MONSTER = ENTITIES.register("monster",
            () -> EntityType.Builder.of(Monstrum::new, MobCategory.MONSTER)
                    .sized(0.9F, 3.9F).clientTrackingRange(10)
                    .build(ENTITIES.key("monster")));

    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, MODID);
    public static final RegistryObject<SoundEvent> HELP1 = sound("girl.help1");
    public static final RegistryObject<SoundEvent> HELP2 = sound("girl.help2");
    public static final RegistryObject<SoundEvent> HELP3 = sound("girl.help3");

    private static RegistryObject<SoundEvent> sound(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(MODID, name)));
    }

    public static final RegistryObject<Item> BLADE = ITEMS.register("bedrock_blade",
            () -> new Item(new Item.Properties().setId(ITEMS.key("bedrock_blade"))
                    .sword(ToolMaterial.NETHERITE, 15.0F, -2.4F)));
    public static final RegistryObject<Item> GIRL_EGG = ITEMS.register("girl_spawn_egg",
            () -> new SpawnEggItem(new Item.Properties().setId(ITEMS.key("girl_spawn_egg")).spawnEgg(GIRL.get())));
    public static final RegistryObject<Item> MONSTER_EGG = ITEMS.register("monster_spawn_egg",
            () -> new SpawnEggItem(new Item.Properties().setId(ITEMS.key("monster_spawn_egg")).spawnEgg(MONSTER.get())));

    public HollowMod(FMLJavaModLoadingContext context) {
        SOUNDS.register(context.getModBusGroup());
        ENTITIES.register(context.getModBusGroup());
        ITEMS.register(context.getModBusGroup());
        EntityAttributeCreationEvent.BUS.addListener(HollowMod::attributes);
        BuildCreativeModeTabContentsEvent.BUS.addListener(HollowMod::creativeTab);
        Events.init();
        if (FMLEnvironment.dist == Dist.CLIENT) {
            HollowClient.init();
        }
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(GIRL.get(), Girl.createAttributes().build());
        event.put(MONSTER.get(), Monstrum.createAttributes().build());
    }

    private static void creativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(GIRL_EGG.get());
            event.accept(MONSTER_EGG.get());
        }
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(BLADE.get());
        }
    }
}
