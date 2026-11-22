package com.electrifiedded.utilitymobs.block;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.InventoryEnderChest;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class EntityChestEnderGolem extends EntityChestGolem {
   public static final ResourceLocation TEXTURE = new ResourceLocation("utilitymobs:textures/models/block/chestendergolem.png");

   public EntityChestEnderGolem(World world) {
      super(world);
      this.texture = TEXTURE;
   }

   public int getTotalArmorValue() {
      return 20;
   }

   public void onLivingUpdate() {
      if (this.world.isRemote && this.rand.nextInt(4) == 0) {
         int i = 3;

         while (i-- > 0) {
            int xOff = this.rand.nextInt(2) * 2 - 1;
            int zOff = this.rand.nextInt(2) * 2 - 1;
            double vX = this.rand.nextFloat() * 1.0F * xOff;
            double vY = (this.rand.nextFloat() - 0.5) * 0.125;
            double vZ = this.rand.nextFloat() * 1.0F * zOff;
            this.particle(
                  "portal", this.posX + 0.25 * xOff, this.posY + this.rand.nextFloat(), this.posZ + 0.25 * zOff, vX, vY, vZ
               );
         }
      }

      super.onLivingUpdate();
   }

   @Override
   protected Item getDropItem() {
      return Item.getItemFromBlock(Blocks.OBSIDIAN);
   }

   @Override
   protected void dropFewItems(boolean recentlyHit, int looting, float dropChance) {
      super.dropFewItems(recentlyHit, looting, dropChance);
      int i = 7;

      while (i-- > 0) {
         this.dropItem(this.getDropItem(), 1);
      }
   }

   @Override
   public boolean openGUI(EntityPlayer player) {
      if (!this.world.isRemote) {
         InventoryEnderChest inventory = player.getInventoryEnderChest();
         if (inventory != null) {
            inventory.setChestTileEntity(new TileEntityEnderChestProxy(this));
            player.displayGUIChest(inventory);
         }
      }

      return true;
   }
}
