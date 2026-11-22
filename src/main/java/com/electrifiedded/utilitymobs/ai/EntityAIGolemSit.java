package com.electrifiedded.utilitymobs.ai;

import net.minecraft.entity.ai.EntityAIBase;
import com.electrifiedded.utilitymobs.block.EntityContainerGolem;
import com.electrifiedded.utilitymobs.golem.EntityUtilityGolem;

public class EntityAIGolemSit extends EntityAIBase {
   public final EntityUtilityGolem golem;
   public boolean sitAnywhere = false;
   public boolean sit = false;

   public EntityAIGolemSit(EntityUtilityGolem entity) {
      this.golem = entity;
      this.setMutexBits(5);
   }

   public boolean shouldExecute() {
      return this.sitAnywhere || !this.golem.isInWater() && this.golem.onGround
         ? this.sit || this.golem instanceof EntityContainerGolem && ((EntityContainerGolem)this.golem).isOpen()
         : false;
   }

   public void startExecuting() {
      this.golem.getNavigator().clearPath();
      this.golem.setSitting(true);
   }

   public void resetTask() {
      this.golem.setSitting(false);
   }
}
