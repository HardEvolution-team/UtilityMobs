package com.electrifiedded.utilitymobs.turret;

import java.util.UUID;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import com.electrifiedded.utilitymobs.EnumUpgrade;
import com.electrifiedded.utilitymobs.ai.EntityAIGolemTarget;
import com.electrifiedded.utilitymobs.ai.EntityAITurretAttack;
import com.electrifiedded.utilitymobs.golem.EntityUtilityGolem;

public class EntityTurretGolem extends EntityUtilityGolem {
   public static final EnumUpgrade[] upgradesAll = new EnumUpgrade[]{
      EnumUpgrade.KILLER,
      EnumUpgrade.FIRE,
      EnumUpgrade.FEATHER,
      EnumUpgrade.SLOW,
      EnumUpgrade.EGG,
      EnumUpgrade.SIGHT,
      EnumUpgrade.EXPLOSIVE,
      EnumUpgrade.POISON,
      EnumUpgrade.FIRE_EXPLOSIVE
   };
   private static final UUID sightBoostUUID = UUID.fromString("70A27B59-9566-4402-BC1F-2EE2A276D836");
   private static final AttributeModifier sightBoost = new AttributeModifier(sightBoostUUID, "Ender pearl upgrade", 10.0, 0).setSaved(false);
   public EnumUpgrade[] upgrades = new EnumUpgrade[]{
      EnumUpgrade.KILLER,
      EnumUpgrade.FIRE,
      EnumUpgrade.FEATHER,
      EnumUpgrade.SLOW,
      EnumUpgrade.EGG,
      EnumUpgrade.SIGHT,
      EnumUpgrade.EXPLOSIVE,
      EnumUpgrade.POISON,
      EnumUpgrade.FIRE_EXPLOSIVE
   };
   public EntityAIGolemTarget targetAI = new EntityAIGolemTarget(this);
   public EnumUpgrade upgrade;
   public int maxAttackTime = 60;

   public EntityTurretGolem(World world) {
      super(world);
      this.setDropChance(0, 2.0F);
      this.sinks = 1;
      this.tasks.addTask(1, new EntityAITurretAttack(this));
      this.tasks.addTask(2, new EntityAILookIdle(this));
      this.targetTasks.addTask(1, this.targetAI);
      this.updateTurretStats();
   }

   @Override
   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(10.0);
      this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.0);
      this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(0.0);
   }

   public void move(net.minecraft.entity.MoverType type, double x, double y, double z) {
      if (this.getEquip(0) != null && this.getEquip(0).getItem() == Items.FEATHER) {
         super.move(type, x, y, z);
      } else {
         super.move(type, 0.0, y, 0.0);
      }
   }

   public double getYOffset() {
      return super.getYOffset() - this.height / 4.0;
   }

   @Override
   protected Item getDropItem() {
      return Item.getItemFromBlock(Blocks.DISPENSER);
   }

   @Override
   protected void dropFewItems(boolean recentlyHit, int looting, float dropChance) {
      if (this.rand.nextFloat() < dropChance / 2.0F + 0.3F) {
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
            if (this.getEquip(0) != null) {
               player.setHeldItem(net.minecraft.util.EnumHand.MAIN_HAND, com.electrifiedded.archaiclib.legacy.entity.LegacyEntityHelper.nn(this.getEquip(0)));
               this.setEquip(0, null);
               player.swingArm(net.minecraft.util.EnumHand.MAIN_HAND);
               return true;
            }
         } else {
            if (EnumUpgrade.getUpgrade(this.upgrades, playerHeld) != EnumUpgrade.DEFAULT) {
               player.swingArm(net.minecraft.util.EnumHand.MAIN_HAND);
               ItemStack heldItem = this.getEquip(0);
               if (heldItem != null && playerHeld == heldItem) {
                  this.playLegacySound("note.bass", 1.0F, 1.0F / (this.rand.nextFloat() * 0.4F + 0.8F));
                  return true;
               }

               if (!this.world.isRemote) {
                  this.setEquip(0, playerHeld.copy());
                  this.getEquip(0).setCount(1);
               }

               if (!player.capabilities.isCreativeMode) {
                  playerHeld.shrink(1);
               }

               if (playerHeld.getCount() <= 0) {
                  player.setHeldItem(net.minecraft.util.EnumHand.MAIN_HAND, com.electrifiedded.archaiclib.legacy.entity.LegacyEntityHelper.nn(heldItem));
               } else if (!this.world.isRemote && heldItem != null && !player.capabilities.isCreativeMode) {
                  this.entityDropItem(heldItem, 0.0F);
               }

               this.playLegacySound("note.pling", 1.0F, 1.0F / (this.rand.nextFloat() * 0.4F + 0.8F));
               this.spawnExplosionParticle();
               return true;
            }

            if (EnumUpgrade.getUpgrade(upgradesAll, playerHeld) != EnumUpgrade.DEFAULT) {
               this.playLegacySound("note.bass", 1.0F, 1.0F / (this.rand.nextFloat() * 0.4F + 0.8F));
               player.swingArm(net.minecraft.util.EnumHand.MAIN_HAND);
               return true;
            }
         }

         return super.interact(player);
      }
   }

   @Override
   public int getUsePermissions() {
      return super.getUsePermissions() | 4;
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tag) {
      super.readEntityFromNBT(tag);
      this.updateTurretStats();
   }

   public void setEquip(int index, ItemStack itemStack) {
      super.setEquip(index, itemStack);
      if (index == 0) {
         this.updateTurretStats();
      }
   }

   public void updateTurretStats() {
      IAttributeInstance range = this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE);
      range.removeModifier(sightBoost);
      this.upgrade = EnumUpgrade.getUpgrade(this.upgrades, this.getEquip(0));
      if (this.upgrade == EnumUpgrade.SIGHT) {
         range.applyModifier(sightBoost);
      }
   }

   @Override
   public void doRangedAttack(EntityLivingBase target) {
      if (!this.world.isRemote) {
         EntityArrow arrow = EntityUtilityGolem.aimedArrow(this, target, 1.6F, 12.0F);
         this.targetHelper.setOwned(arrow);
         this.upgrade.applyToArrow(arrow);
         this.world.spawnEntity(arrow);
      }

      this.playLegacySound("random.bow", 1.0F, 1.0F / (this.rand.nextFloat() * 0.4F + 0.8F));
   }
}
