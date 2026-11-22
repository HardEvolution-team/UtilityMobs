package com.electrifiedded.utilitymobs.network;

import com.electrifiedded.utilitymobs.TargetHelper;
import com.electrifiedded.utilitymobs._UtilityMobs;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class MessageFetchTargetHelper implements IMessage {
   @Override
   public void fromBytes(ByteBuf buf) {
      buf.readByte();
   }

   @Override
   public void toBytes(ByteBuf buf) {
      buf.writeByte(0);
   }

   public static class Handler implements IMessageHandler<MessageFetchTargetHelper, IMessage> {
      @Override
      public IMessage onMessage(MessageFetchTargetHelper message, MessageContext ctx) {
         String name = _UtilityMobs.proxy.getPlayer();
         return name == null ? null : new MessageTargetHelper(TargetHelper.getTargetHelper(name));
      }
   }
}
