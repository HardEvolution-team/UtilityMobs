package com.electrifiedded.utilitymobs.block;

import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class EntityChestGolem extends EntityContainerGolem {
   public static final ResourceLocation TEXTURE = new ResourceLocation("utilitymobs:textures/models/block/chestgolem.png");
   public float prevLidAngle;
   public float lidAngle;

   public EntityChestGolem(World world) {
      super(world);
      this.setSize(0.875F, 0.875F);
      this.texture = TEXTURE;
   }

   @Override
   public void onUpdate() {
      this.prevLidAngle = this.lidAngle;
      if (this.isOpen()) {
         if (this.lidAngle < 1.0F) {
            if (this.lidAngle == 0.0F) {
               this.playLegacySound("random.chestopen", 0.5F, this.world.rand.nextFloat() * 0.1F + 0.9F);
            }

            this.lidAngle = Math.min(1.0F, this.lidAngle + 0.1F);
         }
      } else if (this.lidAngle > 0.0F) {
         this.lidAngle = Math.max(0.0F, this.lidAngle - 0.1F);
         if (this.lidAngle < 0.5F && this.prevLidAngle >= 0.5F) {
            this.playLegacySound("random.chestclosed", 0.5F, this.world.rand.nextFloat() * 0.1F + 0.9F);
         }
      }

      super.onUpdate();
   }

   @Override
   public int getUsePermissions() {
      return super.getUsePermissions() | 4;
   }
}
