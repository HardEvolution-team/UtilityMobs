package com.electrifiedded.utilitymobs.animapi.packet;

import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.World;
import com.electrifiedded.utilitymobs.animapi.IAnimatedEntity;

public class PacketAnim implements IMessage {
   private byte animID;
   private int entityID;

   public PacketAnim() {
   }

   public PacketAnim(byte anim, int entity) {
      this.animID = anim;
      this.entityID = entity;
   }

   public void toBytes(ByteBuf buffer) {
      buffer.writeByte(this.animID);
      buffer.writeInt(this.entityID);
   }

   public void fromBytes(ByteBuf buffer) {
      this.animID = buffer.readByte();
      this.entityID = buffer.readInt();
   }

   public static class Handler implements IMessageHandler<PacketAnim, IMessage> {
      @Override
      public IMessage onMessage(PacketAnim packet, MessageContext ctx) {
         com.electrifiedded.utilitymobs._UtilityMobs.proxy.handleAnim(packet.entityID, packet.animID);
         return null;
      }
   }
}
