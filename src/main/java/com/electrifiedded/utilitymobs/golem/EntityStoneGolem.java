package com.electrifiedded.utilitymobs.golem;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import com.electrifiedded.utilitymobs.ai.EntityAIGolemTarget;
import com.electrifiedded.utilitymobs.ai.EntityAIWeaponAttack;

public class EntityStoneGolem extends EntityUtilityGolem {
   public static final ResourceLocation TEXTURE = new ResourceLocation("utilitymobs:textures/models/golem/stonegolem.png");

   public EntityStoneGolem(World world) {
      super(world);
      this.texture = TEXTURE;
      this.tasks.addTask(1, new EntityAIWeaponAttack(this, 1.0));
      this.targetTasks.addTask(1, new EntityAIGolemTarget(this));
   }

   @Override
   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(10.0);
      this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.24);
      this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(2.0);
   }

   public int getTotalArmorValue() {
      return Math.min(20, super.getTotalArmorValue() + 2);
   }

   @Override
   protected Item getDropItem() {
      return Item.getItemFromBlock(Blocks.COBBLESTONE);
   }

   @Override
   protected void dropFewItems(boolean recentlyHit, int looting, float dropChance) {
      if (this.rand.nextInt(2) == 0) {
         this.dropItem(this.getDropItem(), 1);
      }
   }
}
