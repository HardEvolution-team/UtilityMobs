package com.electrifiedded.utilitymobs.block;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntityEnderChest;

public class TileEntityEnderChestProxy extends TileEntityEnderChest {
   EntityContainerGolem golem;

   public TileEntityEnderChestProxy(EntityContainerGolem chest) {
      this.golem = chest;
   }

   @Override
   public void update() {
   }

   @Override
   public void openChest() {
      this.golem.openInv();
   }

   @Override
   public void closeChest() {
      this.golem.closeInv();
   }

   @Override
   public boolean canBeUsed(EntityPlayer player) {
      return this.golem.isUsableByPlayer(player);
   }
}
