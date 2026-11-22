package com.electrifiedded.utilitymobs.golem;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IContainerListener;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class ContainerSteamGolem extends Container {
   private final EntitySteamGolem golem;
   public int lastBurnTime = 0;
   public int lastItemBurnTime = 0;

   public ContainerSteamGolem(InventoryPlayer inventory, EntitySteamGolem steamGolem) {
      this.golem = steamGolem;
      this.golem.openInv();

      for (int i = 0; i < 3; i++) {
         this.addSlotToContainer(new Slot(steamGolem, i, 62 + i * 18, 44));
      }

      for (int row = 0; row < 3; row++) {
         for (int j = 0; j < 9; j++) {
            this.addSlotToContainer(new Slot(inventory, j + row * 9 + 9, 8 + j * 18, 84 + row * 18));
         }
      }

      for (int k = 0; k < 9; k++) {
         this.addSlotToContainer(new Slot(inventory, k, 8 + k * 18, 142));
      }
   }

   @Override
   public void onContainerClosed(EntityPlayer player) {
      super.onContainerClosed(player);
      this.golem.closeInv();
   }

   @Override
   public void addListener(IContainerListener listener) {
      super.addListener(listener);
      listener.sendWindowProperty(this, 1, this.golem.burnTime);
      listener.sendWindowProperty(this, 2, this.golem.maxBurnTime);
   }

   @Override
   public void detectAndSendChanges() {
      super.detectAndSendChanges();

      for (IContainerListener listener : this.listeners) {
         if (this.lastBurnTime != this.golem.burnTime) {
            listener.sendWindowProperty(this, 1, this.golem.burnTime);
         }

         if (this.lastItemBurnTime != this.golem.maxBurnTime) {
            listener.sendWindowProperty(this, 2, this.golem.maxBurnTime);
         }
      }

      this.lastBurnTime = this.golem.burnTime;
      this.lastItemBurnTime = this.golem.maxBurnTime;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void updateProgressBar(int id, int value) {
      if (id == 1) {
         this.golem.burnTime = value;
      }

      if (id == 2) {
         this.golem.maxBurnTime = value;
      }
   }

   @Override
   public boolean canInteractWith(EntityPlayer player) {
      return this.golem.isUsableByPlayer(player);
   }

   @Override
   public ItemStack transferStackInSlot(EntityPlayer player, int slotIndex) {
      ItemStack itemStack = ItemStack.EMPTY;
      Slot slot = this.inventorySlots.get(slotIndex);
      if (slot != null && slot.getHasStack()) {
         ItemStack itemStackInSlot = slot.getStack();
         itemStack = itemStackInSlot.copy();
         if (slotIndex >= 3) {
            if (TileEntityFurnace.isItemFuel(itemStackInSlot)) {
               if (!this.mergeItemStack(itemStackInSlot, 0, 3, false)) {
                  return ItemStack.EMPTY;
               }
            } else if (slotIndex < 30) {
               if (!this.mergeItemStack(itemStackInSlot, 30, 39, false)) {
                  return ItemStack.EMPTY;
               }
            } else if (slotIndex < 39 && !this.mergeItemStack(itemStackInSlot, 3, 30, false)) {
               return ItemStack.EMPTY;
            }
         } else if (!this.mergeItemStack(itemStackInSlot, 3, 39, false)) {
            return ItemStack.EMPTY;
         }

         if (itemStackInSlot.isEmpty()) {
            slot.putStack(ItemStack.EMPTY);
         } else {
            slot.onSlotChanged();
         }

         if (itemStackInSlot.getCount() == itemStack.getCount()) {
            return ItemStack.EMPTY;
         }

         slot.onTake(player, itemStackInSlot);
      }

      return itemStack;
   }
}
