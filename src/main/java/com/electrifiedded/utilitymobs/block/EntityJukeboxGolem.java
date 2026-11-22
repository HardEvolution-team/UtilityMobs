package com.electrifiedded.utilitymobs.block;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemRecord;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import com.electrifiedded.utilitymobs._UtilityMobs;

public class EntityJukeboxGolem extends EntityBlockGolem {
   public static final ResourceLocation TEXTURE = new ResourceLocation("utilitymobs:textures/models/block/jukeboxgolem.png");
   public String lastRecord = "";

   public EntityJukeboxGolem(World world) {
      super(world);
      this.setDropChance(0, 2.0F);
      this.texture = TEXTURE;
   }

   @Override
   protected void entityInit() {
      super.entityInit();
      this.dw().addObject(31, "");
   }

   public String getRecord() {
      return this.dw().getWatchableObjectString(31);
   }

   public void setRecord(ItemRecord record) {
      if (record == null) {
         if (!this.getRecord().equals("")) {
            this.dw().updateObject(31, "");
         }
      } else if (!this.getRecord().equals(net.minecraft.item.Item.REGISTRY.getNameForObject(record).toString())) {
         this.dw().updateObject(31, net.minecraft.item.Item.REGISTRY.getNameForObject(record).toString());
      }
   }

   @Override
   protected Item getDropItem() {
      return Item.getItemFromBlock(Blocks.JUKEBOX);
   }

   public void onLivingUpdate() {
      super.onLivingUpdate();
      if (this.world.isRemote && !this.getRecord().equals(this.lastRecord)) {
         this.lastRecord = this.getRecord();
         _UtilityMobs.proxy.playRecordGolem(this, this.lastRecord);
      }
   }

   @Override
   public boolean openGUI(EntityPlayer player) {
      if (!this.world.isRemote) {
         ItemStack heldItem = this.getEquip(0);
         if (heldItem != null) {
            if (!player.capabilities.isCreativeMode) {
               float power = 0.7F;
               double xOff = this.rand.nextFloat() * power - power * 0.5;
               double yOff = this.rand.nextFloat() * power + (1.0F - power) * 0.2 + 0.6;
               double zOff = this.rand.nextFloat() * power - power * 0.5;
               ItemStack dropItem = heldItem.copy();
               EntityItem entityItem = new EntityItem(
                  this.world, this.posX + xOff, this.posY + yOff, this.posZ + zOff, dropItem
               );
               entityItem.setPickupDelay(10);
               this.world.spawnEntity(entityItem);
            }

            this.setEquip(0, null);
            this.setRecord(null);
         } else {
            ItemStack playerHeld = com.electrifiedded.archaiclib.legacy.entity.LegacyEntityHelper.orNull(player.getHeldItemMainhand());
            if (playerHeld != null && playerHeld.getItem() instanceof ItemRecord) {
               this.setEquip(0, playerHeld.copy());
               this.getEquip(0).setCount(1);
               this.setRecord((ItemRecord)playerHeld.getItem());
               if (!player.capabilities.isCreativeMode) {
                  playerHeld.shrink(1);
               }

               if (playerHeld.getCount() <= 0) {
                  player.setHeldItem(net.minecraft.util.EnumHand.MAIN_HAND, com.electrifiedded.archaiclib.legacy.entity.LegacyEntityHelper.nn(null));
               }

               player.swingArm(net.minecraft.util.EnumHand.MAIN_HAND);
            }
         }
      }

      return true;
   }

   @Override
   public int getUsePermissions() {
      return super.getUsePermissions() | 4;
   }
}
