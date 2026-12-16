package com.supermartijn642.trashcans;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.supermartijn642.core.block.BaseBlockEntity;
import com.supermartijn642.core.block.TickableBlockEntity;
import com.supermartijn642.trashcans.filter.ItemFilter;
import com.supermartijn642.trashcans.filter.LiquidTrashCanFilters;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleVariantStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.Containers;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;
import team.reborn.energy.api.EnergyStorage;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;

/**
 * Created 7/10/2020 by SuperMartijn642
 */
public class TrashCanBlockEntity extends BaseBlockEntity implements TickableBlockEntity {

    public static final int DEFAULT_ENERGY_LIMIT = 10000, MAX_ENERGY_LIMIT = 10000000, MIN_ENERGY_LIMIT = 1;
    public static final int MAX_DELETED_ITEMS = 6;

    /**
     * Copy of {@link ItemStack#CODEC}, but not arbitrary limited to 99 stack size.
     */
    private static final Codec<ItemStack> NOT_LIMITED_ITEM_STACK_CODEC = Codec.lazyInitialized(() -> MapCodec.<ItemStack>recursive(
        "ItemStack",
        codec -> RecordCodecBuilder.mapCodec(
            app -> app.group(
                Item.CODEC.fieldOf("id").forGetter(ItemStack::typeHolder),
                ExtraCodecs.POSITIVE_INT.fieldOf("count").orElse(1).forGetter(ItemStack::getCount),
                DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(ItemStack::getComponentsPatch)
            ).apply(app, ItemStack::new)
        )
    ).codec());

    public final Storage<ItemVariant> itemHandler = TrashCanResourceHandlers.createItemHandler(this);
    public final Storage<FluidVariant> fluidHandler = TrashCanResourceHandlers.createFluidHandler(this);
    public final EnergyStorage energyHandler = TrashCanResourceHandlers.createEnergyHandler(this);

    private final boolean items;
    private final ArrayList<ItemStack> itemFilter = new ArrayList<>();
    private boolean itemFilterWhitelist = false;
    private final LinkedList<ItemStack> deletedItems = new LinkedList<>(); // We don't care about iteration, insertion at index 0 and removal of last element should be as fast as possible
    private final boolean liquids;
    private final ArrayList<ItemFilter> liquidFilter = new ArrayList<>();
    private boolean liquidFilterWhitelist = false;
    private ItemStack liquidItem = ItemStack.EMPTY;
    private final boolean energy;
    private int energyLimit = DEFAULT_ENERGY_LIMIT;
    private boolean useEnergyLimit = false;
    private ItemStack energyItem = ItemStack.EMPTY;

    public TrashCanBlockEntity(BlockEntityType<?> blockEntityType, BlockPos pos, BlockState state, boolean items, boolean liquids, boolean energy){
        super(blockEntityType, pos, state);
        this.items = items;
        this.liquids = liquids;
        this.energy = energy;

        for(int i = 0; i < 9; i++){
            this.itemFilter.add(ItemStack.EMPTY);
            this.liquidFilter.add(null);
        }
    }

    @Override
    public void update(){
        if(this.liquids && !this.liquidItem.isEmpty() && this.liquidItem.getCount() == 1 && this.liquidItem.getItem() != Items.BUCKET){
            ContainerItemContext context = createItemContext(this.liquidItem);
            Storage<FluidVariant> storage = context.find(FluidStorage.ITEM);
            if(storage != null && storage.supportsExtraction()){
                try(Transaction transaction = Transaction.openOuter()){
                    boolean changed = false;
                    for(StorageView<FluidVariant> slot : storage){
                        if(!slot.isResourceBlank() && !slot.getResource().getFluid().builtInRegistryHolder().is(TrashCans.FLUID_BLACKLIST) && slot.getAmount() > 0 && slot.extract(slot.getResource(), slot.getAmount(), transaction) > 0)
                            changed = true;
                    }
                    if(changed && (context.getItemVariant().isBlank() || context.getAmount() <= context.getItemVariant().getItem().getDefaultMaxStackSize())){
                        transaction.commit();
                        ItemStack result = context.getItemVariant().toStack((int)context.getAmount());
                        if(!ItemStack.matches(this.liquidItem, result)){
                            this.liquidItem = result;
                            this.dataChanged();
                        }
                    }
                }
            }
        }
        if(this.energy && !this.energyItem.isEmpty() && this.energyItem.getCount() == 1){
            ContainerItemContext context = createItemContext(this.energyItem);
            EnergyStorage storage = context.find(EnergyStorage.ITEM);
            if(storage != null && storage.supportsExtraction() && storage.getAmount() > 0){
                try(Transaction transaction = Transaction.openOuter()){
                    boolean changed = storage.supportsExtraction() && storage.extract(storage.getAmount(), transaction) > 0;
                    if(changed && (context.getItemVariant().isBlank() || context.getAmount() <= context.getItemVariant().getItem().getDefaultMaxStackSize())){
                        transaction.commit();
                        ItemStack result = context.getItemVariant().toStack((int)context.getAmount());
                        if(!ItemStack.matches(this.energyItem, result)){
                            this.energyItem = result;
                            this.dataChanged();
                        }
                    }
                }
            }
        }
    }

