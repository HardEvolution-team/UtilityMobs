package com.electrifiedded.utilitymobs.client.renderer;

import com.electrifiedded.utilitymobs.golem.EntityUtilityGolem;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Generic golem renderer: model + per-entity texture (replaces the 1.7 RenderBlock/Anvil/Chest/Turret classes). */
@SideOnly(Side.CLIENT)
public class RenderGolemLiving<T extends EntityUtilityGolem> extends RenderLiving<T> {
   private final float scale;
   private final boolean walkWobble;

   public RenderGolemLiving(RenderManager manager, ModelBase model, float shadow) {
      this(manager, model, shadow, 1.0F, false);
   }

   public RenderGolemLiving(RenderManager manager, ModelBase model, float shadow, float scale, boolean walkWobble) {
      super(manager, model, shadow);
      this.scale = scale;
      this.walkWobble = walkWobble;
   }

   @Override
   protected ResourceLocation getEntityTexture(T entity) {
      return entity.getTexture();
   }

   @Override
   protected void preRenderCallback(T entity, float partialTick) {
      super.preRenderCallback(entity, partialTick);
      if (this.scale != 1.0F) {
         GlStateManager.scale(this.scale, this.scale, this.scale);
      }
   }

   /** Iron-golem style side wobble while walking (1.7 RenderLargeGolem/RenderColossalGolem rotateCorpse). */
   @Override
   protected void applyRotations(T entity, float ageInTicks, float rotationYaw, float partialTicks) {
      super.applyRotations(entity, ageInTicks, rotationYaw, partialTicks);
      if (this.walkWobble && entity.limbSwingAmount >= 0.01 && entity.getPassengers().isEmpty()) {
         float f3 = 13.0F;
         float f4 = entity.limbSwing - entity.limbSwingAmount * (1.0F - partialTicks) + 6.0F;
         float f5 = (Math.abs(f4 % f3 - f3 * 0.5F) - f3 * 0.25F) / (f3 * 0.25F);
         GlStateManager.rotate(6.5F * f5, 0.0F, 0.0F, 1.0F);
      }
   }
}
