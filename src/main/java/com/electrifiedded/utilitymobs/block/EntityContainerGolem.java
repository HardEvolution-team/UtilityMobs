package com.electrifiedded.utilitymobs.block;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;

public abstract class EntityContainerGolem extends EntityBlockGolem implements IInventory {
   private ItemStack[] contents = new ItemStack[36];

   public EntityContainerGolem(World world) {
      super(world);
   }

   @Override
   protected void entityInit() {
      super.entityInit();
      this.dw().addObject(31, (byte)0);
   }

   public void incNumUsingPlayers() {
      this.dw().updateObject(31, (byte)(this.dw().getWatchableObjectByte(31) + 1));
   }

   public void decNumUsingPlayers() {
      this.dw().updateObject(31, (byte)(this.dw().getWatchableObjectByte(31) - 1));
   }

   public boolean isOpen() {
      return this.dw().getWatchableObjectByte(31) > 0;
   }

   @Override
   public void setClosed() {
      this.dw().updateObject(31, (byte)0);
   }

   public int getSizeInventory() {
      return 27;
   }

   @Override
   public boolean isEmpty() {
      for (ItemStack s : this.contents) {
         if (s != null && !s.isEmpty()) return false;
      }
      return true;
   }

   protected ItemStack raw(int slot) {
      ItemStack s = this.contents[slot];
      return s == null || s.isEmpty() ? null : s;
   }

   /** Stack object in a slot even when its count dropped to 0. */
   protected ItemStack contentsAt(int slot) {
      ItemStack s = this.contents[slot];
      return s == null ? ItemStack.EMPTY : s;
   }

   public ItemStack getStackInSlot(int slot) {
      ItemStack s = this.raw(slot);
      return s == null ? ItemStack.EMPTY : s;
   }

   public ItemStack decrStackSize(int slot, int amount) {
      ItemStack s = this.raw(slot);
      if (s == null) return ItemStack.EMPTY;
      ItemStack out = s.splitStack(amount);
      if (s.isEmpty()) this.contents[slot] = null;
      return out;
   }

   public ItemStack removeStackFromSlot(int slot) {
      ItemStack s = this.raw(slot);
      this.contents[slot] = null;
      return s == null ? ItemStack.EMPTY : s;
   }

   public void setInventorySlotContents(int slot, ItemStack itemStack) {
      this.contents[slot] = itemStack == null || itemStack.isEmpty() ? null : itemStack;
      if (itemStack != null && itemStack.getCount() > this.getInventoryStackLimit()) {
         itemStack.setCount(this.getInventoryStackLimit());
      }
   }

   public String getInventoryName() {
      return this.hasCustomName() ? this.getCustomNameTag() : "Chest Golem";
   }

   public int getInventoryStackLimit() {
      return 64;
   }

   public boolean isUsableByPlayer(EntityPlayer player) {
      return this.canInteract(player);
   }

   public void openInv() {
      this.incNumUsingPlayers();
   }

   public void closeInv() {
      this.decNumUsingPlayers();
   }

   @Override
   public void openInventory(EntityPlayer player) {
      this.openInv();
   }

   @Override
   public void closeInventory(EntityPlayer player) {
      this.closeInv();
   }

   public boolean isItemValidForSlot(int slot, ItemStack itemStack) {
      return true;
   }

   @Override
   public int getField(int id) {
      return 0;
   }

   @Override
   public void setField(int id, int value) {
   }

   @Override
   public int getFieldCount() {
      return 0;
   }

   @Override
   public void clear() {
      java.util.Arrays.fill(this.contents, null);
   }

   public void markDirty() {
   }

   @Override
   protected void dropFewItems(boolean recentlyHit, int looting, float dropChance) {
      super.dropFewItems(recentlyHit, looting, dropChance);

      for (int i = 0; i < this.getSizeInventory(); i++) {
         if (this.contents[i] != null) {
            ItemStack split = this.contents[i].copy();

            while (this.contents[i].getCount() > 0) {
               int splitSize = this.rand.nextInt(21) + 10;
               if (splitSize > this.contents[i].getCount()) {
                  splitSize = this.contents[i].getCount();
               }

               this.contents[i].shrink(splitSize);
               ItemStack part = split.copy();
               part.setCount(splitSize);
               this.entityDropItem(part, 0.0F);
            }

            this.contents[i] = null;
         }
      }
   }

   @Override
   public boolean openGUI(EntityPlayer player) {
      if (!this.world.isRemote) {
         player.displayGUIChest(this);
      }

      return true;
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tag) {
      super.writeEntityToNBT(tag);
      NBTTagList tagList = new NBTTagList();

      for (int slot = 0; slot < this.contents.length; slot++) {
         if (this.contents[slot] != null) {
            NBTTagCompound slotTag = new NBTTagCompound();
            slotTag.setByte("Slot", (byte)slot);
            this.contents[slot].writeToNBT(slotTag);
            tagList.appendTag(slotTag);
         }
      }

      tag.setTag("Items", tagList);
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tag) {
      super.readEntityFromNBT(tag);
      NBTTagList tagList = tag.getTagList("Items", tag.getId());
      this.contents = new ItemStack[this.getSizeInventory()];

      for (int i = 0; i < tagList.tagCount(); i++) {
         NBTTagCompound slotTag = tagList.getCompoundTagAt(i);
         int slot = slotTag.getByte("Slot") & 255;
         if (slot >= 0 && slot < this.contents.length) {
            this.contents[slot] = new ItemStack(slotTag);
            if (this.contents[slot].isEmpty()) this.contents[slot] = null;
         }
      }
   }

   public void takeContentsFromNBT(NBTTagCompound tag) {
      NBTTagList tagList = tag.getTagList("Items", tag.getId());
      this.contents = new ItemStack[this.getSizeInventory()];

      for (int i = 0; i < tagList.tagCount(); i++) {
         NBTTagCompound slotTag = tagList.getCompoundTagAt(i);
         int slot = slotTag.getByte("Slot") & 255;
         if (slot >= 0 && slot < this.contents.length) {
            this.contents[slot] = new ItemStack(slotTag);
            if (this.contents[slot].isEmpty()) this.contents[slot] = null;
         }
      }

      tag.setTag("Items", new NBTTagList());
      if (tag.hasKey("CustomName")) {
         this.setCustomNameTag(tag.getString("CustomName"));
      }

      tag.removeTag("CustomName");
   }
}