    // Replacement for the removed ContainerItemContext#withInitial, as changes to a constant context's main slot are discarded
    private static ContainerItemContext createItemContext(ItemStack stack){
        SingleVariantStorage<ItemVariant> slot = new SingleVariantStorage<>() {
            @Override
            protected ItemVariant getBlankVariant(){
                return ItemVariant.blank();
            }

            @Override
            protected long getCapacity(ItemVariant variant){
                return variant.getItem().getDefaultMaxStackSize();
            }
        };
        slot.variant = ItemVariant.of(stack);
        slot.amount = stack.getCount();
        return ContainerItemContext.ofSingleSlot(slot);
    }

    public boolean handlesItems(){
        return this.items;
    }

    public ItemStack getItemFilter(int index){
        return this.itemFilter.get(index);
    }

    public void setItemFilter(int index, ItemStack stack){
        if(stack.isEmpty())
            stack = ItemStack.EMPTY;
        else{
            stack = stack.copy();
            stack.setCount(1);
        }
        this.itemFilter.set(index, stack);
        this.dataChanged();
    }

    public boolean matchesItemFilter(ItemStack stack){
        if(stack.typeHolder().is(TrashCans.ITEM_BLACKLIST))
            return false;
        for(ItemStack filter : this.itemFilter){
            if(!filter.isEmpty() && ItemStack.isSameItem(stack, filter))
                return this.itemFilterWhitelist;
        }
        return !this.itemFilterWhitelist;
    }

    public boolean matchesItemFilter(ItemVariant resource){
        if(resource.getItem().builtInRegistryHolder().is(TrashCans.ITEM_BLACKLIST))
            return false;
        for(ItemStack filter : this.itemFilter){
            if(!filter.isEmpty() && resource.isOf(filter.getItem()))
                return this.itemFilterWhitelist;
        }
        return !this.itemFilterWhitelist;
    }

    public boolean isItemFilterWhitelist(){
        return this.itemFilterWhitelist;
    }

    public void toggleItemFilterWhitelist(){
        this.itemFilterWhitelist = !this.itemFilterWhitelist;
        this.dataChanged();
    }

    public void pushDeletedItem(ItemStack stack){
        if(!this.deletedItems.isEmpty()){
            ItemStack last = this.deletedItems.getFirst();
            if(ItemStack.isSameItemSameComponents(last, stack)){
                int added = Math.min(stack.getCount(), last.getMaxStackSize() - last.getCount());
                if(added > 0){
                    last.grow(added);
                    stack.shrink(added);
                    if(stack.isEmpty()){
                        this.dataChanged();
                        return;
                    }
                }
            }
        }
        if(stack.getCount() > stack.getMaxStackSize())
            stack.setCount(stack.getMaxStackSize());
        this.deletedItems.addFirst(stack);
        if(this.deletedItems.size() > MAX_DELETED_ITEMS)
            this.deletedItems.removeLast();
        this.dataChanged();
    }

    public void setDeletedItem(int index, ItemStack stack){
        if(stack.isEmpty())
            throw new IllegalArgumentException("Stack cannot be empty!");
        this.deletedItems.set(index, stack);
        this.dataChanged();
    }

    public void removeDeletedItem(int index){
        this.deletedItems.remove(index);
        this.dataChanged();
    }

    public LinkedList<ItemStack> getDeletedItems(){
        return this.deletedItems;
    }

    public ItemStack getDeletedItem(int index){
        return this.deletedItems.get(index);
    }

    public void restoreDeletedItems(ItemStack[] items){ // Used when transaction are canceled
        this.deletedItems.clear();
        this.deletedItems.addAll(Arrays.asList(items));
        this.dataChanged();
    }

    public boolean handlesFluids(){
        return this.liquids;
    }

    public ItemStack getFluidItem(){
        return this.liquidItem;
    }

    public void setFluidItem(ItemStack stack){
        this.liquidItem = stack;
        this.dataChanged();
    }

    @Nullable
    public ItemFilter getFluidFilter(int index){
        return this.liquidFilter.get(index);
    }

    public void setFluidFilter(int index, @Nullable ItemFilter filter){
        this.liquidFilter.set(index, filter);
        this.dataChanged();
    }

    public boolean matchesFluidFilter(ItemStack stack){
        if(TrashCanResourceHandlers.doesItemContainBlacklistedFluid(stack))
            return false;
        for(ItemFilter filter : this.liquidFilter){
            if(filter != null && filter.matches(stack))
                return this.liquidFilterWhitelist;
        }
        return !this.liquidFilterWhitelist;
    }

