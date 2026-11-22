package com.electrifiedded.utilitymobs.turret;

import com.electrifiedded.utilitymobs.golem.EntityUtilityGolem;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import com.electrifiedded.utilitymobs.EnumUpgrade;

public class EntityVolleyTurret extends EntityTurretGolem {
   public static final ResourceLocation TEXTURE = new ResourceLocation("utilitymobs:textures/models/turret/volleyturret.png");

   public EntityVolleyTurret(World world) {
      super(world);
      this.maxAttackTime = 80;
      this.texture = TEXTURE;
   }

   @Override
   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(20.0);
   }

   public int getTotalArmorValue() {
      return Math.min(20, super.getTotalArmorValue() + 6);
   }

   @Override
   protected Item getDropItem() {
      return Item.getItemFromBlock(Blocks.EMERALD_BLOCK);
   }

   @Override
   public void doRangedAttack(EntityLivingBase target) {
      if (!this.world.isRemote) {
         float power = 1.6F;
         float distance = this.getDistance(target);
         if (20.0F < distance) {
            power += (distance - 20.0F) * 3.0F / 100.0F;
         }

         int i = 6;

         while (i-- > 0) {
            EntityArrow arrow = EntityUtilityGolem.aimedArrow(this, target, power, 16.0F);
            arrow.setDamage(1.5);
            this.targetHelper.setOwned(arrow);
            this.upgrade.applyToArrow(arrow);
            EnumUpgrade.MULTISHOT.applyToArrow(arrow);
            this.world.spawnEntity(arrow);
         }
      }

      this.playLegacySound("random.bow", 1.0F, 1.0F / (this.rand.nextFloat() * 0.4F + 0.8F));
   }
}
