package com.electrifiedded.utilitymobs.turret;

import com.electrifiedded.utilitymobs.golem.EntityUtilityGolem;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import com.electrifiedded.utilitymobs.EnumUpgrade;

public class EntityShotgunTurret extends EntityTurretGolem {
   public static final ResourceLocation TEXTURE = new ResourceLocation("utilitymobs:textures/models/turret/shotgunturret.png");

   public EntityShotgunTurret(World world) {
      super(world);
      this.texture = TEXTURE;
   }

   public int getTotalArmorValue() {
      return Math.min(20, super.getTotalArmorValue() + 12);
   }

   @Override
   protected Item getDropItem() {
      return Item.getItemFromBlock(Blocks.IRON_BLOCK);
   }

   @Override
   public void doRangedAttack(EntityLivingBase target) {
      if (!this.world.isRemote) {
         int i = 6;

         while (i-- > 0) {
            EntityArrow arrow = EntityUtilityGolem.aimedArrow(this, target, 1.6F, 16.0F);
            arrow.setDamage(1.0);
            this.targetHelper.setOwned(arrow);
            this.upgrade.applyToArrow(arrow);
            EnumUpgrade.MULTISHOT.applyToArrow(arrow);
            this.world.spawnEntity(arrow);
         }
      }

      this.playLegacySound("random.bow", 1.0F, 1.0F / (this.rand.nextFloat() * 0.4F + 0.8F));
   }
}
