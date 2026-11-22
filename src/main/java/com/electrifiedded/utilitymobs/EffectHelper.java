package com.electrifiedded.utilitymobs;

import java.util.Random;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAITasks.EntityAITaskEntry;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.Explosion;

public abstract class EffectHelper {
   public static void clearAI(EntityLiving entity) {
      EntityAITaskEntry[] oldAI = entity.tasks.taskEntries.toArray(new EntityAITaskEntry[0]);
      int length = oldAI.length;

      for (int i = 0; i < length; i++) {
         entity.tasks.removeTask(oldAI[i].action);
      }
   }

   public static void stackEffect(EntityLivingBase entity, Potion potion, int duration, int amplifier) {
      if (entity.isPotionActive(potion)) {
         PotionEffect potionEffect = entity.getActivePotionEffect(potion);
         entity.addPotionEffect(
            new PotionEffect(potion, Math.max(duration, potionEffect.getDuration()), potionEffect.getAmplifier() + amplifier + 1)
         );
      } else {
         entity.addPotionEffect(new PotionEffect(potion, duration, amplifier));
      }
   }

   public static void stackEffect(EntityLivingBase entity, Potion potion, int duration, int amplifier, int amplifierMax) {
      if (amplifierMax < 0) {
         stackEffect(entity, potion, duration, amplifier);
      } else {
         if (entity.isPotionActive(potion)) {
            PotionEffect potionEffect = entity.getActivePotionEffect(potion);
            entity.addPotionEffect(
               new PotionEffect(
                  potion, Math.max(duration, potionEffect.getDuration()), Math.min(amplifierMax, potionEffect.getAmplifier() + amplifier + 1)
               )
            );
         } else if (amplifier >= 0) {
            entity.addPotionEffect(new PotionEffect(potion, duration, Math.min(amplifier, amplifierMax)));
         }
      }
   }

   public static void setItemGlowing(ItemStack itemStack) {
      if (itemStack.getTagCompound() == null) {
         itemStack.setTagCompound(new NBTTagCompound());
      }

      if (!itemStack.getTagCompound().hasKey("ench")) {
         itemStack.getTagCompound().setTag("ench", new NBTTagList());
      }
   }

   public static void setItemName(ItemStack itemStack, int rarityColor, String name) {
      setItemName(itemStack, "§" + Integer.toHexString(rarityColor) + name);
   }

   public static void setItemName(ItemStack itemStack, String name) {
      if (itemStack != null) {
         itemStack.setStackDisplayName(name);
      }
   }

   public static void clearItemText(ItemStack itemStack) {
      if (itemStack.getTagCompound() != null && itemStack.getTagCompound().hasKey("display")) {
         itemStack.getTagCompound().getCompoundTag("display").removeTag("Lore");
      }
   }

   public static void setItemText(ItemStack itemStack, int rarityColor, String... text) {
      clearItemText(itemStack);
      addItemText(itemStack, rarityColor, text);
   }

   public static void setItemText(ItemStack itemStack, String... text) {
      clearItemText(itemStack);
      addItemText(itemStack, text);
   }

   public static void addItemText(ItemStack itemStack, int rarityColor, String... text) {
      String color = "§" + Integer.toHexString(rarityColor);
      int i = text.length;

      while (i-- > 0) {
         text[i] = color + text[i];
      }

      addItemText(itemStack, text);
   }

   public static void addItemText(ItemStack itemStack, String... text) {
      if (itemStack.getTagCompound() == null) {
         itemStack.setTagCompound(new NBTTagCompound());
      }

      if (!itemStack.getTagCompound().hasKey("display")) {
         itemStack.getTagCompound().setTag("display", new NBTTagCompound());
      }

      NBTTagCompound displayTag = itemStack.getTagCompound().getCompoundTag("display");
      if (!displayTag.hasKey("Lore")) {
         displayTag.setTag("Lore", new NBTTagList());
      }

      NBTTagList lore = displayTag.getTagList("Lore", new NBTTagString().getId());

      for (int i = 0; i < text.length; i++) {
         lore.appendTag(new NBTTagString(text[i]));
      }
   }

   public static void enchantItem(ItemStack itemStack, Enchantment enchantment, int level) {
      if (itemStack != null) itemStack.addEnchantment(enchantment, level);
   }

   public static boolean enchantItem(ItemStack itemStack, int level) {
      return enchantItem(_UtilityMobs.random, itemStack, level);
   }

   public static boolean enchantItem(Random random, ItemStack itemStack, int level) {
      if (level > 0 && itemStack != null && itemStack.isItemEnchantable()) {
         EnchantmentHelper.addRandomEnchantment(random, itemStack, level, false);
         return true;
      } else {
         return false;
      }
   }

   public static boolean dye(ItemStack itemStack, int color) {
      try {
         ((ItemArmor)itemStack.getItem()).setColor(itemStack, color);
         return true;
      } catch (Exception var3) {
         return false;
      }
   }

   public static boolean isFireWeapon(ItemStack itemStack) {
      return itemStack == null
         ? false
         : itemStack.getItem() == Items.FLINT_AND_STEEL || itemStack.getItem() == Item.getItemFromBlock(Blocks.FIRE);
   }

   public static boolean isLavaWeapon(ItemStack itemStack) {
      return itemStack == null
         ? false
         : itemStack.getItem() == Items.LAVA_BUCKET || itemStack.getItem() == Item.getItemFromBlock(Blocks.LAVA);
   }

   /** 1.12: World.newExplosion syncs to clients itself (replaces the 1.7 MessageExplosion packet). */
   public static Explosion explode(Entity exploder, float power, boolean fire, boolean safe) {
      boolean grief = !safe && exploder.world.getGameRules().getBoolean("mobGriefing");
      return exploder.world.newExplosion(exploder, exploder.posX, exploder.posY, exploder.posZ, power, fire, grief);
   }

   public static Explosion explode(Entity exploder, float power) {
      return explode(exploder, power, false, false);
   }

   public static Explosion explodeFire(Entity exploder, float power) {
      return explode(exploder, power, true, false);
   }

   public static Explosion explodeSafe(Entity exploder, float power) {
      return explode(exploder, power, false, true);
   }

   public static Explosion explodeFireSafe(Entity exploder, float power) {
      return explode(exploder, power, true, true);
   }
}
