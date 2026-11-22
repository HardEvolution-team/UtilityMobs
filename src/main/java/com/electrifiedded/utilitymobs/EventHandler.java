package com.electrifiedded.utilitymobs;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class EventHandler {
   private static final int SKULL_RARITY = Properties.getInt("_general", "skull_rarity");
   private static final int CREEPER_RARITY = Properties.getInt("_general", "creeper_head_rarity");

   public EventHandler() {
      MinecraftForge.EVENT_BUS.register(this);
   }

   private static void drop(LivingDropsEvent event, ItemStack stack) {
      EntityLivingBase e = event.getEntityLiving();
      EntityItem drop = new EntityItem(e.world, e.posX, e.posY, e.posZ, stack);
      drop.setPickupDelay(10);
      event.getDrops().add(drop);
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public void onLivingDrops(LivingDropsEvent event) {
      EntityLivingBase e = event.getEntityLiving();
      if (e == null || e.world.isRemote || !event.isRecentlyHit()) {
         return;
      }
      // 1.12: plain skeletons are their own class (wither skeletons are not EntitySkeleton)
      if (SKULL_RARITY > 0 && e instanceof EntitySkeleton) {
         int rarity = SKULL_RARITY - event.getLootingLevel();
         if (rarity <= 0 || e.getRNG().nextInt(rarity) == 0) {
            drop(event, new ItemStack(Items.SKULL));
         }
      } else if (CREEPER_RARITY > 0 && e instanceof EntityCreeper) {
         int rarity = CREEPER_RARITY - event.getLootingLevel();
         if (((EntityCreeper)e).getPowered()) {
            rarity >>= 1;
         }

         if (rarity <= 0 || e.getRNG().nextInt(rarity) == 0) {
            drop(event, new ItemStack(Items.SKULL, 1, 4));
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.NORMAL)
   public void onLivingAttack(LivingAttackEvent event) {
      if (event.getSource() != null) {
         Entity attacker = event.getSource().getImmediateSource();
         EntityLivingBase target = event.getEntityLiving();
         if (attacker instanceof EntityArrow || attacker instanceof IProjectile || attacker instanceof EntityFireball) {
            if (TargetHelper.hasOwner(attacker)) {
               TargetHelper targetHelper = TargetHelper.getOwnerTargetHelper(attacker);
               if (!targetHelper.isValidTarget(target)) {
                  event.setCanceled(true);
                  return;
               }
            }

            if (EnumUpgrade.MULTISHOT.isApplied(attacker)) {
               target.hurtResistantTime = 0;
            }

            if (EnumUpgrade.POISON.isApplied(attacker)) {
               EffectHelper.stackEffect(target, MobEffects.POISON, 60, 0, 1);
            }

            if (EnumUpgrade.SLOW.isApplied(attacker)) {
               EffectHelper.stackEffect(target, MobEffects.SLOWNESS, 60, 0, 4);
            }

            if (EnumUpgrade.EXPLOSIVE.isApplied(attacker)) {
               EffectHelper.explodeSafe(attacker, 1.0F);
            }

            if (EnumUpgrade.FIRE_EXPLOSIVE.isApplied(attacker)) {
               EffectHelper.explodeFireSafe(attacker, 1.0F);
            }

            if (EnumUpgrade.EGG.isApplied(attacker)
               && !target.world.isRemote
               && attacker instanceof EntityArrow
               && !(target instanceof EntityPlayer)
               && target.isNonBoss()
               && target.getHealth() < ((EntityArrow)attacker).getDamage() * 2.0) {
               EntityChicken chicken = new EntityChicken(target.world);
               chicken.setLocationAndAngles(target.posX, target.posY, target.posZ, target.rotationYaw, target.rotationPitch);
               target.world.spawnEntity(chicken);
               target.setDead();
            }
         }
      }
   }
}