    public boolean matchesFluidFilter(FluidVariant resource){
        if(resource.getFluid().builtInRegistryHolder().is(TrashCans.FLUID_BLACKLIST))
            return false;
        for(ItemFilter filter : this.liquidFilter){
            if(filter != null && filter.matches(resource))
                return this.liquidFilterWhitelist;
        }
        return !this.liquidFilterWhitelist;
    }

    public boolean isFluidFilterWhitelist(){
        return this.liquidFilterWhitelist;
    }

    public void toggleFluidFilterWhitelist(){
        this.liquidFilterWhitelist = !this.liquidFilterWhitelist;
        this.dataChanged();
    }

    public boolean handlesEnergy(){
        return this.energy;
    }

    public ItemStack getEnergyItem(){
        return this.energyItem;
    }

    public void setEnergyItem(ItemStack stack){
        this.energyItem = stack;
        this.dataChanged();
    }

    public int getEnergyLimit(){
        return this.energyLimit;
    }

    public void setEnergyLimit(int limit){
        limit = Math.clamp(limit, MIN_ENERGY_LIMIT, MAX_ENERGY_LIMIT);
        if(limit == this.energyLimit)
            return;
        this.energyLimit = limit;
        this.dataChanged();
    }

    public boolean isEnergyLimited(){
        return this.useEnergyLimit;
    }

    public void toggleEnergyLimited(){
        this.useEnergyLimit = !this.useEnergyLimit;
        this.dataChanged();
    }

    public int getMaxEnergyInsertion(){
        return this.useEnergyLimit ? this.energyLimit : Integer.MAX_VALUE;
    }

    public void dropSlotItems(){
        if(this.level == null || this.level.isClientSide())
            return;
        if(!this.liquidItem.isEmpty())
            Containers.dropItemStack(this.level, this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ(), this.liquidItem);
        if(!this.energyItem.isEmpty())
            Containers.dropItemStack(this.level, this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ(), this.energyItem);
        this.liquidItem = ItemStack.EMPTY;
        this.energyItem = ItemStack.EMPTY;
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state){
        super.preRemoveSideEffects(pos, state);
        this.dropSlotItems();
    }

    @Override
    protected void writeData(ValueOutput output){
        if(this.items){
            for(int i = 0; i < this.itemFilter.size(); i++)
                if(!this.itemFilter.get(i).isEmpty())
                    output.store("itemFilter" + i, NOT_LIMITED_ITEM_STACK_CODEC, this.itemFilter.get(i));
            output.putBoolean("itemFilterWhitelist", this.itemFilterWhitelist);
            var deletedItems = output.list("deletedItems", NOT_LIMITED_ITEM_STACK_CODEC);
            for(ItemStack stack : this.deletedItems)
                deletedItems.add(stack);
        }
        if(this.liquids){
            for(int i = 0; i < this.liquidFilter.size(); i++)
                if(this.liquidFilter.get(i) != null)
                    LiquidTrashCanFilters.write(this.liquidFilter.get(i), output.child("liquidFilter" + i));
            output.putBoolean("liquidFilterWhitelist", this.liquidFilterWhitelist);
            if(!this.liquidItem.isEmpty())
                output.store("liquidItem", NOT_LIMITED_ITEM_STACK_CODEC, this.liquidItem);
        }
        if(this.energy){
            output.putBoolean("useEnergyLimit", this.useEnergyLimit);
            output.putInt("energyLimit", this.energyLimit);
            if(!this.energyItem.isEmpty())
                output.store("energyItem", NOT_LIMITED_ITEM_STACK_CODEC, this.energyItem);
        }
    }

    @Override
    protected void readData(ValueInput input){
        if(this.items){
            for(int i = 0; i < this.itemFilter.size(); i++)
                this.itemFilter.set(i, input.read("itemFilter" + i, NOT_LIMITED_ITEM_STACK_CODEC).orElse(ItemStack.EMPTY));
            this.itemFilterWhitelist = input.getBooleanOr("itemFilterWhitelist", false);
            this.deletedItems.clear();
            for(ItemStack stack : input.listOrEmpty("deletedItems", NOT_LIMITED_ITEM_STACK_CODEC))
                this.deletedItems.add(stack);
        }
        if(this.liquids){
            for(int i = 0; i < this.liquidFilter.size(); i++)
                this.liquidFilter.set(i, input.child("liquidFilter" + i).map(LiquidTrashCanFilters::read).orElse(null));
            this.liquidFilterWhitelist = input.getBooleanOr("liquidFilterWhitelist", false);
            this.liquidItem = input.read("liquidItem", NOT_LIMITED_ITEM_STACK_CODEC).orElse(ItemStack.EMPTY);
        }
        if(this.energy){
            this.useEnergyLimit = input.getBooleanOr("useEnergyLimit", false);
            this.energyLimit = input.getIntOr("energyLimit", DEFAULT_ENERGY_LIMIT);
            this.energyItem = input.read("energyItem", NOT_LIMITED_ITEM_STACK_CODEC).orElse(ItemStack.EMPTY);
        }
    }
}
