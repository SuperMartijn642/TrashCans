package com.supermartijn642.trashcans.compat.mekanism;

import com.supermartijn642.trashcans.TrashCanBlockEntity;
import com.supermartijn642.trashcans.TrashCans;
import com.supermartijn642.trashcans.filter.ItemFilter;
import com.supermartijn642.trashcans.filter.LiquidTrashCanFilters;
import mekanism.api.Action;
import mekanism.api.chemical.gas.Gas;
import mekanism.api.chemical.gas.GasStack;
import mekanism.api.chemical.gas.GasTags;
import mekanism.api.chemical.gas.IGasHandler;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.registries.MekanismBlocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tags.Tag;
import net.minecraftforge.common.capabilities.Capability;

/**
 * Created 12/19/2020 by SuperMartijn642
 */
public class MekanismCompatOn extends MekanismCompatOff {

    private static final Tag<Gas> GAS_BLACKLIST = new GasTags.Wrapper(TrashCans.identifier("blacklist"));

    public MekanismCompatOn(){
        LiquidTrashCanFilters.register(new GasFilterManager(), "gas");
    }

    @Override
    public boolean isInstalled(){
        return true;
    }

    @Override
    public Capability<?> getGasHandlerCapability(){
        return Capabilities.GAS_HANDLER_CAPABILITY;
    }

    @Override
    public boolean doesItemHaveGasStored(ItemStack stack){
        return stack.getCapability(Capabilities.GAS_HANDLER_CAPABILITY).filter(handler -> {
            for(int i = 0; i < handler.getGasTankCount(); i++)
                if(!handler.getGasInTank(i).isEmpty())
                    return true;
            return false;
        }).isPresent();
    }

    @Override
    public boolean doesItemHaveBlacklistedGasStored(ItemStack stack){
        return stack.getCapability(Capabilities.GAS_HANDLER_CAPABILITY).filter(handler -> {
            for(int i = 0; i < handler.getGasTankCount(); i++){
                GasStack gas = handler.getGasInTank(i);
                if(!gas.isEmpty() && GAS_BLACKLIST.contains(gas.getType()))
                    return true;
            }
            return false;
        }).isPresent();
    }

    @Override
    public boolean doesItemHaveGasHandler(ItemStack stack){
        return stack.getCapability(Capabilities.GAS_HANDLER_CAPABILITY).isPresent();
    }

    @Override
    public boolean drainGasFromItem(ItemStack stack){
        return stack.getCapability(Capabilities.GAS_HANDLER_CAPABILITY).map(handler -> {
            boolean changed = false;
            for(int tank = 0; tank < handler.getGasTankCount(); tank++){
                GasStack gas = handler.getGasInTank(tank);
                if(!gas.isEmpty() && !GAS_BLACKLIST.contains(gas.getType())){
                    if(!handler.extractGas(gas, Action.EXECUTE).isEmpty())
                        changed = true;
                }
            }
            return changed;
        }).orElse(false);
    }

    @Override
    public Object createGasHandler(TrashCanBlockEntity entity){
        return new IGasHandler() {
            @Override
            public int getGasTankCount(){
                return 1;
            }

            @Override
            public GasStack getGasInTank(int index){
                return GasStack.EMPTY;
            }

            @Override
            public void setGasInTank(int index, GasStack gas){
            }

            @Override
            public long getGasTankCapacity(int index){
                return Integer.MAX_VALUE;
            }

            @Override
            public boolean isGasValid(int index, GasStack gas){
                if(GAS_BLACKLIST.contains(gas.getType()))
                    return false;

                for(int i = 0; i < 9; i++){
                    ItemFilter filter = entity.getFluidFilter(i);
                    if(filter != null && filter.matches(gas))
                        return entity.isFluidFilterWhitelist();
                }
                return !entity.isFluidFilterWhitelist();
            }

            @Override
            public GasStack insertGas(int index, GasStack gas, Action action){
                if(this.isGasValid(index, gas))
                    return GasStack.EMPTY;
                return gas;
            }

            @Override
            public GasStack extractGas(int index, long amount, Action action){
                return GasStack.EMPTY;
            }
        };
    }

    @Override
    public boolean isGasStack(Object obj){
        return obj instanceof GasStack;
    }

    @Override
    public ItemStack getChemicalTankForGasStack(Object gasStack){
        ItemStack stack = new ItemStack(MekanismBlocks.CREATIVE_GAS_TANK);
        stack.getCapability(Capabilities.GAS_HANDLER_CAPABILITY).ifPresent(handler -> {
            GasStack gas = ((GasStack)gasStack).copy();
            gas.setAmount(handler.getGasTankCapacity(0));
            handler.setGasInTank(0, gas);
        });
        return stack;
    }
}
