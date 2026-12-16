package com.supermartijn642.trashcans.packet;

import com.supermartijn642.core.network.BlockEntityBasePacket;
import com.supermartijn642.core.network.PacketContext;
import com.supermartijn642.trashcans.TrashCanBlockEntity;
import com.supermartijn642.trashcans.screen.TrashCanContainer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;

public abstract class TrashCanPacket extends BlockEntityBasePacket<TrashCanBlockEntity> {

    public TrashCanPacket(BlockPos pos){
        super(pos);
    }

    public TrashCanPacket(){
    }

    @Override
    protected void handle(BlockPos pos, PacketContext context){
        EntityPlayer player = context.getSendingPlayer();
        if(player == null || !(player.openContainer instanceof TrashCanContainer))
            return;
        TrashCanContainer container = (TrashCanContainer)player.openContainer;
        if(!pos.equals(container.getBlockEntityPos()))
            return;
        TrashCanBlockEntity entity = container.getBlockEntity();
        if(entity == null || entity.isInvalid())
            return;
        this.handle(entity, context);
    }
}
