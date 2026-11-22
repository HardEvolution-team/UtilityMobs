package com.electrifiedded.utilitymobs.turret;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntitySnowball;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import com.electrifiedded.utilitymobs.EnumUpgrade;

public class EntitySnowTurret extends EntityTurretGolem {
   public static final ResourceLocation TEXTURE = new ResourceLocation("utilitymobs:textures/models/turret/snowturret.png");

   public EntitySnowTurret(World world) {
      super(world);
      this.maxAttackTime = 20;
      this.upgrades = new EnumUpgrade[]{EnumUpgrade.FEATHER, EnumUpgrade.SLOW, EnumUpgrade.SIGHT, EnumUpgrade.POISON};
      this.texture = TEXTURE;
   }

   @Override
   protected Item getDropItem() {
      return Item.getItemFromBlock(Blocks.SNOW);
   }

   @Override
   public void doRangedAttack(EntityLivingBase target) {
      if (!this.world.isRemote) {
         EntitySnowball snowball = new EntitySnowball(this.world, this);
         this.targetHelper.setOwned(snowball);
         this.upgrade.applyTo(snowball);
         double dX = target.posX - this.posX;
         double dY = target.posY + target.getEyeHeight() - 1.1 - snowball.posY;
         double dZ = target.posZ - this.posZ;
         double v = Math.sqrt(dX * dX + dZ * dZ) * 0.2;
         snowball.shoot(dX, dY + v, dZ, 1.6F, 12.0F);
         this.world.spawnEntity(snowball);
      }

      this.playLegacySound("random.bow", 1.0F, 1.0F / (this.rand.nextFloat() * 0.4F + 0.8F));
   }
}
