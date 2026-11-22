package com.electrifiedded.utilitymobs.block;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ContainerAnvilGolemSlot extends Slot {
   public final ContainerAnvilGolem anvilContainer;
   public final World world;

   public ContainerAnvilGolemSlot(ContainerAnvilGolem container, IInventory inventory, int slotIndex, int xDisplay, int yDisplay) {
      super(inventory, slotIndex, xDisplay, yDisplay);
      this.anvilContainer = container;
      this.world = container.golem.world;
   }

   public boolean isItemValid(ItemStack itemStack) {
      return false;
   }

   public boolean canTakeStack(EntityPlayer player) {
      return (player.capabilities.isCreativeMode || player.experienceLevel >= this.anvilContainer.maximumCost)
         && this.anvilContainer.maximumCost > 0
         && this.getHasStack();
   }

   @Override
   public ItemStack onTake(EntityPlayer player, ItemStack itemStack) {
      if (!player.capabilities.isCreativeMode) {
         player.addExperienceLevel(-this.anvilContainer.maximumCost);
      }

      this.anvilContainer.inputSlots.setInventorySlotContents(0, ItemStack.EMPTY);
      if (this.anvilContainer.materialCost > 0) {
         ItemStack itemstack1 = this.anvilContainer.inputSlots.getStackInSlot(1);
         if (!itemstack1.isEmpty() && itemstack1.getCount() > this.anvilContainer.materialCost) {
            itemstack1.setCount(itemstack1.getCount() - this.anvilContainer.materialCost);
            this.anvilContainer.inputSlots.setInventorySlotContents(1, itemstack1);
         } else {
            this.anvilContainer.inputSlots.setInventorySlotContents(1, ItemStack.EMPTY);
         }
      } else {
         this.anvilContainer.inputSlots.setInventorySlotContents(1, ItemStack.EMPTY);
      }

      this.anvilContainer.maximumCost = 0;
      if (!this.world.isRemote) {
         if (!player.capabilities.isCreativeMode && player.getRNG().nextFloat() < 0.12F) {
            int damage = this.anvilContainer.golem.getDamage() + 1;
            if (damage > 2) {
               this.world.playEvent(1029, new net.minecraft.util.math.BlockPos((int)Math.floor(this.anvilContainer.golem.posX), (int)Math.floor(this.anvilContainer.golem.posY), (int)Math.floor(this.anvilContainer.golem.posZ)), 0
                  );
               this.anvilContainer.golem.setDead();
            } else {
               this.world.playEvent(1030, new net.minecraft.util.math.BlockPos((int)Math.floor(this.anvilContainer.golem.posX), (int)Math.floor(this.anvilContainer.golem.posY), (int)Math.floor(this.anvilContainer.golem.posZ)), 0
                  );
               this.anvilContainer.golem.setDamage(damage);
            }
         } else {
            this.world.playEvent(1030, new net.minecraft.util.math.BlockPos((int)Math.floor(this.anvilContainer.golem.posX), (int)Math.floor(this.anvilContainer.golem.posY), (int)Math.floor(this.anvilContainer.golem.posZ)), 0
               );
         }
      }
   return itemStack;
   }
}
