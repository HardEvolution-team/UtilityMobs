package com.electrifiedded.utilitymobs.turret;

import com.electrifiedded.utilitymobs.golem.EntityUtilityGolem;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import com.electrifiedded.utilitymobs.EnumUpgrade;

public class EntityKillerTurret extends EntityTurretGolem {
   public static final ResourceLocation TEXTURE = new ResourceLocation("utilitymobs:textures/models/turret/killerturret.png");

   public EntityKillerTurret(World world) {
      super(world);
      this.texture = TEXTURE;
   }

   public int getTotalArmorValue() {
      return Math.min(20, super.getTotalArmorValue() + 18);
   }

   @Override
   protected Item getDropItem() {
      return Item.getItemFromBlock(Blocks.DIAMOND_BLOCK);
   }

   @Override
   public void doRangedAttack(EntityLivingBase target) {
      if (!this.world.isRemote) {
         double range = this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).getAttributeValue();
         List<Entity> entityList = this.world.getEntitiesWithinAABBExcludingEntity(this, this.getEntityBoundingBox().grow(range * 1.5, range * 1.5, range * 1.5));
         EntityArrow arrow = null;

         for (Entity entity : entityList) {
            if (this.canAttack(entity)) {
               arrow = EntityUtilityGolem.aimedArrow(this, (EntityLivingBase)entity, 1.6F, 12.0F);
               arrow.setDamage(3.0);
               this.targetHelper.setOwned(arrow);
               this.upgrade.applyToArrow(arrow);
               EnumUpgrade.MULTISHOT.applyToArrow(arrow);
               this.world.spawnEntity(arrow);
            }
         }
      }

      this.playLegacySound("random.bow", 1.0F, 1.0F / (this.rand.nextFloat() * 0.4F + 0.8F));
   }
}
