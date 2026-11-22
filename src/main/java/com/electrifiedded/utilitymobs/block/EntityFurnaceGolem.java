package com.electrifiedded.utilitymobs.block;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import com.electrifiedded.utilitymobs.network.GuiHelper;

public class EntityFurnaceGolem extends EntityContainerGolem {
   public static final ResourceLocation[] TEXTURES = new ResourceLocation[]{
      new ResourceLocation("utilitymobs:textures/models/block/furnacegolem.png"),
      new ResourceLocation("utilitymobs:textures/models/block/furnacegolem_fire.png")
   };
   public int burnTime = 0;
   public int itemBurnTime = 0;
   public int cookTime = 0;

   public EntityFurnaceGolem(World world) {
      super(world);
      this.texture = TEXTURES[0];
      this.isImmuneToFire = true;
   }

   public int getTotalArmorValue() {
      return Math.min(20, super.getTotalArmorValue() + 2);
   }

   @Override
   protected void entityInit() {
      super.entityInit();
      this.dw().addObject(30, (byte)0);
   }

   public boolean isBurning() {
      return this.getBurningState();
   }

   public boolean getBurningState() {
      return this.dw().getWatchableObjectByte(30) == 1;
   }

   public void setBurningState(boolean state) {
      this.dw().updateObject(30, Byte.valueOf((byte)(state ? 1 : 0)));
   }

   @Override
   public boolean isItemValidForSlot(int slot, ItemStack itemStack) {
      return slot == 2 ? false : (slot == 1 ? TileEntityFurnace.isItemFuel(itemStack) : true);
   }

   @Override
   public int getField(int id) {
      switch (id) {
         case 0: return this.burnTime;
         case 1: return this.itemBurnTime;
         case 2: return this.cookTime;
         case 3: return 200;
         default: return 0;
      }
   }

   @Override
   public void setField(int id, int value) {
      switch (id) {
         case 0: this.burnTime = value; break;
         case 1: this.itemBurnTime = value; break;
         case 2: this.cookTime = value; break;
      }
   }

   @Override
   public int getFieldCount() {
      return 4;
   }

   @Override
   public int getSizeInventory() {
      return 3;
   }

   @Override
   public String getInventoryName() {
      return this.hasCustomName() ? this.getCustomNameTag() : "Furnace Golem";
   }

   @Override
   protected Item getDropItem() {
      return Item.getItemFromBlock(Blocks.FURNACE);
   }

   @Override
   public boolean openGUI(EntityPlayer player) {
      if (!this.world.isRemote) {
         GuiHelper.displayGUIFurnace(player, this);
      }

      return true;
   }

   @Override
   public int getUsePermissions() {
      return super.getUsePermissions() | 4;
   }

   @Override
   public void onUpdate() {
      super.onUpdate();
      if (this.world.isRemote) {
         this.texture = this.getBurningState() ? TEXTURES[1] : TEXTURES[0];
      }
   }

   public void onLivingUpdate() {
      if (this.burnTime > 0) {
         this.burnTime--;
      }

      if (!this.world.isRemote) {
         if (this.burnTime == 0 && this.canSmelt()) {
            this.itemBurnTime = this.burnTime = TileEntityFurnace.getItemBurnTime(this.getStackInSlot(1));
            if (this.burnTime > 0 && this.raw(1) != null) {
               this.raw(1).shrink(1);
               if (this.getStackInSlot(1).getCount() == 0) {
                  ItemStack fuel = this.contentsAt(1);
                  this.setInventorySlotContents(1, fuel.getItem().getContainerItem(fuel));
               }
            }
         }

         if (this.getBurningState() && this.canSmelt()) {
            this.cookTime++;
            if (this.cookTime == 200) {
               this.cookTime = 0;
               this.smeltItem();
            }
         } else {
            this.cookTime = 0;
         }

         boolean burnState = this.burnTime > 0;
         if (this.getBurningState() != burnState) {
            this.setBurningState(burnState);
         }
      }

      super.onLivingUpdate();
   }

   public boolean canSmelt() {
      if (this.raw(0) == null) {
         return false;
      } else {
         ItemStack itemStack = FurnaceRecipes.instance().getSmeltingResult(this.raw(0));
         if (itemStack.isEmpty()) {
            return false;
         } else if (this.raw(2) == null) {
            return true;
         } else if (!this.raw(2).isItemEqual(itemStack)) {
            return false;
         } else {
            int result = this.raw(2).getCount() + itemStack.getCount();
            return result <= this.getInventoryStackLimit() && result <= itemStack.getMaxStackSize();
         }
      }
   }

   public void smeltItem() {
      if (this.canSmelt()) {
         ItemStack itemStack = FurnaceRecipes.instance().getSmeltingResult(this.raw(0));
         if (this.raw(2) == null) {
            this.setInventorySlotContents(2, itemStack.copy());
         } else if (this.raw(2).isItemEqual(itemStack)) {
            ItemStack var10000 = this.raw(2);
            var10000.setCount(var10000.getCount() + itemStack.getCount());
         }

         this.raw(0).shrink(1);
         if (this.raw(0).getCount() <= 0) {
            this.setInventorySlotContents(0, null);
         }
      }
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tag) {
      super.writeEntityToNBT(tag);
      tag.setShort("BurnTime", (short)this.burnTime);
      tag.setShort("CookTime", (short)this.cookTime);
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tag) {
      super.readEntityFromNBT(tag);
      this.burnTime = tag.getShort("BurnTime");
      this.cookTime = tag.getShort("CookTime");
      this.itemBurnTime = TileEntityFurnace.getItemBurnTime(this.getStackInSlot(1));
   }

   @Override
   public void takeContentsFromNBT(NBTTagCompound tag) {
      super.takeContentsFromNBT(tag);
      this.burnTime = tag.getShort("BurnTime");
      this.cookTime = tag.getShort("CookTime");
      this.itemBurnTime = TileEntityFurnace.getItemBurnTime(this.getStackInSlot(1));
      tag.setShort("BurnTime", (short)0);
      tag.setShort("CookTime", (short)0);
   }
}
