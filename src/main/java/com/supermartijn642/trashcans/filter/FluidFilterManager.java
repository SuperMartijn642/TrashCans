package com.supermartijn642.trashcans.filter;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * Created 12/19/2020 by SuperMartijn642
 */
public class FluidFilterManager implements IFilterManager {

    public static final String FILTER_ID = "fluid";

    public static ItemFilter createFilter(FluidStack fluid){
        if(fluid.isEmpty())
            return null;
        return new FluidFilter(fluid).setId(FILTER_ID);
    }

    @Override
    public ItemFilter createFilter(ItemStack stack){
        return new FluidFilter(stack);
    }

    @Override
    public ItemFilter readFilter(Tag tag, HolderLookup.Provider provider){
        return new FluidFilter(tag, provider);
    }

    private static class FluidFilter extends ItemFilter {

        FluidStack stack;
        private ItemStack representingItem;

        public FluidFilter(ItemStack stack){
            this.stack = getFluid(stack);
            if(this.stack != null)
                this.stack = this.stack.copy();
        }

        public FluidFilter(FluidStack stack){
            this.stack = stack.copy();
        }

        public FluidFilter(Tag tag, HolderLookup.Provider provider){
            this.stack = FluidStack.CODEC.decode(provider.createSerializationContext(NbtOps.INSTANCE), tag).getOrThrow().getFirst();
        }

        @Override
        public boolean matches(Object stack){
            FluidStack fluid = stack instanceof FluidStack ? (FluidStack)stack :
                stack instanceof ItemStack ? getFluid((ItemStack)stack) : null;
            return fluid != null && FluidStack.isSameFluidSameComponents(fluid, this.stack);
        }

        @Override
        public ItemStack getRepresentingItem(){
            if(this.representingItem == null){
                this.representingItem = new ItemStack(this.stack.getFluid().getBucket());
                // Use a named bucket for fluids without a bucket
                if(this.representingItem.isEmpty()){
                    this.representingItem = new ItemStack(Items.BUCKET);
                    this.representingItem.set(DataComponents.ITEM_NAME, this.stack.getHoverName());
                }
            }
            return this.representingItem;
        }

        @Override
        public Tag write(HolderLookup.Provider provider){
            return FluidStack.CODEC.encodeStart(provider.createSerializationContext(NbtOps.INSTANCE), this.stack).getOrThrow();
        }

        @Override
        public boolean isValid(){
            return this.stack != null && !this.stack.isEmpty();
        }

        private static FluidStack getFluid(ItemStack stack){
            IFluidHandler fluidHandler = stack.getCapability(Capabilities.FluidHandler.ITEM);
            if(fluidHandler == null)
                return null;
            for(int i = 0; i < fluidHandler.getTanks(); i++){
                if(!fluidHandler.getFluidInTank(i).isEmpty())
                    return fluidHandler.getFluidInTank(i);
            }
            return null;
        }
    }
}
