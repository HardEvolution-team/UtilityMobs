package com.electrifiedded.utilitymobs.block;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ContainerDispenser;

/** 1.12: dispenser-style 3x3 container over the lantern golem inventory. */
public class ContainerLanternGolem extends ContainerDispenser {
   private final EntityLanternGolem golem;

   public ContainerLanternGolem(InventoryPlayer inventory, EntityLanternGolem lanternGolem) {
      super(inventory, lanternGolem);
      this.golem = lanternGolem;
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
