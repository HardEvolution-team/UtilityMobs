package com.electrifiedded.utilitymobs.block;

import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class EntityChestTrappedGolem extends EntityChestGolem {
   public static final ResourceLocation TEXTURE = new ResourceLocation("utilitymobs:textures/models/block/chesttrappedgolem.png");

   public EntityChestTrappedGolem(World world) {
      super(world);
      this.texture = TEXTURE;
      this.sitAI.setMutexBits(7);
      this.sitAI.sitAnywhere = true;
   }

   public AxisAlignedBB getCollisionBoundingBox() {
      return this.isSitting() ? this.getEntityBoundingBox() : null;
   }

   @Override
   protected Item getDropItem() {
      return Item.getItemFromBlock(Blocks.TRAPPED_CHEST);
   }

   public void snapRotationYaw() {
      this.rotationYaw %= 360.0F;
      if (this.rotationYaw < -135.0F || this.rotationYaw >= 135.0F) {
         this.rotationYaw = 180.0F;
      } else if (this.rotationYaw < -45.0F) {
         this.rotationYaw = -90.0F;
      } else if (this.rotationYaw < 45.0F) {
         this.rotationYaw = 0.0F;
      } else {
         this.rotationYaw = 90.0F;
      }
   }

   @Override
   public void setSitting(boolean sitting) {
      super.setSitting(sitting);
      if (sitting) {
         this.posX = Math.floor(this.posX) + 0.5;
         this.posY = Math.ceil(this.posY);
         this.posZ = Math.floor(this.posZ) + 0.5;
         this.snapRotationYaw();
         this.rotationPitch = 0.0F;
      }
   }

   public void move(net.minecraft.entity.MoverType type, double x, double y, double z) {
      if (!this.isSitting()) {
         super.move(type, x, y, z);
      } else {
         this.motionY = 0.0;
      }
   }
}
