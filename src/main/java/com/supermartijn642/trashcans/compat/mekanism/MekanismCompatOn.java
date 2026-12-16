package com.supermartijn642.trashcans.compat.mekanism;

import com.supermartijn642.trashcans.TrashCanBlockEntity;
import com.supermartijn642.trashcans.TrashCans;
import com.supermartijn642.trashcans.TrashCansConfig;
import com.supermartijn642.trashcans.filter.ItemFilter;
import com.supermartijn642.trashcans.filter.LiquidTrashCanFilters;
import mekanism.api.Action;
import mekanism.api.chemical.gas.Gas;
import mekanism.api.chemical.gas.GasStack;
import mekanism.api.chemical.gas.IGasHandler;
import mekanism.api.chemical.gas.attribute.GasAttributes;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.registries.MekanismBlocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tags.ITag.INamedTag;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.ForgeTagHandler;
import net.minecraftforge.common.capabilities.Capability;

/**
 * Created 12/19/2020 by SuperMartijn642
 */
public class MekanismCompatOn extends MekanismCompatOff {

    private static final INamedTag<Gas> GAS_BLACKLIST = ForgeTagHandler.createOptionalTag(new ResourceLocation("mekanism", "gas"), TrashCans.identifier("blacklist"));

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
            for(int i = 0; i < handler.getTanks(); i++){
                GasStack chemical = handler.getChemicalInTank(i);
                if(!chemical.isEmpty() && canVoid(chemical))
                    return true;
            }
            return false;
        }).isPresent();
    }

    @Override
    public boolean doesItemHaveBlacklistedGasStored(ItemStack stack){
        return stack.getCapability(Capabilities.GAS_HANDLER_CAPABILITY).filter(handler -> {
            for(int i = 0; i < handler.getTanks(); i++){
                GasStack gas = handler.getChemicalInTank(i);
                if(!gas.isEmpty() && gas.getType().isIn(GAS_BLACKLIST))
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
            for(int tank = 0; tank < handler.getTanks(); tank++){
                GasStack chemical = handler.getChemicalInTank(tank);
                if(chemical.isEmpty() || !canVoid(chemical) || chemical.getType().isIn(GAS_BLACKLIST))
                    continue;
                if(!handler.extractChemical(chemical, Action.EXECUTE).isEmpty())
                    changed = true;
            }
            return changed;
        }).orElse(false);
    }

    private static boolean canVoid(GasStack chemical){
        return !chemical.has(GasAttributes.Radiation.class) || TrashCansConfig.allowVoidingNuclearWaste.get();
    }

    @Override
    public Object createGasHandler(TrashCanBlockEntity entity){
        return new IGasHandler() {
            @Override
            public int getTanks(){
                return 1;
            }

            @Override
            public GasStack getChemicalInTank(int index){
                return GasStack.EMPTY;
            }

            @Override
            public void setChemicalInTank(int index, GasStack gas){
            }

            @Override
            public long getTankCapacity(int index){
                return Integer.MAX_VALUE;
            }

            @Override
            public boolean isValid(int index, GasStack gas){
                if(!canVoid(gas))
                    return false;
                if(gas.getType().isIn(GAS_BLACKLIST))
                    return false;

                for(int i = 0; i < 9; i++){
                    ItemFilter filter = entity.getFluidFilter(i);
                    if(filter != null && filter.matches(gas))
                        return entity.isFluidFilterWhitelist();
                }
                return !entity.isFluidFilterWhitelist();
            }

            @Override
            public GasStack insertChemical(int index, GasStack gas, Action action){
                if(this.isValid(index, gas))
                    return GasStack.EMPTY;
                return gas;
            }

            @Override
            public GasStack extractChemical(int index, long amount, Action action){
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
        ItemStack stack = new ItemStack(MekanismBlocks.CREATIVE_CHEMICAL_TANK);
        stack.getCapability(Capabilities.GAS_HANDLER_CAPABILITY).ifPresent(handler -> {
            GasStack gas = ((GasStack)gasStack).copy();
            gas.setAmount(handler.getTankCapacity(0));
            handler.setChemicalInTank(0, gas);
        });
        return stack;
    }
}
