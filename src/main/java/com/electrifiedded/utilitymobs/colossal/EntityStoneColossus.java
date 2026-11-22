package com.electrifiedded.utilitymobs.colossal;

import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class EntityStoneColossus extends EntityColossalGolem {
   public static final ResourceLocation TEXTURE = new ResourceLocation("utilitymobs:textures/models/colossal/stonecolossus.png");

   public EntityStoneColossus(World world) {
      super(world);
      this.texture = TEXTURE;
   }

   public int getTotalArmorValue() {
      return Math.min(20, super.getTotalArmorValue() + 2);
   }

   @Override
   protected Item getDropItem() {
      return Item.getItemFromBlock(Blocks.COBBLESTONE);
   }

   @Override
   protected void dropFewItems(boolean recentlyHit, int looting, float dropChance) {
      super.dropFewItems(recentlyHit, looting, dropChance);
      int i = this.rand.nextInt(3) + 1;

      while (i-- > 0) {
         this.dropItem(this.getDropItem(), 1);
      }
   }
}
