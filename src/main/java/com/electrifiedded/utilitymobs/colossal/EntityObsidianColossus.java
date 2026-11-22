package com.electrifiedded.utilitymobs.colossal;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class EntityObsidianColossus extends EntityColossalGolem {
   public static final ResourceLocation TEXTURE = new ResourceLocation("utilitymobs:textures/models/colossal/obsidiancolossus.png");

   public EntityObsidianColossus(World world) {
      super(world);
      this.texture = TEXTURE;
      this.isImmuneToFire = true;
      this.tasks.addTask(3, new EntityAIWander(this, 0.8));
      this.tasks.addTask(4, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
      this.tasks.addTask(4, new EntityAILookIdle(this));
   }

   public int getTotalArmorValue() {
      return 20;
   }

   @Override
   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(500.0);
   }

   @Override
   protected Item getDropItem() {
      return Item.getItemFromBlock(Blocks.OBSIDIAN);
   }

   @Override
   protected void dropFewItems(boolean recentlyHit, int looting, float dropChance) {
      super.dropFewItems(recentlyHit, looting, dropChance);
      int i = this.rand.nextInt(3) + 1;

      while (i-- > 0) {
         this.dropItem(this.getDropItem(), 1);
      }
   }
}
