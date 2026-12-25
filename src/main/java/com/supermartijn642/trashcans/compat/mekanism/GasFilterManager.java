package com.supermartijn642.trashcans.compat.mekanism;

import com.supermartijn642.trashcans.compat.Compatibility;
import com.supermartijn642.trashcans.filter.IFilterManager;
import com.supermartijn642.trashcans.filter.ItemFilter;
import mekanism.api.chemical.ChemicalResource;
import mekanism.api.chemical.ChemicalStack;
import mekanism.common.capabilities.Capabilities;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;

/**
 * Created 12/19/2020 by SuperMartijn642
 */
public class GasFilterManager implements IFilterManager {

    @Override
    public ItemFilter createFilter(ItemStack stack){
        return new GasFilter(stack);
    }

    @Override
    public ItemFilter readFilter(ValueInput input){
        return new GasFilter(input);
    }

    private static class GasFilter extends ItemFilter {

        ChemicalResource chemical;
        private ItemStack representingItem;

        public GasFilter(ItemStack stack){
            this.chemical = getGas(stack);
        }

        public GasFilter(ValueInput input){
            ChemicalStack stack = input.read("stack", ChemicalStack.CODEC).orElse(ChemicalStack.EMPTY);
            this.chemical = stack.isEmpty() ? ChemicalResource.EMPTY : ChemicalResource.of(stack);
        }

        @Override
        public boolean matches(Object stack){
            if(this.chemical.isEmpty())
                return false;
            if(stack instanceof ChemicalStack)
                return this.chemical.matches((ChemicalStack)stack);
            ChemicalResource chemical = stack instanceof ChemicalResource ? (ChemicalResource)stack :
                stack instanceof ItemStack ? getGas((ItemStack)stack) : ChemicalResource.EMPTY;
            return this.chemical.equals(chemical);
        }

        @Override
        public ItemStack getRepresentingItem(){
            if(this.representingItem == null)
                this.representingItem = Compatibility.MEKANISM.getChemicalTankForGasStack(this.chemical.toStack(1));
            return this.representingItem;
        }

        @Override
        public void write(ValueOutput output){
            output.store("stack", ChemicalStack.CODEC, this.chemical.toStack(1));
        }

        @Override
        public boolean isValid(){
            return !this.chemical.isEmpty();
        }

        private static ChemicalResource getGas(ItemStack stack){
            ResourceHandler<ChemicalResource> handler = stack.getCapability(Capabilities.CHEMICAL.item(), ItemAccess.forStack(stack));
            return handler == null || handler.size() != 1 ? ChemicalResource.EMPTY : handler.getResource(0);
        }
    }
}
