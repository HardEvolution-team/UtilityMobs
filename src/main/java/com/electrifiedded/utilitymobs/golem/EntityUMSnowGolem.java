package com.electrifiedded.utilitymobs.golem;

import net.minecraft.util.math.BlockPos;

import net.minecraft.block.material.Material;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import com.electrifiedded.utilitymobs.ai.EntityAIGolemTarget;
import com.electrifiedded.utilitymobs.ai.EntityAIWeaponAttack;

public class EntityUMSnowGolem extends EntityStackGolem {
   public static final ResourceLocation TEXTURE = new ResourceLocation("textures/entity/snowman.png");

   public EntityUMSnowGolem(World world) {
      super(world);
      this.texture = TEXTURE;
      this.tasks.addTask(1, new EntityAIWeaponAttack(this, 1.0));
      this.tasks.addTask(2, new EntityAIWander(this, 1.0));
      this.tasks.addTask(3, new EntityAIWatchClosest(this, EntityPlayer.class, 6.0F));
      this.tasks.addTask(4, new EntityAILookIdle(this));
      this.targetTasks.addTask(1, new EntityAIGolemTarget(this));
   }

   @Override
   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(4.0);
      this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.2);
   }

   @Override
   public IEntityLivingData onInitialSpawn(net.minecraft.world.DifficultyInstance difficulty, IEntityLivingData data) {
      data = super.onInitialSpawn(difficulty, data);
      this.setEquip(4, new ItemStack(Blocks.PUMPKIN));
      this.setDropChance(4, 0.0F);
      this.setEquip(0, new ItemStack(Items.SNOWBALL));
      this.setDropChance(0, 0.0F);
      return data;
   }

   public void onLivingUpdate() {
      super.onLivingUpdate();
      int blockX = MathHelper.floor(this.posX);
      int blockY = MathHelper.floor(this.posY);
      int blockZ = MathHelper.floor(this.posZ);
      if (this.isWet()) {
         this.attackEntityFrom(DamageSource.DROWN, 1.0F);
      }

      if (this.world.getBiome(new BlockPos(blockX, blockY, blockZ)).getTemperature(new BlockPos(blockX, blockY, blockZ)) > 1.0F) {
         this.attackEntityFrom(DamageSource.ON_FIRE, 1.0F);
      }

      for (int l = 0; l < 4; l++) {
         blockX = MathHelper.floor(this.posX + (l % 2 * 2 - 1) * 0.25F);
         blockY = MathHelper.floor(this.posY);
         blockZ = MathHelper.floor(this.posZ + (l / 2 % 2 * 2 - 1) * 0.25F);
         if (this.world.isAirBlock(new BlockPos(blockX, blockY, blockZ))
            && this.world.getBiome(new BlockPos(blockX, blockY, blockZ)).getTemperature(new BlockPos(blockX, blockY, blockZ)) < 0.8F
            && Blocks.SNOW_LAYER.canPlaceBlockAt(this.world, new BlockPos(blockX, blockY, blockZ))) {
            this.world.setBlockState(new BlockPos(blockX, blockY, blockZ), Blocks.SNOW_LAYER.getDefaultState());
         }
      }
   }

   @Override
   protected Item getDropItem() {
      return Items.SNOWBALL;
   }

   @Override
   protected void dropFewItems(boolean recentlyHit, int looting, float dropChance) {
      int i = this.rand.nextInt(16);

      while (i-- > 0) {
         this.dropItem(this.getDropItem(), 1);
      }
   }
}
