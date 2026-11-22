package com.electrifiedded.utilitymobs.turret;

import com.electrifiedded.utilitymobs.golem.EntityUtilityGolem;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class EntitySniperTurret extends EntityTurretGolem {
   public static final ResourceLocation TEXTURE = new ResourceLocation("utilitymobs:textures/models/turret/sniperturret.png");

   public EntitySniperTurret(World world) {
      super(world);
      this.maxAttackTime = 70;
      this.texture = TEXTURE;
   }

   @Override
   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(20.0);
   }

   @Override
   protected Item getDropItem() {
      return Item.getItemFromBlock(Blocks.LAPIS_BLOCK);
   }

   @Override
   public void doRangedAttack(EntityLivingBase target) {
      if (!this.world.isRemote) {
         float power = 1.6F;
         float distance = this.getDistance(target);
         if (20.0F < distance) {
            power += (distance - 20.0F) * 3.0F / 100.0F;
         }

         EntityArrow arrow = EntityUtilityGolem.aimedArrow(this, target, power, 3.0F);
         arrow.setDamage(3.0);
         this.targetHelper.setOwned(arrow);
         this.upgrade.applyToArrow(arrow);
         this.world.spawnEntity(arrow);
      }

      this.playLegacySound("random.bow", 1.0F, 1.0F / (this.rand.nextFloat() * 0.4F + 0.8F));
   }
}
