package com.electrifiedded.utilitymobs.turret;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityLargeFireball;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import com.electrifiedded.utilitymobs.EnumUpgrade;

public class EntityGhastTurret extends EntityTurretGolem {
   public static final ResourceLocation TEXTURE = new ResourceLocation("utilitymobs:textures/models/turret/ghastturret.png");

   public EntityGhastTurret(World world) {
      super(world);
      this.maxAttackTime = 100;
      this.upgrades = new EnumUpgrade[]{EnumUpgrade.FEATHER, EnumUpgrade.SLOW, EnumUpgrade.SIGHT, EnumUpgrade.POISON};
      this.texture = TEXTURE;
   }

   public int getTotalArmorValue() {
      return Math.min(20, super.getTotalArmorValue() + 8);
   }

   @Override
   protected Item getDropItem() {
      return Item.getItemFromBlock(Blocks.NETHER_BRICK);
   }

   @Override
   public void doRangedAttack(EntityLivingBase target) {
      if (!this.world.isRemote) {
         EntityLargeFireball fireball = new EntityLargeFireball(
            this.world,
            this,
            target.posX - this.posX,
            target.getEntityBoundingBox().minY + target.height / 2.0F - (this.posY + this.height / 2.0F),
            target.posZ - this.posZ
         );
         this.targetHelper.setOwned(fireball);
         this.upgrade.applyTo(fireball);
         fireball.posY = this.posY + this.height - 0.5;
         this.world.spawnEntity(fireball);
      }

      this.playLegacySound("mob.ghast.fireball", 1.0F, 1.0F / (this.rand.nextFloat() * 0.4F + 0.8F));
   }
}
