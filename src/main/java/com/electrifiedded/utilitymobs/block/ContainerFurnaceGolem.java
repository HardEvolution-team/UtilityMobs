package com.electrifiedded.utilitymobs.block;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ContainerFurnace;

/** 1.12: vanilla furnace container over the golem inventory (fields 0-3 = burn/itemBurn/cook/totalCook). */
public class ContainerFurnaceGolem extends ContainerFurnace {
   private final EntityFurnaceGolem golem;

   public ContainerFurnaceGolem(InventoryPlayer inventory, EntityFurnaceGolem furnace) {
      super(inventory, furnace);
      this.golem = furnace;
      this.golem.openInv();
   }

   @Override
   public void onContainerClosed(EntityPlayer player) {
      super.onContainerClosed(player);
      this.golem.closeInv();
   }

   @Override
   public boolean canInteractWith(EntityPlayer player) {
      return this.golem.isUsableByPlayer(player);
   }
}
