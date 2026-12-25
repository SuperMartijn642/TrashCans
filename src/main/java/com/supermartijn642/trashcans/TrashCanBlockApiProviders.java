package com.supermartijn642.trashcans;

import net.neoforged.fml.ModLoadingContext;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

import java.util.function.Consumer;

/**
 * Created 27/01/2023 by SuperMartijn642
 */
public class TrashCanBlockApiProviders {

    public static void register(){
        ModLoadingContext.get().getActiveContainer().getEventBus().addListener((Consumer<RegisterCapabilitiesEvent>)event -> {
            event.registerBlockEntity(Capabilities.Item.BLOCK, TrashCans.item_trash_can_tile, (entity, side) -> entity.itemHandler);
            event.registerBlockEntity(Capabilities.Item.BLOCK, TrashCans.ultimate_trash_can_tile, (entity, side) -> entity.itemHandler);
            event.registerBlockEntity(Capabilities.Fluid.BLOCK, TrashCans.liquid_trash_can_tile, (entity, side) -> entity.fluidHandler);
            event.registerBlockEntity(Capabilities.Fluid.BLOCK, TrashCans.ultimate_trash_can_tile, (entity, side) -> entity.fluidHandler);
            event.registerBlockEntity(Capabilities.Energy.BLOCK, TrashCans.energy_trash_can_tile, (entity, side) -> entity.energyHandler);
            event.registerBlockEntity(Capabilities.Energy.BLOCK, TrashCans.ultimate_trash_can_tile, (entity, side) -> entity.energyHandler);
        });
    }
}
