package com.electrifiedded.utilitymobs.golem;

import com.electrifiedded.archaiclib.legacy.entity.LegacyArrows;
import com.electrifiedded.archaiclib.legacy.entity.LegacyDataWatcher;
import com.electrifiedded.archaiclib.legacy.entity.LegacyEquipment;
import com.electrifiedded.archaiclib.legacy.sound.LegacySounds;
import com.electrifiedded.archaiclib.legacy.world.LegacyParticles;
import com.electrifiedded.utilitymobs.EffectHelper;
import com.electrifiedded.utilitymobs.EnumUpgrade;
import com.electrifiedded.utilitymobs.TargetHelper;
import com.electrifiedded.utilitymobs.ai.EntityAIGolemSit;
import com.electrifiedded.utilitymobs.colossal.EntityColossalGolem;
import java.util.List;
import java.util.UUID;
import net.minecraft.block.material.Material;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.monster.EntityGolem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntitySnowball;
import net.minecraft.init.Blocks;
import net.minecraft.init.Enchantments;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.scoreboard.Team;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public abstract class EntityUtilityGolem extends EntityGolem implements IEntityOwnable {
   public ResourceLocation texture = null;
   public TargetHelper targetHelper = TargetHelper.getTargetHelper(null);
   public EntityAIGolemSit sitAI = new EntityAIGolemSit(this);
   public int golemAttackTime = 0;
   public byte sinks = -1;

   public EntityUtilityGolem(World world) {
      super(world);
      if (this.getNavigator() instanceof PathNavigateGround) {
         ((PathNavigateGround)this.getNavigator()).setCanSwim(true);
      }
      this.tasks.addTask(0, new EntityAISwimming(this));
      this.targetTasks.addTask(0, new EntityAIHurtByTarget(this, false));
   }

   // ---- 1.7 compat helpers ----
   public LegacyDataWatcher dw() {
      return LegacyDataWatcher.of(this);
   }

   /** 1.7 equipment slot (0 held, 1 boots .. 4 helmet); null when empty. */
   public ItemStack getEquip(int slot) {
      return LegacyEquipment.get(this, slot);
   }

   public void setEquip(int slot, ItemStack stack) {
      LegacyEquipment.set(this, slot, stack);
   }

   public void setDropChance(int slot, float chance) {
      LegacyEquipment.setDropChance(this, slot, chance);
   }

   public void playLegacySound(String name, float volume, float pitch) {
      if (name == null) return;
      SoundEvent e = LegacySounds.get(name);
      if (e != null) this.playSound(e, volume, pitch);
   }

   public void particle(String name, double x, double y, double z, double vx, double vy, double vz) {
      LegacyParticles.spawn(this.world, name, x, y, z, vx, vy, vz);
   }

   public Entity riddenByEntity_() {
      return this.getPassengers().isEmpty() ? null : this.getPassengers().get(0);
   }

   /** 1.7 EntityArrow(world, shooter, target, velocity, inaccuracy) aimed constructor. */
   public static EntityArrow aimedArrow(EntityLivingBase shooter, EntityLivingBase target, float velocity, float inaccuracy) {
      return LegacyArrows.aimed(shooter, target, velocity, inaccuracy);
   }

   public static int legacySlotOf(ItemStack stack) {
      return LegacyEquipment.armorPosition(stack);
   }

   @Override
   protected void entityInit() {
      super.entityInit();
      this.dw().addObject(17, "");
      this.dw().addObject(20, (byte)0);
      this.dw().addObject(21, (byte)1);
   }

   public void setFishingRod(boolean rod) {
      this.dw().updateObject(21, (byte)(rod ? 1 : 0));
   }

   public boolean getFishingRod() {
      return this.dw().getWatchableObjectByte(21) == 1;
   }

   @Override
   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getAttributeMap().registerAttribute(SharedMonsterAttributes.ATTACK_DAMAGE);
      this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(16.0);
      this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(20.0);
      this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.28);
      this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(1.0);
   }

   public ResourceLocation getTexture() {
      return this.texture;
   }

   @Override
   public void onUpdate() {
      String owner = this.getOwnerName();
      if (this.targetHelper.destroyed() || !owner.equals(this.targetHelper.owner)) {
         this.targetHelper = TargetHelper.getTargetHelper(owner);
      }

      this.golemAttackTime = Math.max(this.golemAttackTime - 1, 0);
      super.onUpdate();
   }

   /** Item the renderer shows in hand (1.7: a stick while the rod line is out). */
   public ItemStack getRenderHeldItem() {
      ItemStack held = this.getEquip(0);
      return held != null && !this.getFishingRod() && this.world.isRemote ? new ItemStack(Items.STICK) : held;
   }

   @Override
   public boolean attackEntityAsMob(Entity entity) {
      float attackDamage = (float)this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue();
      int knockback = 0;
      if (entity instanceof EntityLivingBase) {
         attackDamage += EnchantmentHelper.getModifierForCreature(this.getHeldItemMainhand(), ((EntityLivingBase)entity).getCreatureAttribute());
         knockback += EnchantmentHelper.getKnockbackModifier(this);
      }

      boolean hit = entity.attackEntityFrom(DamageSource.causeMobDamage(this), attackDamage);
      if (hit) {
         this.hitEffects(entity);
         if (knockback > 0) {
            entity.addVelocity(
               -MathHelper.sin(this.rotationYaw * (float) Math.PI / 180.0F) * knockback * 0.5F,
               0.1,
               MathHelper.cos(this.rotationYaw * (float) Math.PI / 180.0F) * knockback * 0.5F
            );
            this.motionX *= 0.6;
            this.motionZ *= 0.6;
         }

         int fireAspect = EnchantmentHelper.getFireAspectModifier(this);
         ItemStack held = this.getEquip(0);
         if (held != null) {
            if (EffectHelper.isFireWeapon(held)) {
               fireAspect += 2;
            } else if (EffectHelper.isLavaWeapon(held)) {
               if (!entity.isImmuneToFire()) {
                  entity.attackEntityFrom(DamageSource.LAVA, 4.0F);
                  fireAspect += 4;
               }
            } else if (held.getItem() == Item.getItemFromBlock(Blocks.TNT)) {
               EffectHelper.explode(this, 3.0F);
               this.setEquip(0, null);
               this.setDead();
            }
         }

         if (fireAspect > 0) {
            entity.setFire(fireAspect << 2);
         }

         if (entity instanceof EntityLivingBase) {
            EnchantmentHelper.applyThornEnchantments((EntityLivingBase)entity, this);
         }

         EnchantmentHelper.applyArthropodEnchantments(this, entity);
      }

      return hit;
   }

   public void hitEffects(Entity entity) {
   }

   protected String getLivingSound() {
      return null;
   }

   protected String getHurtSound() {
      return null;
   }

   protected String getDeathSoundName() {
      return null;
   }

   @Override
   protected SoundEvent getAmbientSound() {
      String s = this.getLivingSound();
      return s == null ? null : LegacySounds.get(s);
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      String s = this.getHurtSound();
      return s == null ? null : LegacySounds.get(s);
   }

   @Override
   protected SoundEvent getDeathSound() {
      String s = this.getDeathSoundName();
      return s == null ? null : LegacySounds.get(s);
   }

   @Override
   protected boolean canTriggerWalking() {
      return true;
   }

   protected Item getDropItem() {
      return Item.getItemFromBlock(Blocks.PUMPKIN);
   }

   @Override
   protected void dropFewItems(boolean recentlyHit, int looting) {
      this.dropFewItems(recentlyHit, looting, 0.0F);
   }

   protected void dropFewItems(boolean recentlyHit, int looting, float dropChance) {
      if (recentlyHit) {
         this.dropItem(this.getDropItem(), 1);
      }
   }

   /** Drop the equipment (1.7 dropEquipment). */
   protected void dropLegacyEquipment() {
      for (int slot = 0; slot < 5; slot++) {
         ItemStack s = this.getEquip(slot);
         if (s != null) {
            this.entityDropItem(s, 0.0F);
            this.setEquip(slot, null);
         }
      }
   }

   @Override
   public boolean processInteract(EntityPlayer player, EnumHand hand) {
      if (hand != EnumHand.MAIN_HAND) {
         return false;
      }
      return this.interact(player);
   }

   /** 1.7 interact(EntityPlayer); subclasses override this. */
   public boolean interact(EntityPlayer player) {
      if (!this.canInteract(player)) {
         return false;
      } else {
         ItemStack playerHeld = player.getHeldItemMainhand();
         if (player.isSneaking() && !playerHeld.isEmpty() && playerHeld.getItem() instanceof ItemShears) {
            if (!this.world.isRemote) {
               float health = this.getHealth();
               float maxHealth = this.getMaxHealth();
               this.dropFewItems(true, 0, health * health / maxHealth / maxHealth);
               this.dropLegacyEquipment();
            }

            this.playLegacySound("step.stone", 1.0F, 1.0F / (this.rand.nextFloat() * 0.4F + 0.8F));
            this.spawnExplosionParticle();
            player.swingArm(EnumHand.MAIN_HAND);
            this.setDead();
            return true;
         } else if (!(this instanceof EntityLargeGolem) && !(this instanceof EntityColossalGolem)) {
            double mountRange = 7.0;
            List<EntityColossalGolem> list = this.world
               .getEntitiesWithinAABB(
                  EntityColossalGolem.class,
                  new AxisAlignedBB(
                     this.posX - mountRange,
                     this.posY - mountRange,
                     this.posZ - mountRange,
                     this.posX + mountRange,
                     this.posY + mountRange,
                     this.posZ + mountRange
                  )
               );
            for (EntityColossalGolem golem : list) {
               if (golem.getPassengers().isEmpty() && golem.getLeashed() && golem.getLeashHolder() == player) {
                  this.startRiding(golem);
                  return true;
               }
            }
         }

         return false;
      }
   }

   public boolean canInteract(EntityPlayer player) {
      ItemStack held = player.getHeldItemMainhand();
      return player.isSneaking() && !held.isEmpty() && held.getItem() instanceof ItemShears
         ? this.targetHelper.playerHasPermission(player.getName(), this.getUsePermissions() | 4)
         : this.isEntityAlive() && this.targetHelper.playerHasPermission(player.getName(), this.getUsePermissions());
   }

   public int getUsePermissions() {
      return 3;
   }

   public boolean setEquipment(ItemStack itemStack) {
      if (itemStack == null) {
         for (int slot = 0; slot < 5; slot++) {
            if (this.getEquip(slot) != null) {
               return this.setEquipment(slot, itemStack);
            }
         }

         return false;
      } else {
         return this.setEquipment(legacySlotOf(itemStack), itemStack);
      }
   }

   public boolean setEquipment(int slot, ItemStack itemStack) {
      if (!this.world.isRemote && this.getEquip(slot) != null) {
         this.entityDropItem(this.getEquip(slot), 0.0F);
      }

      this.setEquip(slot, itemStack);
      this.setDropChance(slot, 2.0F);
      return true;
   }

   public void doRangedAttack(EntityLivingBase target) {
      ItemStack held = this.getEquip(0);
      if (held != null) {
         if (held.getItem() instanceof ItemBow) {
            EntityArrow arrow = aimedArrow(this, target, 1.6F, 12.0F);
            this.targetHelper.setOwned(arrow);
            EnumUpgrade.DEFAULT.applyToArrow(arrow);
            this.playLegacySound("random.bow", 1.0F, 1.0F / (this.rand.nextFloat() * 0.4F + 0.8F));
            int power = EnchantmentHelper.getEnchantmentLevel(Enchantments.POWER, held);
            int punch = EnchantmentHelper.getEnchantmentLevel(Enchantments.PUNCH, held);
            if (power > 0) {
               arrow.setDamage(arrow.getDamage() + power * 0.5 + 0.5);
            }

            if (punch > 0) {
               arrow.setKnockbackStrength(punch);
            }

            if (EnchantmentHelper.getEnchantmentLevel(Enchantments.FLAME, held) > 0) {
               arrow.setFire(100);
            }

            this.world.spawnEntity(arrow);
         } else {
            EntitySnowball snowball = new EntitySnowball(this.world, this);
            this.targetHelper.setOwned(snowball);
            EnumUpgrade.DEFAULT.applyTo(snowball);
            double motionX = target.posX - this.posX;
            double motionY = target.posY + target.getEyeHeight() - 1.1 - snowball.posY;
            double motionZ = target.posZ - this.posZ;
            float velocity = (float)Math.sqrt(motionX * motionX + motionZ * motionZ) * 0.2F;
            snowball.shoot(motionX, motionY + velocity, motionZ, 1.6F, 12.0F);
            this.playLegacySound("random.bow", 1.0F, 1.0F / (this.rand.nextFloat() * 0.4F + 0.8F));
            this.world.spawnEntity(snowball);
         }
      }
   }

   @Override
   public boolean attackEntityFrom(DamageSource damageSource, float damage) {
      if (this.isEntityInvulnerable(damageSource)) {
         return false;
      } else {
         this.sitAI.sit = false;
         return super.attackEntityFrom(damageSource, damage);
      }
   }

   @Override
   public EntityPlayer getOwner() {
      String name = this.getOwnerName();
      return name.isEmpty() ? null : this.world.getPlayerEntityByName(name);
   }

   @Override
   public UUID getOwnerId() {
      EntityPlayer p = this.getOwner();
      return p == null ? null : p.getUniqueID();
   }

   public String getOwnerName() {
      return this.dw().getWatchableObjectString(17);
   }

   public void setOwner(String username) {
      if (username == null) username = "";
      if (!this.getOwnerName().equals(username)) {
         this.dw().updateObject(17, username);
         this.targetHelper = TargetHelper.getTargetHelper(username.isEmpty() ? null : username);
      }
   }

   @Override
   public Team getTeam() {
      EntityLivingBase owner = this.getOwner();
      return owner != null ? owner.getTeam() : super.getTeam();
   }

   @Override
   public boolean isOnSameTeam(Entity entity) {
      EntityLivingBase owner = this.getOwner();
      if (entity == owner) {
         return true;
      } else if (owner != null) {
         return owner.isOnSameTeam(entity);
      } else {
         return entity instanceof EntityUtilityGolem ? ((IEntityOwnable)entity).getOwner() == null : super.isOnSameTeam(entity);
      }
   }

   public boolean isSitting() {
      return this.dw().getWatchableObjectByte(20) == 1;
   }

   public void setSitting(boolean sitting) {
      this.dw().updateObject(20, (byte)(sitting ? 1 : 0));
   }

   @Override
   public boolean canBreatheUnderwater() {
      return true;
   }

   @Override
   public boolean handleWaterMovement() {
      if (this.sinks < 0) {
         return super.handleWaterMovement();
      } else {
         if (this.world.handleMaterialAcceleration(this.getEntityBoundingBox().grow(0.0, -0.4, 0.0).shrink(0.001), Material.WATER, this)) {
            if (this.sinks < 1) {
               float speed = (float)Math.sqrt(
                     this.motionX * this.motionX * 0.2 + this.motionY * this.motionY + this.motionZ * this.motionZ * 0.2
                  )
                  * 0.2F;
               if (speed > 1.0F) {
                  speed = 1.0F;
               }

               this.playLegacySound("liquid.splash", speed, 1.0F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.4F);
               float y = (float)Math.floor(this.getEntityBoundingBox().minY);
               float i = this.width * 20.0F + 1.0F;

               while (i-- > 0.0F) {
                  float x = (this.rand.nextFloat() * 2.0F - 1.0F) * this.width;
                  float z = (this.rand.nextFloat() * 2.0F - 1.0F) * this.width;
                  this.particle("bubble", this.posX + x, y + 1.0F, this.posZ + z, this.motionX, this.motionY - this.rand.nextFloat() * 0.2F, this.motionZ);
                  x = (this.rand.nextFloat() * 2.0F - 1.0F) * this.width;
                  z = (this.rand.nextFloat() * 2.0F - 1.0F) * this.width;
                  this.particle("splash", this.posX + x, y + 1.0F, this.posZ + z, this.motionX, this.motionY, this.motionZ);
               }
            }

            this.fallDistance = 0.0F;
            this.sinks = 1;
            this.extinguish();
         } else {
            this.sinks = 0;
         }

         return false;
      }
   }

   @Override
   public boolean isNotColliding() {
      return this.sinks < 0 ? super.isNotColliding() : false;
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tag) {
      super.writeEntityToNBT(tag);
      tag.setBoolean("Sitting", this.isSitting());
      tag.setString("Owner", this.getOwnerName());
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tag) {
      super.readEntityFromNBT(tag);
      this.sitAI.sit = tag.getBoolean("Sitting");
      this.setSitting(this.sitAI.sit);
      String name = null;
      if (tag.hasKey("Owner")) {
         name = tag.getString("Owner");
      } else if (tag.hasKey("owner")) {
         name = tag.getString("owner");
      }

      this.setOwner(name);
   }

   public boolean canAttack(Entity target) {
      double range = this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).getAttributeValue();
      return target != this
         && this.targetHelper.isValidTarget(target)
         && this.getEntitySenses().canSee(target)
         && range * range >= this.getDistanceSq(target.posX, target.getEntityBoundingBox().minY, target.posZ);
   }
}
