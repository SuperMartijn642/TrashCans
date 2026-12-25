package com.supermartijn642.trashcans.compat.mekanism;

import com.supermartijn642.trashcans.TrashCanBlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.transfer.access.ItemAccess;

/**
 * Created 12/19/2020 by SuperMartijn642
 */
public class MekanismCompatOff {

    public boolean isInstalled(){
        return false;
    }

    public BlockCapability<Object,Direction> getGasHandlerCapability(){
        return null;
    }

    public boolean doesItemHaveGasStored(ItemStack stack, RegistryAccess registries){
        return false;
    }

    public boolean doesItemHaveBlacklistedGasStored(ItemStack stack){
        return false;
    }

    public boolean doesItemHaveGasHandler(ItemStack stack){
        return false;
    }

    public void drainGasFromItem(ItemAccess access, RegistryAccess registries){
    }

    public Object createGasHandler(TrashCanBlockEntity entity){
        return null;
    }

    public boolean isGasStack(Object obj){
        return false;
    }

    public ItemStack getChemicalTankForGasStack(Object gasStack){
        return ItemStack.EMPTY;
    }
}
