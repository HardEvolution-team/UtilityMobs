package com.electrifiedded.utilitymobs.block;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ContainerWorkbench;
import net.minecraft.util.math.BlockPos;

public class ContainerWorkbenchGolem extends ContainerWorkbench {
   public final EntityContainerGolem golem;

   public ContainerWorkbenchGolem(InventoryPlayer inventory, EntityContainerGolem workbench) {
      super(inventory, workbench.world, new BlockPos(workbench));
      this.golem = workbench;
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
