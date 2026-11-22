package com.electrifiedded.utilitymobs.network;

import com.electrifiedded.utilitymobs.TargetHelper;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;

/**
 * Syncs a player's target helper. 1.12 port: the payload is applied in the handler on the main thread (not in
 * fromBytes), and the server only accepts a list from the player that owns it.
 */
public class MessageTargetHelper implements IMessage {
   private String owner;
   private ByteBuf data;

   public MessageTargetHelper() {
   }

   public MessageTargetHelper(TargetHelper targetHelper) {
      this.owner = targetHelper.owner;
   }

   @Override
   public void fromBytes(ByteBuf buf) {
      this.owner = ByteBufUtils.readUTF8String(buf);
      this.data = Unpooled.copiedBuffer(buf);
   }

   @Override
   public void toBytes(ByteBuf buf) {
      ByteBufUtils.writeUTF8String(buf, this.owner);
      TargetHelper.getTargetHelper(this.owner).save(buf);
   }

   public static class Handler implements IMessageHandler<MessageTargetHelper, IMessage> {
      @Override
      public IMessage onMessage(MessageTargetHelper message, MessageContext ctx) {
         if (message.owner == null || message.owner.isEmpty()) {
            return null;
         }
         if (ctx.side == Side.SERVER) {
            EntityPlayerMP sender = ctx.getServerHandler().player;
            if (!message.owner.equals(sender.getName())) {
               return null;
            }
            sender.getServerWorld().addScheduledTask(() -> TargetHelper.getTargetHelper(message.owner).load(message.data));
         } else {
            FMLCommonHandler.instance().getWorldThread(ctx.netHandler).addScheduledTask(() -> TargetHelper.getTargetHelper(message.owner).load(message.data));
         }
         return null;
      }
   }
}
