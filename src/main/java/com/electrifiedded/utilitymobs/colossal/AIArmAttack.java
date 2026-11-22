package com.electrifiedded.utilitymobs.colossal;

import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.Vec3d;
import com.electrifiedded.utilitymobs.animapi.AIAnimation;

public class AIArmAttack extends AIAnimation {
   public final EntityColossalGolem golem;
   private final int animId;

   public AIArmAttack(EntityColossalGolem golem, int id) {
      super(golem);
      this.golem = golem;
      this.animId = id;
      this.setMutexBits(0);
   }

   @Override
   public int getAnimID() {
      return this.animId;
   }

   @Override
   public boolean isAutomatic() {
      return true;
   }

   @Override
   public int getDuration() {
      return 16;
   }

   public void updateTask() {
      if (this.golem.getAnimTick() == 2) {
         Vec3d lookVec = this.golem.getLookVec();
         List list = this.golem
            .world
            .getEntitiesWithinAABBExcludingEntity(
               this.golem,
               this.golem
                  .getEntityBoundingBox()
                  .offset(lookVec.x * this.golem.width, 0.0, lookVec.z * this.golem.width)
                  .grow(0.5, 2.0, 0.5)
            );
         double reach = this.golem.width * this.golem.width * 4.0F + this.golem.width;

         for (Object entity : list) {
            if (entity != this.golem.riddenByEntity_()
               && entity instanceof EntityLivingBase
               && this.canDamage((Entity)entity)
               && this.golem.getDistanceSq(((Entity)entity).posX, ((Entity)entity).getEntityBoundingBox().minY, ((Entity)entity).posZ)
                  <= reach) {
               this.golem.attackEntityAsMobFinish((Entity)entity);
            }
         }
      }
   }

   private boolean canDamage(Entity entity) {
      return this.golem.riddenByEntity_() != null && !(entity instanceof IEntityOwnable) && !(entity instanceof EntityPlayer)
         ? true
         : this.golem.targetHelper.isValidTarget(entity);
   }
}
