package com.electrifiedded.utilitymobs;

import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public enum EnumUpgrade {
   DEFAULT("default", null),
   MULTISHOT("multishot", null),
   KILLER("killer", Items.DIAMOND),
   FIRE("fire", Items.IRON_INGOT),
   FEATHER("feather", Items.FEATHER),
   SLOW("slow", Items.SLIME_BALL),
   EGG("egg", Items.EGG),
   SIGHT("sight", Items.ENDER_PEARL),
   EXPLOSIVE("explosive", Items.GUNPOWDER),
   POISON("poison", Items.SPIDER_EYE),
   FIRE_EXPLOSIVE("fire_explosive", Items.FIRE_CHARGE);

   public final String upgradeName;
   public final Item upgradeItem;

   public static EnumUpgrade getUpgrade(EnumUpgrade[] upgrades, ItemStack upgradeStack) {
      if (upgradeStack != null) {
         Item upgradeItem = upgradeStack.getItem();

         for (EnumUpgrade upgrade : upgrades) {
            if (upgrade.upgradeItem == upgradeItem) {
               return upgrade;
            }
         }
      }

      return DEFAULT;
   }

   public static EnumUpgrade getUpgrade(ItemStack upgradeStack) {
      return getUpgrade(values(), upgradeStack);
   }

   private EnumUpgrade(String id, Item upgrade) {
      this.upgradeName = id;
      this.upgradeItem = upgrade;
   }

   public void applyToArrow(EntityArrow arrow) {
      switch (this) {
         case EXPLOSIVE:
            arrow.setDamage(arrow.getDamage() - 1.0);
            break;
         case FIRE:
            arrow.setDamage(arrow.getDamage() - 1.0);
            arrow.setFire(100);
            break;
         case FIRE_EXPLOSIVE:
            arrow.setDamage(arrow.getDamage() - 2.0);
            arrow.setFire(100);
            break;
         case KILLER:
            arrow.setDamage(arrow.getDamage() * 1.5 + 1.0);
      }

      if (arrow.getDamage() <= 0.0) {
         arrow.setDamage(Double.MIN_VALUE);
      }

      this.applyTo(arrow);
   }

   public void applyTo(Entity entity) {
      entity.getEntityData().setBoolean("UM|" + this.upgradeName, true);
   }

   public boolean isApplied(Entity entity) {
      return entity.getEntityData().getBoolean("UM|" + this.upgradeName);
   }
}
