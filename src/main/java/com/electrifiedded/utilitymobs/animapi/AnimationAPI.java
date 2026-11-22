package com.electrifiedded.utilitymobs.animapi;

import com.electrifiedded.utilitymobs._UtilityMobs;
import com.electrifiedded.utilitymobs.animapi.packet.PacketAnim;
import net.minecraft.entity.Entity;

/** Embedded AnimationAPI 1.2.2 (thehippomaster); 1.12 port uses the Utility Mobs channel instead of its own mod. */
public final class AnimationAPI {
   private AnimationAPI() {
   }

   public static void sendAnimPacket(IAnimatedEntity entity, int animID) {
      Entity e = (Entity)entity;
      if (!e.world.isRemote) {
         entity.setAnimID(animID);
         _UtilityMobs.CHANNEL.sendToAllTracking(new PacketAnim((byte)animID, e.getEntityId()), e);
      }
   }
}
