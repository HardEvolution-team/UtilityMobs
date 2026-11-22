package com.electrifiedded.utilitymobs.golem;

import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import com.electrifiedded.utilitymobs.ai.EntityAIFollowEntity;
import com.electrifiedded.utilitymobs.ai.EntityAIGolemTarget;
import com.electrifiedded.utilitymobs.ai.EntityAIWeaponAttack;

public class EntityScarecrow extends EntityUtilityGolem {
   public static final ResourceLocation TEXTURE = new ResourceLocation("utilitymobs:textures/models/golem/scarecrow.png");

   public EntityScarecrow(World world) {
      super(world);
      this.texture = TEXTURE;
      this.tasks.addTask(1, new EntityAIWeaponAttack(this, 1.0));
      this.tasks.addTask(2, new EntityAIFollowEntity(this, EntityPlayer.class, 1.0, 4.0F, 16.0F));
      this.tasks.addTask(3, new EntityAIWander(this, 1.0));
      this.tasks.addTask(4, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
      this.tasks.addTask(4, new EntityAILookIdle(this));
      this.targetTasks.addTask(1, new EntityAIGolemTarget(this));
   }

   @Override
   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.25);
   }

   @Override
   public IEntityLivingData onInitialSpawn(net.minecraft.world.DifficultyInstance difficulty, IEntityLivingData data) {
      data = super.onInitialSpawn(difficulty, data);
      this.setEquip(4, new ItemStack(Blocks.PUMPKIN));
      this.setDropChance(4, 0.0F);
      return data;
   }

   @Override
   protected boolean canTriggerWalking() {
      return false;
   }

   @Override
   protected Item getDropItem() {
      return Item.getItemFromBlock(Blocks.WOOL);
   }

   @Override
   protected void dropFewItems(boolean recentlyHit, int looting, float dropChance) {
      int i = this.rand.nextInt(3);

      while (i-- > 0) {
         this.dropItem(Item.getItemFromBlock(Blocks.OAK_FENCE), 1);
      }

      if (this.rand.nextInt(2) == 0) {
         this.dropItem(this.getDropItem(), 1);
      }
   }

   @Override
   public boolean interact(EntityPlayer player) {
      if (!this.canInteract(player)) {
         return super.interact(player);
      } else {
         ItemStack playerHeld = com.electrifiedded.archaiclib.legacy.entity.LegacyEntityHelper.orNull(player.getHeldItemMainhand());
         if (playerHeld == null && this.getEquip(0) == null) {
            return super.interact(player);
         } else {
            if (playerHeld == null) {
               this.setEquipment(0, null);
            } else {
               if (player.isSneaking()) {
                  return super.interact(player);
               }

               ItemStack heldItem = this.getEquip(0);
               if (!this.world.isRemote) {
                  ItemStack split = playerHeld.copy();
                  split.setCount(1);
                  this.setEquipment(0, split);
               }

               if (!player.capabilities.isCreativeMode) {
                  playerHeld.shrink(1);
               }

               if (playerHeld.getCount() <= 0) {
                  player.setHeldItem(net.minecraft.util.EnumHand.MAIN_HAND, com.electrifiedded.archaiclib.legacy.entity.LegacyEntityHelper.nn(null));
               }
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
