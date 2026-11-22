package com.electrifiedded.utilitymobs.golem;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import com.electrifiedded.utilitymobs.ai.EntityAIGolemTarget;
import com.electrifiedded.utilitymobs.ai.EntityAIWeaponAttack;
import com.electrifiedded.utilitymobs.network.GuiHelper;

public class EntitySteamGolem extends EntityLargeGolem implements IInventory {
   public static final ResourceLocation[] TEXTURES = new ResourceLocation[]{
      new ResourceLocation("utilitymobs:textures/models/golem/steamgolem.png"), new ResourceLocation("utilitymobs:textures/models/golem/steamgolem_fire.png")
   };
   public int burnTime = 0;
   public int maxBurnTime = 0;
   private ItemStack[] contents = new ItemStack[3];

   public EntitySteamGolem(World world) {
      super(world);
      this.texture = TEXTURES[0];
      this.tasks.addTask(1, this.sitAI);
      this.sitAI.setMutexBits(7);
      this.sitAI.sitAnywhere = true;
      this.tasks.addTask(2, new EntityAIWeaponAttack(this, 1.0));
      this.tasks.addTask(3, new EntityAIWander(this, 0.6));
      this.targetTasks.addTask(1, new EntityAIGolemTarget(this));
   }

   @Override
   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(40.0);
      this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.25);
      this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(7.0);
   }

   public int getTotalArmorValue() {
      return Math.min(20, super.getTotalArmorValue() + 2);
   }

   @Override
   protected void entityInit() {
      super.entityInit();
      this.dw().addObject(30, (byte)0);
   }

   public boolean getBurningState() {
      return this.dw().getWatchableObjectByte(30) == 1;
   }

   public void setBurningState(boolean state) {
      this.dw().updateObject(30, Byte.valueOf((byte)(state ? 1 : 0)));
   }

   @Override
   protected Item getDropItem() {
      return Item.getItemFromBlock(Blocks.FURNACE);
   }

   @Override
   protected void dropFewItems(boolean recentlyHit, int looting, float dropChance) {
      if (this.rand.nextInt(2) == 0) {
         this.dropItem(this.getDropItem(), 1);
      }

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

   public boolean isItemValidForSlot(int slot, ItemStack itemStack) {
      return TileEntityFurnace.isItemFuel(itemStack);
   }

   public int getSizeInventory() {
      return 3;
   }

   public String getInventoryName() {
      return this.hasCustomName() ? this.getCustomNameTag() : "Furnace Golem";
   }

   @Override
   public boolean interact(EntityPlayer player) {
      return this.canInteract(player) && !player.isSneaking() && this.openGUI(player) ? true : super.interact(player);
   }

   public boolean openGUI(EntityPlayer player) {
      if (!this.world.isRemote) {
         GuiHelper.displayGUICustom(player, this);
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

   @Override
   public void onLivingUpdate() {
      if (this.burnTime > 0) {
         this.burnTime--;
      }

      if (!this.world.isRemote) {
         if (this.raw(1) == null || TileEntityFurnace.getItemBurnTime(this.getStackInSlot(1)) <= 0) {
            ItemStack current = this.raw(1);

            for (int slot = 0; slot < this.contents.length; slot++) {
               if (slot != 1 && this.raw(slot) != null && TileEntityFurnace.getItemBurnTime(this.getStackInSlot(slot)) > 0) {
                  this.setInventorySlotContents(1, this.raw(slot));
                  this.setInventorySlotContents(slot, current);
                  break;
               }
            }
         }

         if (this.burnTime == 0) {
            this.maxBurnTime = this.burnTime = TileEntityFurnace.getItemBurnTime(this.getStackInSlot(1));
            ItemStack fuel = this.raw(1);
            if (this.burnTime > 0 && fuel != null) {
               fuel.shrink(1);
               if (fuel.isEmpty()) {
                  this.setInventorySlotContents(1, fuel.getItem().getContainerItem(fuel));
               }
            }
         }

         boolean burnState = this.burnTime > 0;
         if (this.getBurningState() != burnState) {
            this.setBurningState(burnState);
         }

         this.sitAI.sit = !burnState;
      }

      super.onLivingUpdate();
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
      tag.setShort("BurnTime", (short)this.burnTime);
      tag.setShort("MaxBurnTime", (short)this.maxBurnTime);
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
         }
      }

      this.burnTime = tag.getShort("BurnTime");
      this.maxBurnTime = tag.getShort("MaxBurnTime");
   }

   @SideOnly(Side.CLIENT)
   public int getBurnTimeRemainingScaled(int max) {
      if (this.maxBurnTime == 0) {
         this.maxBurnTime = 200;
      }

      return this.burnTime * max / this.maxBurnTime;
   }

   protected ItemStack raw(int slot) {
      ItemStack s = this.contents[slot];
      return s == null || s.isEmpty() ? null : s;
   }

   @Override
   public boolean isEmpty() {
      for (int i = 0; i < this.contents.length; i++) {
         if (this.raw(i) != null) return false;
      }
      return true;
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

   public int getInventoryStackLimit() {
      return 64;
   }

   public void markDirty() {
   }

   public boolean isUsableByPlayer(EntityPlayer player) {
      return this.canInteract(player);
   }

   public void openInv() {
   }

   public void closeInv() {
   }

   @Override
   public void openInventory(EntityPlayer player) {
   }

   @Override
   public void closeInventory(EntityPlayer player) {
   }

   @Override
   public int getField(int id) {
      return id == 0 ? this.burnTime : id == 1 ? this.maxBurnTime : 0;
   }

   @Override
   public void setField(int id, int value) {
      if (id == 0) this.burnTime = value;
      else if (id == 1) this.maxBurnTime = value;
   }

   @Override
   public int getFieldCount() {
      return 2;
   }

   @Override
   public void clear() {
      java.util.Arrays.fill(this.contents, null);
   }
}
