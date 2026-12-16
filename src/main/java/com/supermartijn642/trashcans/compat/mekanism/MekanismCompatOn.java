package com.supermartijn642.trashcans.compat.mekanism;

import com.supermartijn642.trashcans.TrashCanBlockEntity;
import com.supermartijn642.trashcans.TrashCans;
import com.supermartijn642.trashcans.TrashCansConfig;
import com.supermartijn642.trashcans.filter.ItemFilter;
import com.supermartijn642.trashcans.filter.LiquidTrashCanFilters;
import mekanism.api.Action;
import mekanism.api.MekanismAPI;
import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalHandler;
import mekanism.api.chemical.attribute.ChemicalAttributes;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.registries.MekanismBlocks;
import net.minecraft.core.Direction;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.BlockCapability;

/**
 * Created 12/19/2020 by SuperMartijn642
 */
public class MekanismCompatOn extends MekanismCompatOff {

    private static final TagKey<Chemical> GAS_BLACKLIST = TagKey.create(MekanismAPI.CHEMICAL_REGISTRY_NAME, TrashCans.identifier("blacklist"));

    public MekanismCompatOn(){
        LiquidTrashCanFilters.register(new GasFilterManager(), "gas");
    }

    @Override
    public boolean isInstalled(){
        return true;
    }

    @Override
    public BlockCapability<Object,Direction> getGasHandlerCapability(){
        //noinspection unchecked,rawtypes
        return (BlockCapability)Capabilities.CHEMICAL.block();
    }

    @Override
    public boolean doesItemHaveGasStored(ItemStack stack){
        IChemicalHandler handler = stack.getCapability(Capabilities.CHEMICAL.item());
        if(handler == null)
            return false;
        for(int i = 0; i < handler.getChemicalTanks(); i++){
            ChemicalStack chemical = handler.getChemicalInTank(i);
            if(!chemical.isEmpty() && canVoid(chemical))
                return true;
        }
        return false;
    }

    @Override
    public boolean doesItemHaveBlacklistedGasStored(ItemStack stack){
        IChemicalHandler handler = stack.getCapability(Capabilities.CHEMICAL.item());
        if(handler == null)
            return false;
        for(int i = 0; i < handler.getChemicalTanks(); i++){
            ChemicalStack gas = handler.getChemicalInTank(i);
            if(!gas.isEmpty() && gas.is(GAS_BLACKLIST))
                return true;
        }
        return false;
    }

    @Override
    public boolean doesItemHaveGasHandler(ItemStack stack){
        return stack.getCapability(Capabilities.CHEMICAL.item()) != null;
    }

    @Override
    public boolean drainGasFromItem(ItemStack stack){
        IChemicalHandler handler = stack.getCapability(Capabilities.CHEMICAL.item());
        if(handler == null)
            return false;
        boolean changed = false;
        for(int tank = 0; tank < handler.getChemicalTanks(); tank++){
            ChemicalStack chemical = handler.getChemicalInTank(tank);
            if(chemical.isEmpty() || !canVoid(chemical) || chemical.is(GAS_BLACKLIST))
                continue;
            if(!handler.extractChemical(chemical, Action.EXECUTE).isEmpty())
                changed = true;
        }
        return changed;
    }

    private static boolean canVoid(ChemicalStack chemical){
        return !chemical.has(ChemicalAttributes.Radiation.class) || TrashCansConfig.allowVoidingNuclearWaste.get();
    }

    @Override
    public Object createGasHandler(TrashCanBlockEntity entity){
        return new IChemicalHandler() {
            @Override
            public int getChemicalTanks(){
                return 1;
            }

            @Override
            public ChemicalStack getChemicalInTank(int index){
                return ChemicalStack.EMPTY;
            }

            @Override
            public void setChemicalInTank(int index, ChemicalStack gas){
            }

            @Override
            public long getChemicalTankCapacity(int index){
                return Integer.MAX_VALUE;
            }

            @Override
            public boolean isValid(int index, ChemicalStack gas){
                if(!canVoid(gas))
                    return false;
                if(gas.is(GAS_BLACKLIST))
                    return false;

                for(int i = 0; i < 9; i++){
                    ItemFilter filter = entity.getFluidFilter(i);
                    if(filter != null && filter.matches(gas))
                        return entity.isFluidFilterWhitelist();
                }
                return !entity.isFluidFilterWhitelist();
            }

            @Override
            public ChemicalStack insertChemical(int index, ChemicalStack gasStack, Action action){
                if(this.isValid(index, gasStack))
                    return ChemicalStack.EMPTY;
                return gasStack;
            }

            @Override
            public ChemicalStack extractChemical(int index, long amount, Action action){
                return ChemicalStack.EMPTY;
            }
        };
    }

    @Override
    public boolean isGasStack(Object obj){
        return obj instanceof ChemicalStack;
    }

    @Override
    public ItemStack getChemicalTankForGasStack(Object gasStack){
        ItemStack stack = new ItemStack(MekanismBlocks.CREATIVE_CHEMICAL_TANK);
        IChemicalHandler handler = stack.getCapability(Capabilities.CHEMICAL.item());
        ChemicalStack gas = ((ChemicalStack)gasStack).copy();
        gas.setAmount(handler.getChemicalTankCapacity(0));
        handler.setChemicalInTank(0, gas);
        return stack;
    }
}
