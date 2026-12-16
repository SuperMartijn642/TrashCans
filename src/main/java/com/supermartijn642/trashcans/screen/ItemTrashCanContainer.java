package com.supermartijn642.trashcans.screen;

import com.supermartijn642.core.TextComponents;
import com.supermartijn642.core.gui.CustomSlot;
import com.supermartijn642.core.gui.CustomSlotGroup;
import com.supermartijn642.trashcans.TrashCanBlockEntity;
import com.supermartijn642.trashcans.TrashCans;
import com.supermartijn642.trashcans.TrashCansConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

/**
 * Created 7/11/2020 by SuperMartijn642
 */
public class ItemTrashCanContainer extends TrashCanContainer {

    List<CustomSlot> deletedItemSlots;

    public ItemTrashCanContainer(Player player, BlockPos pos){
        super(TrashCans.item_trash_can_container, player, pos, 202, 180);
    }

    @Override
    protected void addSlots(Player player, TrashCanBlockEntity entity){
        this.addSlot(
            CustomSlot.builder()
                .position(93, 25)
                .filter(s -> this.object.matchesItemFilter(s))
                .inserter(s -> {
                    int count = s.getCount();
                    this.object.pushDeletedItem(s);
                    return count;
                })
                .setter(s -> {
                    if(!s.isEmpty())
                        this.object.pushDeletedItem(s.copy());
                })
                .canExtract(false)
                .build().getVanillaSlot()
        );

        // Item filter
        CustomSlotGroup filterGroup = CustomSlotGroup.create(TextComponents.translation("trashcans.gui.item_trash_can.filter").get(), CustomSlotGroup.TAB_ORDER_CONTAINER);
        for(int column = 0; column < 9; column++){
            int slotIndex = column;
            this.addSlot(
                CustomSlot.builder()
                    .position(8 + column * 18, 64)
                    .getter(() -> this.object.getItemFilter(slotIndex))
                    .canInsertExtract(false)
                    .group(filterGroup)
                    .build().getVanillaSlot()
            );
        }

        // Deleted items
        CustomSlotGroup deletedItemsGroup = CustomSlotGroup.create(TextComponents.translation("trashcans.gui.item_trash_can.deleted_items").get(), CustomSlotGroup.TAB_ORDER_CONTAINER);
        List<CustomSlot> deletedItemSlots = new ArrayList<>(TrashCanBlockEntity.MAX_DELETED_ITEMS);
        for(int i = 0; i < TrashCanBlockEntity.MAX_DELETED_ITEMS; i++){
            int index = i;
            deletedItemSlots.add(
                CustomSlot.builder()
                    .getter(() -> {
                        LinkedList<ItemStack> items = this.object.getDeletedItems();
                        return items.size() > index ? items.get(index) : ItemStack.EMPTY;
                    })
                    .setter(s -> {
                        LinkedList<ItemStack> items = this.object.getDeletedItems();
                        if(items.size() > index){
                            if(s.isEmpty())
                                this.object.removeDeletedItem(index);
                            else
                                this.object.setDeletedItem(index, s);
                        }
                    })
                    .canInsert(false)
                    .canExtract(TrashCansConfig.retrieveDeletedItems.get())
                    .extractor(amount -> {
                        if(index >= this.object.getDeletedItems().size())
                            return ItemStack.EMPTY;
                        ItemStack stack = this.object.getDeletedItem(index);
                        int extracted = Math.min(amount, Math.min(stack.getCount(), stack.getMaxStackSize()));
                        if(extracted == stack.getCount())
                            this.object.removeDeletedItem(index);
                        else
                            this.object.setDeletedItem(index, stack.copyWithCount(stack.getCount() - extracted));
                        return stack.copyWithCount(extracted);
                    })
                    .group(deletedItemsGroup)
                    .build()
            );
        }
        deletedItemSlots.forEach(s -> s.setActive(false));
        deletedItemSlots.forEach(s -> this.addSlot(s.getVanillaSlot()));
        this.deletedItemSlots = deletedItemSlots;
    }

    @Override
    protected boolean isDeletedItemSlot(int index){
        return index >= 10 && index < 10 + TrashCanBlockEntity.MAX_DELETED_ITEMS;
    }

    @Override
    public void clicked(int index, int dragType, ContainerInput input, Player player){
        if(!this.validateObjectOrClose())
            return;

        if(index >= 1 && index <= 9){
            this.object.setItemFilter(index - 1, this.getCarried());
            return;
        }
        super.clicked(index, dragType, input, player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index){
        if(!this.validateObjectOrClose())
            return ItemStack.EMPTY;

        if(index >= 1 && index <= 9)
            this.object.setItemFilter(index - 1, this.getCarried());
        else if(index >= 10 && index < 10 + TrashCanBlockEntity.MAX_DELETED_ITEMS){
            if(!TrashCansConfig.retrieveDeletedItems.get())
                return ItemStack.EMPTY;
            if(index - 10 >= this.object.getDeletedItems().size())
                return ItemStack.EMPTY;
            ItemStack stack = this.object.getDeletedItem(index - 10).copy();
            if(this.moveItemStackTo(stack, 10 + TrashCanBlockEntity.MAX_DELETED_ITEMS, this.slots.size(), true)){
                if(stack.isEmpty())
                    this.object.removeDeletedItem(index - 10);
                else
                    this.object.setDeletedItem(index - 10, stack);
            }
        }else if(index >= 10 + TrashCanBlockEntity.MAX_DELETED_ITEMS){
            Slot slot = this.getSlot(index);
            ItemStack stack = slot.getItem();
            if(!stack.isEmpty() && this.object.matchesItemFilter(stack)){
                this.object.pushDeletedItem(stack.copy());
                slot.set(ItemStack.EMPTY);
            }
        }
        return ItemStack.EMPTY;
    }
}
