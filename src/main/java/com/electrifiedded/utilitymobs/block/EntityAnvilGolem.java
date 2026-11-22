package com.electrifiedded.utilitymobs.block;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import com.electrifiedded.utilitymobs.network.GuiHelper;

public class EntityAnvilGolem extends EntityContainerGolem {
   public static final ResourceLocation[] TEXTURES = new ResourceLocation[]{
      new ResourceLocation("utilitymobs:textures/models/block/anvilgolem_0.png"),
      new ResourceLocation("utilitymobs:textures/models/block/anvilgolem_1.png"),
      new ResourceLocation("utilitymobs:textures/models/block/anvilgolem_2.png")
   };

   public EntityAnvilGolem(World world) {
      super(world);
      this.texture = TEXTURES[0];
      this.isImmuneToFire = true;
   }

   @Override
   public ResourceLocation getTexture() {
      return TEXTURES[this.getDamage()];
   }

   @Override
   protected void entityInit() {
      super.entityInit();
      this.dw().addObject(19, (byte)0);
   }

   public int getTotalArmorValue() {
      return Math.min(20, super.getTotalArmorValue() + 16);
   }

   @Override
   protected Item getDropItem() {
      return Item.getItemFromBlock(Blocks.ANVIL);
   }

   @Override
   protected void dropFewItems(boolean recentlyHit, int looting, float dropChance) {
      if (recentlyHit) {
         this.entityDropItem(new ItemStack(this.getDropItem(), 1, this.getDamage()), 0.0F);
         if (this.rand.nextFloat() < dropChance / 4.0F) {
            this.dropItem(Items.SKULL, 1);
         }
      }
   }

   @Override
   public boolean openGUI(EntityPlayer player) {
      if (!this.world.isRemote) {
         GuiHelper.displayGUIAnvil(player, this);
      }

      return true;
   }

   public int getDamage() {
      return this.dw().getWatchableObjectByte(19);
   }

   public void setDamage(int damage) {
      this.dw().updateObject(19, (byte)damage);
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tag) {
      super.writeEntityToNBT(tag);
      tag.setByte("Damage", (byte)this.getDamage());
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tag) {
      super.readEntityFromNBT(tag);
      this.setDamage(tag.getByte("Damage"));
   }
}
