package com.electrifiedded.utilitymobs.colossal;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import com.electrifiedded.utilitymobs.animapi.AnimationAPI;
import com.electrifiedded.utilitymobs.animapi.IAnimatedEntity;
import com.electrifiedded.utilitymobs.ai.EntityAIGolemTarget;
import com.electrifiedded.utilitymobs.golem.EntityUtilityGolem;

public class EntityColossalGolem extends EntityUtilityGolem implements IAnimatedEntity {
   public static final int ANIM_R_ARM_SWING = 1;
   public static final int ANIM_L_ARM_SWING = 2;
   private int animId;
   private int animTick;

   public EntityColossalGolem(World world) {
      super(world);
      this.setSize(1.8F, 3.2F);
      this.stepHeight = 1.0F;
      this.tasks.addTask(1, new AIArmAttack(this, 1));
      this.tasks.addTask(1, new AIArmAttack(this, 2));
      this.tasks.addTask(2, new net.minecraft.entity.ai.EntityAIAttackMelee(this, 1.0, false));
      this.targetTasks.addTask(1, new EntityAIGolemTarget(this));
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBox() {
      return this.getEntityBoundingBox();
   }

   @Override
   public boolean handleWaterMovement() {
      return false;
   }

   @Override
   public boolean isNotColliding() {
      return false;
   }

   @Override
   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(100.0);
      this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.15);
      this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(10.0);
      this.getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).setBaseValue(1.0);
   }

   @Override
   public void onUpdate() {
      super.onUpdate();
      if (this.animId != 0) {
         this.animTick++;
      }
   }

   public void onLivingUpdate() {
      super.onLivingUpdate();
      this.setSprinting(this.motionX * this.motionX + this.motionZ * this.motionZ > 2.5E-7);
   }

   @Override
   public boolean attackEntityAsMob(Entity entity) {
      if (this.animId == 0 && (!(this.riddenByEntity_() instanceof EntityPlayer) || entity == null)) {
         AnimationAPI.sendAnimPacket(this, this.rand.nextBoolean() ? 2 : 1);
      }

      return true;
   }

   public boolean attackEntityAsMobFinish(Entity entity) {
      this.world.setEntityState(this, (byte)4);
      this.playLegacySound("mob.irongolem.throw", 1.0F, 1.0F);
      double dX = entity.posX - this.posX;
      double dZ = entity.posZ - this.posZ;
      double dH = Math.sqrt(dX * dX + dZ * dZ);
      entity.motionX = dX / dH * 0.5 + this.motionX * 1.2;
      entity.motionY = 0.8;
      entity.motionZ = dZ / dH * 0.5 + this.motionZ * 1.2;
      if (entity instanceof EntityPlayerMP) {
         try {
            ((EntityPlayerMP)entity).connection.sendPacket(new net.minecraft.network.play.server.SPacketEntityVelocity(entity));
         } catch (Exception var9) {
            var9.printStackTrace();
         }
      }

      return super.attackEntityAsMob(entity);
   }

   public void handleStatusUpdate(byte b) {
      if (b == 4) {
         this.playLegacySound("mob.irongolem.throw", 1.0F, 1.0F);
      } else {
         super.handleStatusUpdate(b);
      }
   }

   @Override
   protected String getHurtSound() {
      return "mob.irongolem.hit";
   }

   @Override
   protected String getDeathSoundName() {
      return "mob.irongolem.death";
   }

   @Override
   protected void playStepSound(net.minecraft.util.math.BlockPos pos, Block block) {
      this.playLegacySound("mob.irongolem.walk", 1.0F, 1.0F);
   }

   @Override
   public void setAnimID(int id) {
      this.animId = id;
   }

   @Override
   public void setAnimTick(int tick) {
      this.animTick = tick;
   }

   @Override
   public int getAnimID() {
      return this.animId;
   }

   @Override
   public int getAnimTick() {
      return this.animTick;
   }

   @Override
   public boolean interact(EntityPlayer player) {
      if (this.canInteract(player) && !player.isSneaking() && !player.onGround) {
         if (this.riddenByEntity_() == null) {
            player.startRiding(this);
         } else if (!(this.riddenByEntity_() instanceof EntityPlayer)) {
            Entity rider = this.riddenByEntity_();
            rider.dismountRidingEntity();
            rider.setPosition(player.posX, player.posY, player.posZ);
         }

         return true;
      } else {
         return super.interact(player);
      }
   }

   public double getMountedYOffset() {
      return this.height;
   }

   @Override
   public void travel(float strafe, float vertical, float forward) {
      if (this.riddenByEntity_() instanceof EntityPlayer && !this.targetHelper.isValidTarget(this.riddenByEntity_())) {
         this.prevRotationYaw = this.rotationYaw = this.riddenByEntity_().rotationYaw;
         this.rotationPitch = this.riddenByEntity_().rotationPitch * 0.5F;
         this.setRotation(this.rotationYaw, this.rotationPitch);
         this.rotationYawHead = this.renderYawOffset = this.rotationYaw;
         strafe = ((EntityLivingBase)this.riddenByEntity_()).moveStrafing * 0.15F;
         forward = ((EntityLivingBase)this.riddenByEntity_()).moveForward * 0.3F;
         if (forward <= 0.0F) {
            forward *= 0.25F;
         }

         if (!this.world.isRemote) {
            this.setAIMoveSpeed((float)this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).getAttributeValue());
            super.travel(strafe, vertical, forward);
         }

         this.prevLimbSwingAmount = this.limbSwingAmount;
         double vX = this.posX - this.prevPosX;
         double vZ = this.posZ - this.prevPosZ;
         float vH = MathHelper.sqrt(vX * vX + vZ * vZ) * 4.0F;
         if (vH > 1.0F) {
            vH = 1.0F;
         }

         this.limbSwingAmount = this.limbSwingAmount + (vH - this.limbSwingAmount) * 0.4F;
         this.limbSwing = this.limbSwing + this.limbSwingAmount;
      } else {
         super.travel(strafe, vertical, forward);
      }
   }

   @Override
   protected void dropFewItems(boolean recentlyHit, int looting, float dropChance) {
      if (recentlyHit && this.rand.nextFloat() < dropChance / 4.0F) {
         this.entityDropItem(new ItemStack(Items.SKULL, 1, 4), 0.0F);
      }
   }
}
