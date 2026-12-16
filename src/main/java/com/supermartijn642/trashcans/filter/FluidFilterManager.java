package com.supermartijn642.trashcans.filter;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;

/**
 * Created 12/19/2020 by SuperMartijn642
 */
public class FluidFilterManager implements IFilterManager {

    @Override
    public ItemFilter createFilter(ItemStack stack){
        return new FluidFilter(stack);
    }

    @Override
    public ItemFilter readFilter(ValueInput input){
        return new FluidFilter(input);
    }

    private static class FluidFilter extends ItemFilter {

        FluidStack stack;
        private ItemStack representingItem;

        public FluidFilter(ItemStack stack){
            this.stack = getFluid(stack);
            if(this.stack != null)
                this.stack = this.stack.copy();
        }

        public FluidFilter(ValueInput input){
            this.stack = input.read("stack", FluidStack.CODEC).orElse(FluidStack.EMPTY);
        }

        @Override
        public boolean matches(Object stack){
            FluidStack fluid = stack instanceof FluidStack ? (FluidStack)stack :
                stack instanceof ItemStack ? getFluid((ItemStack)stack) : null;
            return fluid != null && fluid.isFluidEqual(this.stack);
        }

        @Override
        public ItemStack getRepresentingItem(){
            if(this.representingItem == null){
                this.representingItem = new ItemStack(BuiltInRegistries.ITEM.getOrThrow(this.stack.getFluid().getBucket()));
                // Use a named bucket for fluids without a bucket
                if(this.representingItem.isEmpty()){
                    this.representingItem = new ItemStack(Items.BUCKET);
                    this.representingItem.set(DataComponents.ITEM_NAME, this.stack.getDisplayName());
                }
            }
            return this.representingItem;
        }

        @Override
        public void write(ValueOutput output){
            output.store("stack", FluidStack.CODEC, this.stack);
        }

        @Override
        public boolean isValid(){
            return this.stack != null && !this.stack.isEmpty();
        }

        private static FluidStack getFluid(ItemStack stack){
            LazyOptional<IFluidHandlerItem> fluidHandler = stack.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM);
            IFluidHandlerItem handler = fluidHandler.orElse(null);
            if(handler == null)
                return null;
            for(int i = 0; i < handler.getTanks(); i++){
                FluidStack fluid = handler.getFluidInTank(i);
                if(!fluid.isEmpty())
                    return fluid;
            }
            return null;
        }
    }
}
