package com.electrifiedded.utilitymobs.network;

import com.electrifiedded.utilitymobs.colossal.EntityColossalGolem;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class MessageUseGolem implements IMessage {
   @Override
   public void fromBytes(ByteBuf buf) {
      buf.readByte();
   }

   @Override
   public void toBytes(ByteBuf buf) {
      buf.writeByte(0);
   }

   public static class Handler implements IMessageHandler<MessageUseGolem, IMessage> {
      @Override
      public IMessage onMessage(MessageUseGolem message, MessageContext ctx) {
         EntityPlayerMP player = ctx.getServerHandler().player;
         player.getServerWorld().addScheduledTask(() -> {
            if (player.getRidingEntity() instanceof EntityColossalGolem) {
               ((EntityColossalGolem)player.getRidingEntity()).attackEntityAsMob(null);
            }
         });
         return null;
      }
   }
}
