package com.supermartijn642.trashcans.filter;

import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Created 12/19/2020 by SuperMartijn642
 */
public class FluidFilterManager implements IFilterManager {

    public static final String FILTER_ID = "fluid";

    public static ItemFilter createFilter(FluidVariant fluid){
        if(fluid.isBlank())
            return null;
        return new FluidFilter(fluid).setId(FILTER_ID);
    }

    @Override
    public ItemFilter createFilter(ItemStack stack){
        return new FluidFilter(stack);
    }

    @Override
    public ItemFilter readFilter(ValueInput input){
        return new FluidFilter(input);
    }

    private static class FluidFilter extends ItemFilter {

        FluidVariant stack;
        private ItemStack representingItem;

        public FluidFilter(ItemStack stack){
            this.stack = getFluid(stack);
        }

        public FluidFilter(FluidVariant fluid){
            this.stack = fluid;
        }

        public FluidFilter(ValueInput input){
            this.stack = input.read("stack", FluidVariant.CODEC).orElse(FluidVariant.blank());
        }

        @Override
        public boolean matches(Object stack){
            FluidVariant fluid = stack instanceof FluidVariant ? (FluidVariant)stack :
                stack instanceof ItemStack ? getFluid((ItemStack)stack) : null;
            return fluid != null && fluid.equals(this.stack);
        }

        @Override
        public ItemStack getRepresentingItem(){
            if(this.representingItem == null){
                this.representingItem = new ItemStack(BuiltInRegistries.ITEM.getOrThrow(this.stack.getFluid().getBucket()));
                // Use a named bucket for fluids without a bucket
                if(this.representingItem.isEmpty()){
                    this.representingItem = new ItemStack(Items.BUCKET);
                    this.representingItem.set(DataComponents.ITEM_NAME, FluidVariantAttributes.getName(this.stack));
                }
            }
            return this.representingItem;
        }

        @Override
        public void write(ValueOutput output){
            output.store("stack", FluidVariant.CODEC, this.stack);
        }

        @Override
        public boolean isValid(){
            return this.stack != null && !this.stack.isBlank();
        }

        private static FluidVariant getFluid(ItemStack stack){
            Storage<FluidVariant> fluidHandler = FluidStorage.ITEM.find(stack, ContainerItemContext.withConstant(stack));
            if(fluidHandler != null){
                for(StorageView<FluidVariant> slot : fluidHandler){
                    if(!slot.isResourceBlank())
                        return slot.getResource();
                }
            }
            return FluidVariant.blank();
        }
    }
}
