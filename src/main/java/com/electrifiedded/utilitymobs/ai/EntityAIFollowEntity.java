package com.electrifiedded.utilitymobs.ai;

import java.util.Iterator;
import java.util.List;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.monster.EntityGolem;

public class EntityAIFollowEntity extends EntityAIBase {
   private final Class followClass;
   private final float rangeMin;
   private final float rangeMax;
   private final EntityGolem golem;
   private EntityLivingBase followEntity;
   private double moveSpeed;
   private boolean isFollowing = false;

   public EntityAIFollowEntity(EntityGolem entity, Class<? extends EntityLivingBase> target, double speed, float min, float max) {
      this.followEntity = null;
      this.golem = entity;
      this.followClass = target;
      this.moveSpeed = speed;
      this.rangeMin = min;
      this.rangeMax = max;
      this.setMutexBits(3);
   }

   public boolean shouldExecute() {
      if (this.followClass != null && this.golem.getAttackTarget() == null) {
         List l = this.golem.world.getEntitiesWithinAABB(this.followClass, this.golem.getEntityBoundingBox().grow(this.rangeMax, this.rangeMax, this.rangeMax));
         if (l.size() == 0) {
            return false;
         } else {
            Iterator itr = l.iterator();
            if (itr.hasNext()) {
               this.followEntity = (EntityLivingBase)itr.next();
            }

            return this.followEntity == null
               ? false
               : !(this.golem.getDistanceSq(this.followEntity) < this.rangeMin * this.rangeMin) && this.golem.getEntitySenses().canSee(this.followEntity);
         }
      } else {
         return false;
      }
   }

   public boolean shouldContinueExecuting() {
      return !this.golem.getNavigator().noPath() && this.golem.getAttackTarget() == null;
   }

   public void startExecuting() {
      this.isFollowing = false;
      this.golem.getNavigator().clearPath();
   }

   public void resetTask() {
      this.followEntity = null;
      this.golem.getNavigator().clearPath();
   }

   public void updateTask() {
      this.golem.getLookHelper().setLookPositionWithEntity(this.followEntity, 30.0F, 30.0F);
      this.golem.getNavigator().tryMoveToEntityLiving(this.followEntity, this.moveSpeed);
      this.isFollowing = true;
      if (this.isFollowing && this.golem.getDistanceSq(this.followEntity) < this.rangeMin * this.rangeMin && this.golem.getRNG().nextInt(10) == 0) {
         this.golem.getNavigator().clearPath();
      } else if ((
            this.isFollowing && this.golem.getDistanceSq(this.followEntity) > this.rangeMax * this.rangeMax
               || !this.golem.getEntitySenses().canSee(this.followEntity)
         )
         && this.golem.getRNG().nextInt(60) == 0) {
         this.golem.getNavigator().clearPath();
      }
   }
}
