package com.electrifiedded.utilitymobs.block;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ContainerRepair;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class ContainerAnvilGolem extends ContainerRepair {
   public final EntityAnvilGolem golem;
   public IInventory inputSlots;
   public int materialCost;

   public ContainerAnvilGolem(InventoryPlayer inventory, EntityAnvilGolem anvil, EntityPlayer player) {
      super(inventory, anvil.world, new net.minecraft.util.math.BlockPos(anvil), player);
      this.golem = anvil;
      this.golem.openInv();
      this.inputSlots = ((Slot)this.inventorySlots.get(0)).inventory;
      Slot oldSlot = (Slot)this.inventorySlots.get(2);
      Slot newSlot = new ContainerAnvilGolemSlot(this, oldSlot.inventory, oldSlot.getSlotIndex(), oldSlot.xPos, oldSlot.yPos);
      newSlot.slotNumber = oldSlot.slotNumber;
      this.inventorySlots.set(2, newSlot);
   }

   public void onContainerClosed(EntityPlayer player) {
      super.onContainerClosed(player);
      this.golem.closeInv();
   }

   public boolean canInteractWith(EntityPlayer player) {
      return this.golem.isUsableByPlayer(player);
   }

   public void updateRepairOutput() {
      super.updateRepairOutput();
      ItemStack itemStack = this.inputSlots.getStackInSlot(0);
      if (!itemStack.isEmpty()) {
         ItemStack itemStackTmp = itemStack.copy();
         ItemStack itemStackToBeUsed = this.inputSlots.getStackInSlot(1);
         this.materialCost = 0;
         if (!itemStackToBeUsed.isEmpty() && itemStackTmp.isItemStackDamageable() && itemStackTmp.getItem().getIsRepairable(itemStack, itemStackToBeUsed)) {
            int itemDamage = Math.min(itemStackTmp.getItemDamage(), itemStackTmp.getMaxDamage() / 4);
            if (itemDamage <= 0) {
               return;
            }

            int stackSizeToBeUsed;
            for (stackSizeToBeUsed = 0; itemDamage > 0 && stackSizeToBeUsed < itemStackToBeUsed.getCount(); stackSizeToBeUsed++) {
               itemStackTmp.setItemDamage(itemStackTmp.getItemDamage() - itemDamage);
               itemDamage = Math.min(itemStackTmp.getItemDamage(), itemStackTmp.getMaxDamage() / 4);
            }

            this.materialCost = stackSizeToBeUsed;
         }
      }
   }
}
