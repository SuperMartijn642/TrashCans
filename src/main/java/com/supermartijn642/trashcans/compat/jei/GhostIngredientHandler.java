package com.supermartijn642.trashcans.compat.jei;

import com.supermartijn642.trashcans.TrashCanBlockEntity;
import com.supermartijn642.trashcans.TrashCans;
import com.supermartijn642.trashcans.compat.Compatibility;
import com.supermartijn642.trashcans.filter.FluidFilterManager;
import com.supermartijn642.trashcans.filter.ItemFilter;
import com.supermartijn642.trashcans.filter.LiquidTrashCanFilters;
import com.supermartijn642.trashcans.packet.PacketChangeItemFilter;
import com.supermartijn642.trashcans.packet.PacketChangeLiquidFilter;
import com.supermartijn642.trashcans.screen.*;
import mezz.jei.api.gui.handlers.IGhostIngredientHandler;
import net.minecraft.client.renderer.Rectangle2d;
import net.minecraft.inventory.container.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class GhostIngredientHandler implements IGhostIngredientHandler<TrashCanWidgetContainerScreen> {

    @Override
    public <I> List<Target<I>> getTargets(TrashCanWidgetContainerScreen screen, I ingredient, boolean doStart){
        // Get the widget and container from the screen
        TrashCanScreen<?> widget = screen.getWidget();
        TrashCanContainer container = screen.getContainer();

        // Get the slots for the item and fluid filters
        List<Slot> itemFilterSlots = new ArrayList<>(), fluidFilterSlots = new ArrayList<>();
        if(widget instanceof ItemTrashCanScreen){
            for(int slot = 1; slot <= 9; slot++)
                itemFilterSlots.add(container.getSlot(slot));
        }else if(widget instanceof LiquidTrashCanScreen){
            for(int slot = 1; slot <= 9; slot++)
                fluidFilterSlots.add(container.getSlot(slot));
        }else if(widget instanceof UltimateTrashCanScreen){
            for(int slot = 3; slot <= 11; slot++)
                itemFilterSlots.add(container.getSlot(slot));
            for(int slot = 12; slot <= 20; slot++)
                fluidFilterSlots.add(container.getSlot(slot));
        }

        // Now create all the targets
        List<Target<I>> targets = new ArrayList<>();

        // Add a target for each item filter slot
        if(ingredient instanceof ItemStack){
            for(int i = 0; i < itemFilterSlots.size(); i++){
                int index = i;
                Slot slot = itemFilterSlots.get(i);
                Rectangle2d bounds = new Rectangle2d(screen.getGuiLeft() + slot.x, screen.getGuiTop() + slot.y, 17, 17);

                // Create the target
                Target<I> target = createTarget(bounds, input -> {
                    TrashCanBlockEntity entity = container.getBlockEntity();
                    if(entity != null){
                        TrashCans.CHANNEL.sendToServer(new PacketChangeItemFilter(container.getBlockEntityPos(), index, (ItemStack)input));
                        entity.setItemFilter(index, (ItemStack)input);
                    }
                });
                targets.add(target);
            }
        }

        // Check whether the ingredient is applicable to a fluid filter
        ItemFilter filter = createFluidFilter(ingredient);
        if(filter != null){
            // Add a target for each fluid filter slot
            for(int i = 0; i < fluidFilterSlots.size(); i++){
                int index = i;
                Slot slot = fluidFilterSlots.get(i);
                Rectangle2d bounds = new Rectangle2d(screen.getGuiLeft() + slot.x, screen.getGuiTop() + slot.y, 17, 17);

                // Create the target
                Target<I> target = createTarget(bounds, input -> {
                    TrashCanBlockEntity entity = container.getBlockEntity();
                    if(entity != null){
                        TrashCans.CHANNEL.sendToServer(new PacketChangeLiquidFilter(container.getBlockEntityPos(), index, filter));
                        entity.setFluidFilter(index, filter);
                    }
                });
                targets.add(target);
            }
        }

        // Finally, return all created targets
        return targets;
    }

    private static ItemFilter createFluidFilter(Object ingredient){
        if(ingredient instanceof ItemStack)
            return LiquidTrashCanFilters.createFilter((ItemStack)ingredient);
        if(ingredient instanceof FluidStack)
            return FluidFilterManager.createFilter((FluidStack)ingredient);
        if(Compatibility.MEKANISM.isGasStack(ingredient))
            return LiquidTrashCanFilters.createFilter(Compatibility.MEKANISM.getChemicalTankForGasStack(ingredient));
        return null;
    }

    private static <I> Target<I> createTarget(Rectangle2d bounds, Consumer<I> acceptor){
        return new Target<I>() {
            @Override
            public Rectangle2d getArea(){
                return bounds;
            }

            @Override
            public void accept(I ingredient){
                acceptor.accept(ingredient);
            }
        };
    }

    @Override
    public void onComplete(){
    }
}
