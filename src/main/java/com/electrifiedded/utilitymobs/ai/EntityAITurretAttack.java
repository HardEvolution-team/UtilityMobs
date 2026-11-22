package com.electrifiedded.utilitymobs.ai;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import com.electrifiedded.utilitymobs.turret.EntityTurretGolem;

public class EntityAITurretAttack extends EntityAIBase {
   public final EntityTurretGolem golem;
   public EntityLivingBase target;

   public EntityAITurretAttack(EntityTurretGolem entity) {
      this.golem = entity;
      this.setMutexBits(3);
   }

   public boolean shouldExecute() {
      EntityLivingBase entity = this.golem.getAttackTarget();
      if (entity == null) {
         return false;
      } else {
         this.target = entity;
         return true;
      }
   }

   public boolean shouldContinueExecuting() {
      if (this.golem.targetAI.shouldExecute()) {
         this.golem.targetAI.startExecuting();
         this.target = this.golem.getAttackTarget();
         return true;
      } else {
         return false;
      }
   }

   public void startExecuting() {
   }

   public void resetTask() {
      this.target = null;
      this.golem.setAttackTarget(null);
   }

   public void updateTask() {
      this.golem.getLookHelper().setLookPositionWithEntity(this.target, 30.0F, 30.0F);
      if (this.golem.getRNG().nextInt(40) == 0) {
         if (this.golem.getRNG().nextInt(2) == 0) {
            this.golem.golemAttackTime--;
         } else {
            this.golem.golemAttackTime++;
         }
      }

      if (this.golem.golemAttackTime <= 0) {
         this.golem.doRangedAttack(this.target);
         this.golem.golemAttackTime = this.golem.maxAttackTime;
      }
   }
}
