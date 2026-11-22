package com.electrifiedded.utilitymobs.block;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.world.World;
import com.electrifiedded.utilitymobs.ai.EntityAIGolemFollow;
import com.electrifiedded.utilitymobs.golem.EntityUtilityGolem;

public class EntityBlockGolem extends EntityUtilityGolem {
   public EntityAIGolemFollow aiFollow = new EntityAIGolemFollow(this, 1.0, 10.0F, 5.0F);

   public EntityBlockGolem(World world) {
      super(world);
      this.setSize(0.9375F, 0.9375F);
      this.tasks.addTask(1, this.sitAI);
      this.tasks.addTask(2, this.aiFollow);
      this.tasks.addTask(3, new EntityAIWander(this, 1.0));
      this.tasks.addTask(4, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
      this.tasks.addTask(4, new EntityAILookIdle(this));
   }


   @Override
   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(10.0);
   }

   @Override
   protected Item getDropItem() {
      return Item.getItemFromBlock(Blocks.CHEST);
   }

   @Override
   protected void dropFewItems(boolean recentlyHit, int looting, float dropChance) {
      if (recentlyHit) {
         this.dropItem(this.getDropItem(), 1);
         if (this.rand.nextFloat() < dropChance / 4.0F) {
            this.dropItem(Items.SKULL, 1);
         }
      }
   }

   @Override
   public boolean interact(EntityPlayer player) {
      if (this.canInteract(player)) {
         if (player.isSneaking()) {
            this.sitAI.sit = !this.isSitting();
            if (!this.sitAI.sit) {
               this.setClosed();
            }
         } else if (this.openGUI(player)) {
            return true;
         }
      }

      return super.interact(player);
   }

   public void setClosed() {
   }

   public boolean openGUI(EntityPlayer player) {
      return false;
   }

   @Override
   public boolean canInteract(EntityPlayer player) {
      return player.isSneaking()
         ? this.getOwnerName().isEmpty()
            || this.getOwnerName().equals(player.getName())
            || this.targetHelper.playerHasPermission(player.getName(), 3)
         : super.canInteract(player) && player.getDistanceSq(this) <= 64.0;
   }
}
