package com.electrifiedded.utilitymobs.turret;

import com.electrifiedded.utilitymobs.golem.EntityUtilityGolem;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class EntityBrickTurret extends EntityTurretGolem {
   public static final ResourceLocation TEXTURE = new ResourceLocation("utilitymobs:textures/models/turret/brickturret.png");

   public EntityBrickTurret(World world) {
      super(world);
      this.maxAttackTime = 35;
      this.texture = TEXTURE;
   }

   @Override
   protected Item getDropItem() {
      return Item.getItemFromBlock(Blocks.STONEBRICK);
   }

   @Override
   public void doRangedAttack(EntityLivingBase target) {
      if (!this.world.isRemote) {
         EntityArrow arrow = EntityUtilityGolem.aimedArrow(this, target, 1.6F, 12.0F);
         arrow.setDamage(1.0);
         this.targetHelper.setOwned(arrow);
         this.upgrade.applyToArrow(arrow);
         this.world.spawnEntity(arrow);
      }

      this.playLegacySound("random.bow", 1.0F, 1.0F / (this.rand.nextFloat() * 0.4F + 0.8F));
   }
}
