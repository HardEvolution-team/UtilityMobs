package com.electrifiedded.utilitymobs.client.model;

import com.electrifiedded.utilitymobs.golem.EntityUtilityGolem;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.ModelZombie;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Thin-limbed zombie-pose biped (scarecrow). */
@SideOnly(Side.CLIENT)
public class ModelSkeletonGolem extends ModelZombie {
   public ModelSkeletonGolem() {
      this(0.0F);
   }

   public ModelSkeletonGolem(float f) {
      super(f, true);
      this.bipedRightArm = new ModelRenderer(this, 40, 16);
      this.bipedRightArm.addBox(-1.0F, -2.0F, -1.0F, 2, 12, 2, f);
      this.bipedRightArm.setRotationPoint(-5.0F, 2.0F, 0.0F);
      this.bipedLeftArm = new ModelRenderer(this, 40, 16);
      this.bipedLeftArm.mirror = true;
      this.bipedLeftArm.addBox(-1.0F, -2.0F, -1.0F, 2, 12, 2, f);
      this.bipedLeftArm.setRotationPoint(5.0F, 2.0F, 0.0F);
      this.bipedRightLeg = new ModelRenderer(this, 0, 16);
      this.bipedRightLeg.addBox(-1.0F, 0.0F, -1.0F, 2, 12, 2, f);
      this.bipedRightLeg.setRotationPoint(-2.0F, 12.0F, 0.0F);
      this.bipedLeftLeg = new ModelRenderer(this, 0, 16);
      this.bipedLeftLeg.mirror = true;
      this.bipedLeftLeg.addBox(-1.0F, 0.0F, -1.0F, 2, 12, 2, f);
      this.bipedLeftLeg.setRotationPoint(2.0F, 12.0F, 0.0F);
   }

   @Override
   public void setLivingAnimations(EntityLivingBase entity, float time, float moveSpeed, float partialTicks) {
      ItemStack held = entity instanceof EntityUtilityGolem ? ((EntityUtilityGolem)entity).getEquip(0) : null;
      this.rightArmPose = held != null && held.getItem() instanceof ItemBow ? ArmPose.BOW_AND_ARROW : ArmPose.EMPTY;
      super.setLivingAnimations(entity, time, moveSpeed, partialTicks);
   }
}
