package com.electrifiedded.utilitymobs.animapi;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIBase;

public abstract class AIAnimation extends EntityAIBase {
   private IAnimatedEntity animatedEntity;

   public AIAnimation(IAnimatedEntity entity) {
      this.animatedEntity = entity;
      this.setMutexBits(7);
   }

   public abstract int getAnimID();

   public <T extends EntityLiving> T getEntity() {
      return (T)this.animatedEntity;
   }

   public abstract boolean isAutomatic();

   public abstract int getDuration();

   public boolean shouldAnimate() {
      return false;
   }

   public boolean shouldExecute() {
      return this.isAutomatic() ? this.animatedEntity.getAnimID() == this.getAnimID() : this.shouldAnimate();
   }

   public void startExecuting() {
      if (!this.isAutomatic()) {
         AnimationAPI.sendAnimPacket(this.animatedEntity, this.getAnimID());
      }

      this.animatedEntity.setAnimTick(0);
   }

   public boolean shouldContinueExecuting() {
      return this.animatedEntity.getAnimTick() < this.getDuration();
   }

   public void resetTask() {
      AnimationAPI.sendAnimPacket(this.animatedEntity, 0);
   }
}
