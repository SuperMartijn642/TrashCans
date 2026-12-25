package com.supermartijn642.trashcans.compat.mekanism;

import com.supermartijn642.trashcans.TrashCanBlockEntity;
import com.supermartijn642.trashcans.TrashCans;
import com.supermartijn642.trashcans.TrashCansConfig;
import com.supermartijn642.trashcans.filter.ItemFilter;
import com.supermartijn642.trashcans.filter.LiquidTrashCanFilters;
import mekanism.api.MekanismRegistries;
import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.ChemicalResource;
import mekanism.api.chemical.ChemicalStack;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.component.containers.type.ContainerType;
import mekanism.common.registries.MekanismBlocks;
import net.minecraft.core.Direction;
import net.minecraft.core.RegistryAccess;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

/**
 * Created 12/19/2020 by SuperMartijn642
 */
public class MekanismCompatOn extends MekanismCompatOff {

    private static final TagKey<Chemical> GAS_BLACKLIST = TagKey.create(MekanismRegistries.Keys.CHEMICAL, TrashCans.identifier("blacklist"));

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
    public boolean doesItemHaveGasStored(ItemStack stack, RegistryAccess registries){
        ResourceHandler<ChemicalResource> handler = stack.getCapability(Capabilities.CHEMICAL.item(), ItemAccess.forStack(stack));
        if(handler == null)
            return false;
        for(int i = 0; i < handler.size(); i++){
            ChemicalResource chemical = handler.getResource(i);
            if(!chemical.isEmpty() && handler.getAmountAsInt(i) > 0 && canVoid(chemical, registries))
                return true;
        }
        return false;
    }

    @Override
    public boolean doesItemHaveBlacklistedGasStored(ItemStack stack){
        ResourceHandler<ChemicalResource> handler = stack.getCapability(Capabilities.CHEMICAL.item(), ItemAccess.forStack(stack));
        if(handler == null)
            return false;
        for(int i = 0; i < handler.size(); i++){
            ChemicalResource chemical = handler.getResource(i);
            if(!chemical.isEmpty() && chemical.is(GAS_BLACKLIST))
                return true;
        }
        return false;
    }

    @Override
    public boolean doesItemHaveGasHandler(ItemStack stack){
        return stack.getCapability(Capabilities.CHEMICAL.item(), ItemAccess.forStack(stack)) != null;
    }

    @Override
    public void drainGasFromItem(ItemAccess access, RegistryAccess registries){
        ResourceHandler<ChemicalResource> handler = access.getCapability(Capabilities.CHEMICAL.item());
        if(handler == null)
            return;
        try(Transaction transaction = Transaction.openRoot()){
            for(int i = 0; i < handler.size(); i++){
                int amount = handler.getAmountAsInt(i);
                ChemicalResource chemical = handler.getResource(i);
                if(amount > 0 && !chemical.isEmpty() && canVoid(chemical, registries) && !chemical.is(GAS_BLACKLIST))
                    handler.extract(i, chemical, amount, transaction);
            }
            transaction.commit();
        }
    }

    private static boolean canVoid(ChemicalResource chemical, @Nullable RegistryAccess registries){
        return !chemical.isRadioactive(registries) || TrashCansConfig.allowVoidingNuclearWaste.get();
    }

    @Override
    public Object createGasHandler(TrashCanBlockEntity entity){
        return new TrashCanGasHandler(entity);
    }

    @Override
    public boolean isGasStack(Object obj){
        return obj instanceof ChemicalStack;
    }

    @Override
    public ItemStack getChemicalTankForGasStack(Object gasStack){
        return ContainerType.CHEMICAL.getFilledVariant(MekanismBlocks.CREATIVE_CHEMICAL_TANK.getItemHolder(), ((ChemicalStack)gasStack).typeHolder(), null);
    }

    private static class TrashCanGasHandler implements ResourceHandler<ChemicalResource> {

        private final TrashCanBlockEntity entity;

        private TrashCanGasHandler(TrashCanBlockEntity entity){
            this.entity = entity;
        }

        @Override
        public int size(){
            return 1;
        }

        @Override
        public ChemicalResource getResource(int index){
            return ChemicalResource.EMPTY;
        }

        @Override
        public long getAmountAsLong(int index){
            return 0;
        }

        @Override
        public long getCapacityAsLong(int index, ChemicalResource resource){
            return Long.MAX_VALUE;
        }

        @Override
        public boolean isValid(int index, ChemicalResource resource){
            Level level = this.entity.getLevel();
            if(!canVoid(resource, level == null ? null : level.registryAccess()))
                return false;
            if(resource.is(GAS_BLACKLIST))
                return false;

            for(int i = 0; i < 9; i++){
                ItemFilter filter = this.entity.getFluidFilter(i);
                if(filter != null && filter.matches(resource))
                    return this.entity.isFluidFilterWhitelist();
            }
            return !this.entity.isFluidFilterWhitelist();
        }

        @Override
        public int insert(int index, ChemicalResource resource, int amount, TransactionContext transaction){
            return this.insert(resource, amount, transaction);
        }

        @Override
        public int insert(ChemicalResource resource, int amount, TransactionContext transaction){
            TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
            return this.isValid(0, resource) ? amount : 0;
        }

        @Override
        public int extract(int index, ChemicalResource resource, int amount, TransactionContext transaction){
            return 0;
        }

        @Override
        public int extract(ChemicalResource resource, int amount, TransactionContext transaction){
            return 0;
        }
    }
}
