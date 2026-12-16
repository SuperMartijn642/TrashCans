package com.supermartijn642.trashcans;

import com.supermartijn642.core.CommonUtils;
import com.supermartijn642.core.block.BaseBlock;
import com.supermartijn642.core.block.BaseBlockEntityType;
import com.supermartijn642.core.gui.BaseContainerType;
import com.supermartijn642.core.item.BaseBlockItem;
import com.supermartijn642.core.item.CreativeItemGroup;
import com.supermartijn642.core.item.ItemProperties;
import com.supermartijn642.core.network.PacketChannel;
import com.supermartijn642.core.network.PacketDirection;
import com.supermartijn642.core.registry.GeneratorRegistrationHandler;
import com.supermartijn642.core.registry.RegistrationHandler;
import com.supermartijn642.core.registry.RegistryEntryAcceptor;
import com.supermartijn642.trashcans.compat.Compatibility;
import com.supermartijn642.trashcans.filter.FluidFilterManager;
import com.supermartijn642.trashcans.filter.LiquidTrashCanFilters;
import com.supermartijn642.trashcans.generators.*;
import com.supermartijn642.trashcans.packet.*;
import com.supermartijn642.trashcans.screen.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;

/**
 * Created 7/7/2020 by SuperMartijn642
 */
@Mod(TrashCans.MODID)
public class TrashCans {

    public static final String MODID = "trashcans";

    public static ResourceLocation identifier(String path){
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }

    public static final Logger LOGGER = CommonUtils.getLogger(MODID);
    public static final PacketChannel CHANNEL = PacketChannel.create(MODID);
    public static final TagKey<Item> ITEM_BLACKLIST = TagKey.create(Registries.ITEM, identifier("blacklist"));
    public static final TagKey<Fluid> FLUID_BLACKLIST = TagKey.create(Registries.FLUID, identifier("blacklist"));

    @RegistryEntryAcceptor(namespace = MODID, identifier = "item_trash_can", registry = RegistryEntryAcceptor.Registry.BLOCKS)
    public static BaseBlock item_trash_can;
    @RegistryEntryAcceptor(namespace = MODID, identifier = "liquid_trash_can", registry = RegistryEntryAcceptor.Registry.BLOCKS)
    public static BaseBlock liquid_trash_can;
    @RegistryEntryAcceptor(namespace = MODID, identifier = "energy_trash_can", registry = RegistryEntryAcceptor.Registry.BLOCKS)
    public static BaseBlock energy_trash_can;
    @RegistryEntryAcceptor(namespace = MODID, identifier = "ultimate_trash_can", registry = RegistryEntryAcceptor.Registry.BLOCKS)
    public static BaseBlock ultimate_trash_can;

    @RegistryEntryAcceptor(namespace = MODID, identifier = "item_trash_can_tile", registry = RegistryEntryAcceptor.Registry.BLOCK_ENTITY_TYPES)
    public static BaseBlockEntityType<TrashCanBlockEntity> item_trash_can_tile;
    @RegistryEntryAcceptor(namespace = MODID, identifier = "liquid_trash_can_tile", registry = RegistryEntryAcceptor.Registry.BLOCK_ENTITY_TYPES)
    public static BaseBlockEntityType<TrashCanBlockEntity> liquid_trash_can_tile;
    @RegistryEntryAcceptor(namespace = MODID, identifier = "energy_trash_can_tile", registry = RegistryEntryAcceptor.Registry.BLOCK_ENTITY_TYPES)
    public static BaseBlockEntityType<TrashCanBlockEntity> energy_trash_can_tile;
    @RegistryEntryAcceptor(namespace = MODID, identifier = "ultimate_trash_can_tile", registry = RegistryEntryAcceptor.Registry.BLOCK_ENTITY_TYPES)
    public static BaseBlockEntityType<TrashCanBlockEntity> ultimate_trash_can_tile;

    @RegistryEntryAcceptor(namespace = MODID, identifier = "item_trash_can_container", registry = RegistryEntryAcceptor.Registry.MENU_TYPES)
    public static BaseContainerType<TrashCanContainer> item_trash_can_container;
    @RegistryEntryAcceptor(namespace = MODID, identifier = "liquid_trash_can_container", registry = RegistryEntryAcceptor.Registry.MENU_TYPES)
    public static BaseContainerType<TrashCanContainer> liquid_trash_can_container;
    @RegistryEntryAcceptor(namespace = MODID, identifier = "energy_trash_can_container", registry = RegistryEntryAcceptor.Registry.MENU_TYPES)
    public static BaseContainerType<TrashCanContainer> energy_trash_can_container;
    @RegistryEntryAcceptor(namespace = MODID, identifier = "ultimate_trash_can_container", registry = RegistryEntryAcceptor.Registry.MENU_TYPES)
    public static BaseContainerType<TrashCanContainer> ultimate_trash_can_container;

