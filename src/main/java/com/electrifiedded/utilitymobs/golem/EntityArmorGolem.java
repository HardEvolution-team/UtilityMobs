package com.electrifiedded.utilitymobs.golem;

import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import com.electrifiedded.utilitymobs.ai.EntityAIGolemTarget;
import com.electrifiedded.utilitymobs.ai.EntityAIWeaponAttack;

public class EntityArmorGolem extends EntityUtilityGolem {
   public static final ResourceLocation TEXTURE = new ResourceLocation("utilitymobs:textures/models/golem/armorgolem.png");

   public EntityArmorGolem(World world) {
      super(world);
      this.texture = TEXTURE;
      this.tasks.addTask(1, new EntityAIWeaponAttack(this, 1.0));
      this.tasks.addTask(2, new EntityAIWander(this, 1.0));
      this.tasks.addTask(3, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
      this.tasks.addTask(3, new EntityAILookIdle(this));
      this.targetTasks.addTask(1, new EntityAIGolemTarget(this));
   }

   @Override
   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(40.0);
   }

   @Override
   public IEntityLivingData onInitialSpawn(net.minecraft.world.DifficultyInstance difficulty, IEntityLivingData data) {
      data = super.onInitialSpawn(difficulty, data);
      this.setEquip(0, new ItemStack(Items.IRON_SWORD));
      this.setEquip(4, new ItemStack(Items.IRON_HELMET));
      this.setEquip(3, new ItemStack(Items.IRON_CHESTPLATE));
      this.setEquip(2, new ItemStack(Items.IRON_LEGGINGS));
      this.setEquip(1, new ItemStack(Items.IRON_BOOTS));
      int i = 5;

      while (i-- > 0) {
         this.setDropChance(i, 0.0F);
      }

      return data;
   }

   @Override
   protected Item getDropItem() {
      return Items.IRON_INGOT;
   }

   @Override
   protected void dropFewItems(boolean recentlyHit, int looting, float dropChance) {
      int i = this.rand.nextInt(3) + 3;

      while (i-- > 0) {
         this.dropItem(this.getDropItem(), 1);
      }
   }
}
