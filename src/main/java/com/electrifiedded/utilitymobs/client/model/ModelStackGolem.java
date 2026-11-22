package com.electrifiedded.utilitymobs.client.model;

import net.minecraft.client.model.ModelSnowMan;
import net.minecraft.entity.Entity;
import com.electrifiedded.utilitymobs.golem.EntityUtilityGolem;

public class ModelStackGolem extends ModelSnowMan {
   public void setRotationAngles(float time, float moveSpeed, float rotationFloat, float rotationYaw, float rotationPitch, float partialTicks, Entity entity) {
      super.setRotationAngles(time, moveSpeed, rotationFloat, rotationYaw, rotationPitch, partialTicks, entity);
      EntityUtilityGolem golem = (EntityUtilityGolem)entity;
      if (golem.isSitting()) {
         this.rightHand.rotateAngleZ = 0.0F;
         this.leftHand.rotateAngleZ = 0.0F;
      }
   }
}
