package com.electrifiedded.utilitymobs.turret;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntitySmallFireball;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import com.electrifiedded.utilitymobs.EnumUpgrade;

public class EntityFireballTurret extends EntityTurretGolem {
   public static final ResourceLocation TEXTURE = new ResourceLocation("utilitymobs:textures/models/turret/fireballturret.png");

   public EntityFireballTurret(World world) {
      super(world);
      this.upgrades = new EnumUpgrade[]{
         EnumUpgrade.FEATHER, EnumUpgrade.SLOW, EnumUpgrade.SIGHT, EnumUpgrade.EXPLOSIVE, EnumUpgrade.POISON, EnumUpgrade.FIRE_EXPLOSIVE
      };
      this.texture = TEXTURE;
   }

   @Override
   protected Item getDropItem() {
      return Item.getItemFromBlock(Blocks.NETHERRACK);
   }

   @Override
   public void doRangedAttack(EntityLivingBase target) {
      if (!this.world.isRemote) {
         EntitySmallFireball fireball = new EntitySmallFireball(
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
