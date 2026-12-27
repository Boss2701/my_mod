package ru.boss2701.synth;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.SwingAnimationType;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import java.lang.invoke.MethodHandles;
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

    public static final RegistryObject<FlashlightLightBlock> FLASHLIGHT_LIGHT = BLOCKS.register("flashlight_light",
            () -> new FlashlightLightBlock(BlockBehaviour.Properties.of()
                    .setId(BLOCKS.key("flashlight_light"))
                    .replaceable().noCollision().noLootTable().air().noOcclusion()
                    .lightLevel(state -> state.getValue(BlockStateProperties.POWER))));

    public static final RegistryObject<PanelBlock> PANEL = BLOCKS.register("panel",
            () -> new PanelBlock(props("panel")));
    public static final RegistryObject<FieldBlock> FIELD = BLOCKS.register("power_field",
            () -> new FieldBlock(BlockBehaviour.Properties.of()
                    .setId(BLOCKS.key("power_field"))
                    .noCollision().noLootTable().replaceable().instabreak().noOcclusion()
                    .pushReaction(PushReaction.DESTROY)));
    public static final RegistryObject<Item> PANEL_ITEM = ITEMS.register("panel",
            () -> new BlockItem(PANEL.get(), new Item.Properties().setId(ITEMS.key("panel")).useBlockDescriptionPrefix()));

    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);
    public static final RegistryObject<EntityType<Glider>> GLIDER = ENTITIES.register("glider",
            () -> EntityType.Builder.of(Glider::new, MobCategory.MISC)
                    .sized(1.5F, 0.45F).passengerAttachments(1.04F).clientTrackingRange(10).updateInterval(1)
                    .build(ENTITIES.key("glider")));
    public static final RegistryObject<Item> GLIDER_ITEM = ITEMS.register("glider",
            () -> new GliderItem(new Item.Properties().setId(ITEMS.key("glider")).stacksTo(1)));

    public static final RegistryObject<Item> HAMMER = ITEMS.register("hammer",
            () -> new HammerItem(new Item.Properties().setId(ITEMS.key("hammer")).durability(300)
                    .component(DataComponents.SWING_ANIMATION, new SwingAnimation(SwingAnimationType.WHACK, 10))));

    public static final RegistryObject<Item> SYNTH_ITEM = ITEMS.register("synth",
            () -> new BlockItem(BASE.get(), new Item.Properties().setId(ITEMS.key("synth")).useBlockDescriptionPrefix()));
    public static final RegistryObject<Item> BATTERY = ITEMS.register("battery",
            () -> new BatteryItem(new Item.Properties().setId(ITEMS.key("battery")).durability(100)
                    .component(DataComponents.SWING_ANIMATION, new SwingAnimation(SwingAnimationType.STAB, 8))));
    public static final RegistryObject<Item> FLASHLIGHT = ITEMS.register("flashlight",
            () -> new FlashlightItem(new Item.Properties().setId(ITEMS.key("flashlight"))));

    private static BlockBehaviour.Properties props(String name) {
        return BlockBehaviour.Properties.of()
                .setId(BLOCKS.key(name))
                .strength(3.0F)
                .noOcclusion()
                .pushReaction(PushReaction.BLOCK);
    }

    public SynthMod(FMLJavaModLoadingContext context) {
        BLOCKS.register(context.getModBusGroup());
        ENTITIES.register(context.getModBusGroup());
        ITEMS.register(context.getModBusGroup());
        EntityAttributeCreationEvent.BUS.addListener(
                (EntityAttributeCreationEvent event) -> event.put(GLIDER.get(), Glider.createAttributes().build()));
        Glider.initEvents();
        FlashlightLightManager.initEvents();
        if (FMLEnvironment.dist == Dist.CLIENT) {
            TechClient.init();
        }
        BuildCreativeModeTabContentsEvent.BUS.addListener(SynthMod::addToCreativeTab);
    }

    private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(SYNTH_ITEM.get());
            event.accept(BATTERY.get());
            event.accept(FLASHLIGHT.get());
            event.accept(PANEL_ITEM.get());
            event.accept(GLIDER_ITEM.get());
            event.accept(HAMMER.get());
        }
    }
}