    public TrashCans(IEventBus eventBus){
        eventBus.addListener(this::init);

        CHANNEL.registerMessage(PacketToggleItemWhitelist.class, PacketToggleItemWhitelist::new, PacketDirection.CLIENT_TO_SERVER, true);
        CHANNEL.registerMessage(PacketToggleLiquidWhitelist.class, PacketToggleLiquidWhitelist::new, PacketDirection.CLIENT_TO_SERVER, true);
        CHANNEL.registerMessage(PacketToggleEnergyLimit.class, PacketToggleEnergyLimit::new, PacketDirection.CLIENT_TO_SERVER, true);
        CHANNEL.registerMessage(PacketChangeEnergyLimit.class, PacketChangeEnergyLimit::new, PacketDirection.CLIENT_TO_SERVER, true);
        CHANNEL.registerMessage(PacketChangeItemFilter.class, PacketChangeItemFilter::new, PacketDirection.CLIENT_TO_SERVER, true);
        CHANNEL.registerMessage(PacketChangeLiquidFilter.class, PacketChangeLiquidFilter::new, PacketDirection.CLIENT_TO_SERVER, true);

        TrashCansConfig.init();

        register();
        if(CommonUtils.getEnvironmentSide().isClient())
            TrashCansClient.registerScreens();
        registerGenerators();
    }

    public void init(FMLCommonSetupEvent e){
        LiquidTrashCanFilters.register(new FluidFilterManager(), FluidFilterManager.FILTER_ID);
        Compatibility.init();
    }

    private static void register(){
        RegistrationHandler handler = RegistrationHandler.get(MODID);

        // Blocks
        handler.registerBlock("item_trash_can", () -> new TrashCanBlock(() -> item_trash_can_tile, ItemTrashCanContainer::new));
        handler.registerBlock("liquid_trash_can", () -> new TrashCanBlock(() -> liquid_trash_can_tile, LiquidTrashCanContainer::new));
        handler.registerBlock("energy_trash_can", () -> new TrashCanBlock(() -> energy_trash_can_tile, EnergyTrashCanContainer::new));
        handler.registerBlock("ultimate_trash_can", () -> new TrashCanBlock(() -> ultimate_trash_can_tile, UltimateTrashCanContainer::new));

        // Block entities
        handler.registerBlockEntityType("item_trash_can_tile", () -> BaseBlockEntityType.create((pos, state) -> new TrashCanBlockEntity(item_trash_can_tile, pos, state, true, false, false), item_trash_can));
        handler.registerBlockEntityType("liquid_trash_can_tile", () -> BaseBlockEntityType.create((pos, state) -> new TrashCanBlockEntity(liquid_trash_can_tile, pos, state, false, true, false), liquid_trash_can));
        handler.registerBlockEntityType("energy_trash_can_tile", () -> BaseBlockEntityType.create((pos, state) -> new TrashCanBlockEntity(energy_trash_can_tile, pos, state, false, false, true), energy_trash_can));
        handler.registerBlockEntityType("ultimate_trash_can_tile", () -> BaseBlockEntityType.create((pos, state) -> new TrashCanBlockEntity(ultimate_trash_can_tile, pos, state, true, true, true), ultimate_trash_can));

        // Items
        handler.registerItem("item_trash_can", () -> new BaseBlockItem(item_trash_can, ItemProperties.create().group(CreativeItemGroup.getFunctionalBlocks())));
        handler.registerItem("liquid_trash_can", () -> new BaseBlockItem(liquid_trash_can, ItemProperties.create().group(CreativeItemGroup.getFunctionalBlocks())));
        handler.registerItem("energy_trash_can", () -> new BaseBlockItem(energy_trash_can, ItemProperties.create().group(CreativeItemGroup.getFunctionalBlocks())));
        handler.registerItem("ultimate_trash_can", () -> new BaseBlockItem(ultimate_trash_can, ItemProperties.create().group(CreativeItemGroup.getFunctionalBlocks())));

        // Container types
        handler.registerMenuType("item_trash_can_container", BaseContainerType.create((container, buffer) -> buffer.writeBlockPos(container.getBlockEntityPos()), (player, buffer) -> new ItemTrashCanContainer(player, buffer.readBlockPos())));
        handler.registerMenuType("liquid_trash_can_container", BaseContainerType.create((container, buffer) -> buffer.writeBlockPos(container.getBlockEntityPos()), (player, buffer) -> new LiquidTrashCanContainer(player, buffer.readBlockPos())));
        handler.registerMenuType("energy_trash_can_container", BaseContainerType.create((container, buffer) -> buffer.writeBlockPos(container.getBlockEntityPos()), (player, buffer) -> new EnergyTrashCanContainer(player, buffer.readBlockPos())));
        handler.registerMenuType("ultimate_trash_can_container", BaseContainerType.create((container, buffer) -> buffer.writeBlockPos(container.getBlockEntityPos()), (player, buffer) -> new UltimateTrashCanContainer(player, buffer.readBlockPos())));

        // Api providers
        handler.registerBlockEntityTypeCallback(helper -> TrashCanBlockApiProviders.register());
    }

    private static void registerGenerators(){
        GeneratorRegistrationHandler handler = GeneratorRegistrationHandler.get(MODID);
        handler.addGenerator(TrashCansAdvancementGenerator::new);
        handler.addGenerator(TrashCansModelGenerator::new);
        handler.addGenerator(TrashCansBlockStateGenerator::new);
        handler.addGenerator(TrashCansItemInfoGenerator::new);
        handler.addGenerator(TrashCansLanguageGenerator::new);
        handler.addGenerator(TrashCansLootTableGenerator::new);
        handler.addGenerator(TrashCansRecipeGenerator::new);
        handler.addGenerator(TrashCansTagGenerator::new);
    }
}
