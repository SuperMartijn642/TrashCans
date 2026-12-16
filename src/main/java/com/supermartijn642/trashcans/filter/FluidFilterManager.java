package com.supermartijn642.trashcans.filter;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidTankProperties;

/**
 * Created 12/19/2020 by SuperMartijn642
 */
public class FluidFilterManager implements IFilterManager {

    public static final String FILTER_ID = "fluid";

    public static ItemFilter createFilter(FluidStack fluid){
        if(fluid == null || fluid.amount <= 0)
            return null;
        return new FluidFilter(fluid).setId(FILTER_ID);
    }

    @Override
    public ItemFilter createFilter(ItemStack stack){
        return new FluidFilter(stack);
    }

    @Override
    public ItemFilter readFilter(NBTTagCompound compound){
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

        public FluidFilter(NBTTagCompound compound){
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
                this.representingItem = FluidUtil.getFilledBucket(this.stack);
                // Use a named bucket for fluids without a bucket
                if(this.representingItem.isEmpty()){
                    this.representingItem = new ItemStack(Items.BUCKET);
                    this.representingItem.setStackDisplayName(this.stack.getLocalizedName());
                }
            }
            return this.representingItem;
        }

        @Override
        public NBTTagCompound write(){
            return this.stack.writeToNBT(new NBTTagCompound());
        }

        @Override
        public boolean isValid(){
            return this.stack != null && this.stack.amount > 0;
        }

        public static FluidStack getFluid(ItemStack stack){
            if(!stack.hasCapability(CapabilityFluidHandler.FLUID_HANDLER_ITEM_CAPABILITY, null))
                return null;
            IFluidHandler fluidHandler = stack.getCapability(CapabilityFluidHandler.FLUID_HANDLER_ITEM_CAPABILITY, null);
            if(fluidHandler == null || fluidHandler.getTankProperties() == null)
                return null;
            for(IFluidTankProperties tank : fluidHandler.getTankProperties()){
                FluidStack fluid = tank.getContents();
                if(fluid != null && fluid.amount > 0)
                    return fluid;
            }
            return null;
        }
    }
}
