package com.supermartijn642.trashcans.filter;

import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;

/**
 * Created 12/19/2020 by SuperMartijn642
 */
public class FluidFilterManager implements IFilterManager {

    public static final String FILTER_ID = "fluid";

    public static ItemFilter createFilter(FluidStack fluid){
        if(fluid == null || fluid.isEmpty())
            return null;
        return new FluidFilter(fluid).setId(FILTER_ID);
    }

    @Override
    public ItemFilter createFilter(ItemStack stack){
        return new FluidFilter(stack);
    }

    @Override
    public ItemFilter readFilter(CompoundNBT compound){
        return new FluidFilter(compound);
    }

    private static class FluidFilter extends ItemFilter {
        FluidStack stack;
        private ItemStack representingItem;

        public FluidFilter(ItemStack stack){
            this.stack = getFluid(stack);
            if(this.stack != null)
                this.stack = this.stack.copy();
        }

        public FluidFilter(FluidStack fluid){
            this.stack = fluid.copy();
        }

        public FluidFilter(CompoundNBT compound){
            this.stack = FluidStack.loadFluidStackFromNBT(compound);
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
                this.representingItem = new ItemStack(this.stack.getFluid().getBucket());
                // Use a named bucket for fluids without a bucket
                if(this.representingItem.isEmpty()){
                    this.representingItem = new ItemStack(Items.BUCKET);
                    this.representingItem.setHoverName(this.stack.getDisplayName());
                }
            }
            return this.representingItem;
        }

        @Override
        public CompoundNBT write(){
            return this.stack.writeToNBT(new CompoundNBT());
        }

        @Override
        public boolean isValid(){
            return this.stack != null && !this.stack.isEmpty();
        }

        private static FluidStack getFluid(ItemStack stack){
            return stack.getCapability(CapabilityFluidHandler.FLUID_HANDLER_ITEM_CAPABILITY).map(fluidHandler -> {
                for(int i = 0; i < fluidHandler.getTanks(); i++){
                    FluidStack fluid = fluidHandler.getFluidInTank(i);
                    if(!fluid.isEmpty())
                        return fluid;
                }
                return (FluidStack)null;
            }).orElse(null);
        }
    }
}
