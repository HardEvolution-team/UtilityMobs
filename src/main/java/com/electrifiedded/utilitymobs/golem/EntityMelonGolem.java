package com.electrifiedded.utilitymobs.golem;

import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.EntityGolem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import com.electrifiedded.utilitymobs.ai.EntityAIFollowEntity;

public class EntityMelonGolem extends EntityStackGolem {
   public static final ResourceLocation TEXTURE = new ResourceLocation("utilitymobs:textures/models/golem/melongolem.png");

   public EntityMelonGolem(World world) {
      super(world);
      this.texture = TEXTURE;
      this.tasks.addTask(1, this.sitAI);
      this.sitAI.setMutexBits(7);
      this.tasks.addTask(2, new EntityAIFollowEntity(this, EntityGolem.class, 1.0, 4.0F, 32.0F));
      this.tasks.addTask(3, new EntityAIWander(this, 1.0));
      this.tasks.addTask(4, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
      this.tasks.addTask(4, new EntityAILookIdle(this));
   }

   @Override
   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(4.0);
      this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.25);
   }

   @Override
   public IEntityLivingData onInitialSpawn(net.minecraft.world.DifficultyInstance difficulty, IEntityLivingData data) {
      data = super.onInitialSpawn(difficulty, data);
      this.setEquip(4, new ItemStack(Blocks.PUMPKIN));
      this.setDropChance(4, 0.0F);
      return data;
   }

   public void onLivingUpdate() {
      if (!this.world.isRemote && this.golemAttackTime <= 0) {
         this.golemAttackTime = 80;
         float healRange = 16.0F;

         for (EntityGolem golem : this.world.getEntitiesWithinAABB(EntityGolem.class, this.getEntityBoundingBox().grow(healRange, healRange, healRange))) {
            if (!(golem instanceof EntityMelonGolem)
               && golem.getHealth() < golem.getMaxHealth()
               && this.getDistanceSq(golem) <= healRange * healRange
               && (
                  !(golem instanceof EntityUtilityGolem)
                     || this.targetHelper.owner == ((EntityUtilityGolem)golem).targetHelper.owner
                     || !this.targetHelper.canDamagePlayer(((EntityUtilityGolem)golem).targetHelper.owner)
               )
               && this.getEntitySenses().canSee(golem)) {
               golem.heal(1.0F);
               this.world.playEvent(2005, new net.minecraft.util.math.BlockPos((int)Math.floor(golem.posX), (int)Math.floor(golem.posY + golem.getEyeHeight()), (int)Math.floor(golem.posZ)), 0
                  );
            }
         }
      }

      super.onLivingUpdate();
   }

   @Override
   protected Item getDropItem() {
      return Items.MELON;
   }

   @Override
   protected void dropFewItems(boolean recentlyHit, int looting, float dropChance) {
      int i = this.rand.nextInt(16);

      while (i-- > 0) {
         this.dropItem(this.getDropItem(), 1);
      }
   }

   @Override
   public boolean interact(EntityPlayer player) {
      if (this.canInteract(player)) {
         ItemStack playerHeld = com.electrifiedded.archaiclib.legacy.entity.LegacyEntityHelper.orNull(player.getHeldItemMainhand());
         if (player.isSneaking()) {
            this.sitAI.sit = !this.isSitting();
         } else if (playerHeld != null && playerHeld.getItem() == Items.MELON && this.getHealth() < this.getMaxHealth()) {
            if (!player.capabilities.isCreativeMode) {
               playerHeld.shrink(1);
            }

            if (playerHeld.getCount() <= 0) {
               player.setHeldItem(net.minecraft.util.EnumHand.MAIN_HAND, com.electrifiedded.archaiclib.legacy.entity.LegacyEntityHelper.nn(null));
            }

            this.heal(1.0F);
            return true;
         }
      }

      return super.interact(player);
   }

   @Override
   public int getUsePermissions() {
      return 1;
   }
}
