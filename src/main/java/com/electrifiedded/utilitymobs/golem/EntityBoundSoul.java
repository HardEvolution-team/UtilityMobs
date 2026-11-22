package com.electrifiedded.utilitymobs.golem;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import com.electrifiedded.utilitymobs.ai.EntityAIFollowEntity;
import com.electrifiedded.utilitymobs.ai.EntityAIGolemTarget;
import com.electrifiedded.utilitymobs.ai.EntityAIWeaponAttack;

public class EntityBoundSoul extends EntityUtilityGolem {
   public static final ResourceLocation TEXTURE = new ResourceLocation("utilitymobs:textures/models/golem/boundsoul.png");

   public EntityBoundSoul(World world) {
      super(world);
      this.texture = TEXTURE;
      this.tasks.addTask(1, new EntityAIWeaponAttack(this, 1.0));
      this.tasks.addTask(2, new EntityAIFollowEntity(this, EntityPlayer.class, 1.0, 10.0F, 16.0F));
      this.tasks.addTask(3, new EntityAIWander(this, 1.0));
      this.tasks.addTask(4, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
      this.tasks.addTask(4, new EntityAILookIdle(this));
      this.targetTasks.addTask(1, new EntityAIGolemTarget(this));
   }

   @Override
   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.3);
   }

   @Override
   protected Item getDropItem() {
      return Item.getItemFromBlock(Blocks.SOUL_SAND);
   }

   @Override
   protected void dropFewItems(boolean recentlyHit, int looting, float dropChance) {
      int i = this.rand.nextInt(3);

      while (i-- > 0) {
         this.dropItem(this.getDropItem(), 1);
      }
   }

   @Override
   public boolean interact(EntityPlayer player) {
      if (!this.canInteract(player)) {
         return super.interact(player);
      } else {
         ItemStack playerHeld = com.electrifiedded.archaiclib.legacy.entity.LegacyEntityHelper.orNull(player.getHeldItemMainhand());
         if (playerHeld == null) {
            return !this.world.isRemote && !this.setEquipment(null) ? super.interact(player) : true;
         } else if (player.isSneaking()) {
            return super.interact(player);
         } else {
            if (playerHeld.getItem() instanceof ItemFood) {
               this.heal(((ItemFood)playerHeld.getItem()).getHealAmount(playerHeld));
            } else if (!this.world.isRemote) {
               ItemStack split = playerHeld.copy();
               split.setCount(1);
               this.setEquipment(split);
            }

            if (!player.capabilities.isCreativeMode) {
               playerHeld.shrink(1);
            }

            if (playerHeld.getCount() <= 0) {
               player.setHeldItem(net.minecraft.util.EnumHand.MAIN_HAND, com.electrifiedded.archaiclib.legacy.entity.LegacyEntityHelper.nn(null));
            }

            return true;
         }
      }
   }

   @Override
   public int getUsePermissions() {
      return super.getUsePermissions() | 4;
   }
}
