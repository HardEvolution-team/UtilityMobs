package com.electrifiedded.utilitymobs.ai;

import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import com.electrifiedded.utilitymobs.golem.EntityUtilityGolem;

public class EntityAIGolemFollow extends EntityAIBase {
   public final EntityUtilityGolem golem;
   public double moveSpeed;
   public float minDistance;
   public float maxDistance;
   public EntityPlayer owner;
   public int pathDelay = 0;
   public boolean avoidsWater;

   public EntityAIGolemFollow(EntityUtilityGolem entity, double speed, float min, float max) {
      this.golem = entity;
      this.moveSpeed = speed;
      this.minDistance = min;
      this.maxDistance = max;
      this.setMutexBits(3);
   }

   public boolean shouldExecute() {
      EntityPlayer player = this.golem.getOwner();
      if (player != null && !this.golem.isSitting() && !(this.golem.getDistanceSq(player) < this.minDistance * this.minDistance)) {
         this.owner = player;
         return true;
      } else {
         return false;
      }
   }

   public boolean shouldContinueExecuting() {
      return !this.golem.getNavigator().noPath() && this.golem.getDistanceSq(this.owner) > this.maxDistance * this.maxDistance && !this.golem.isSitting();
   }

   public void startExecuting() {
      this.pathDelay = 0;
   }

   public void resetTask() {
      this.owner = null;
      this.golem.getNavigator().clearPath();
   }

   public void updateTask() {
      this.golem.getLookHelper().setLookPositionWithEntity(this.owner, 10.0F, this.golem.getVerticalFaceSpeed());
      if (!this.golem.isSitting() && --this.pathDelay <= 0) {
         this.pathDelay = 10;
         if (!this.golem.getNavigator().tryMoveToEntityLiving(this.owner, this.moveSpeed) && this.golem.getDistanceSq(this.owner) >= 144.0) {
            int i = (int)Math.floor(this.owner.posX) - 2;
            int j = (int)Math.floor(this.owner.posZ) - 2;
            int k = (int)Math.floor(this.owner.getEntityBoundingBox().minY);

            for (int l = 0; l <= 4; l++) {
               for (int i1 = 0; i1 <= 4; i1++) {
                  if ((l < 1 || i1 < 1 || l > 3 || i1 > 3)
                     && this.golem.world.getBlockState(new net.minecraft.util.math.BlockPos(i + l, k - 1, j + i1)).isSideSolid(this.golem.world, new net.minecraft.util.math.BlockPos(i + l, k - 1, j + i1), net.minecraft.util.EnumFacing.UP)
                     && !this.golem.world.getBlockState(new net.minecraft.util.math.BlockPos(i + l, k, j + i1)).isNormalCube()
                     && !this.golem.world.getBlockState(new net.minecraft.util.math.BlockPos(i + l, k + 1, j + i1)).isNormalCube()) {
                     this.golem.setLocationAndAngles(i + l + 0.5F, k, j + i1 + 0.5F, this.golem.rotationYaw, this.golem.rotationPitch);
                     this.golem.getNavigator().clearPath();
                     return;
                  }
               }
            }
         }
      }
   }
}
