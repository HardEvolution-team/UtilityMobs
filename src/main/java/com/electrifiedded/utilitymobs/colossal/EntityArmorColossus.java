package com.electrifiedded.utilitymobs.colossal;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class EntityArmorColossus extends EntityColossalGolem {
   public static final ResourceLocation TEXTURE = new ResourceLocation("utilitymobs:textures/models/colossal/armorcolossus.png");

   public EntityArmorColossus(World world) {
      super(world);
      this.texture = TEXTURE;
      this.tasks.addTask(3, new EntityAIWander(this, 0.8));
      this.tasks.addTask(4, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
      this.tasks.addTask(4, new EntityAILookIdle(this));
   }

   @Override
   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(500.0);
      this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.2);
      this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(18.0);
   }

   @Override
   protected Item getDropItem() {
      return Items.IRON_INGOT;
   }

   @Override
   protected void dropFewItems(boolean recentlyHit, int looting, float dropChance) {
      super.dropFewItems(recentlyHit, looting, dropChance);
      int i = this.rand.nextInt(25) + 3;

      while (i-- > 0) {
         this.dropItem(this.getDropItem(), 1);
      }
   }
}
