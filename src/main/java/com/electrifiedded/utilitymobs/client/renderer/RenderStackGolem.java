package com.electrifiedded.utilitymobs.client.renderer;

import com.electrifiedded.utilitymobs.client.model.ModelStackGolem;
import com.electrifiedded.utilitymobs.golem.EntityUtilityGolem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Snow-golem shaped golems; the helmet block is drawn as the head (1.12 LayerSnowmanHead style). */
@SideOnly(Side.CLIENT)
public class RenderStackGolem extends RenderLiving<EntityUtilityGolem> {
   public RenderStackGolem(RenderManager manager) {
      super(manager, new ModelStackGolem(), 0.5F);
      this.addLayer(new LayerRenderer<EntityUtilityGolem>() {
         @Override
         public void doRenderLayer(EntityUtilityGolem entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
            ItemStack helmet = entity.getEquip(4);
            if (helmet != null && helmet.getItem() instanceof ItemBlock && !entity.isInvisible()) {
               GlStateManager.pushMatrix();
               ((ModelStackGolem)RenderStackGolem.this.getMainModel()).head.postRender(0.0625F);
               GlStateManager.translate(0.0F, -0.34375F, 0.0F);
               GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
               GlStateManager.scale(0.625F, -0.625F, -0.625F);
               Minecraft.getMinecraft().getItemRenderer().renderItem(entity, helmet, ItemCameraTransforms.TransformType.HEAD);
               GlStateManager.popMatrix();
            }
         }

         @Override
         public boolean shouldCombineTextures() {
            return true;
         }
      });
   }

   @Override
   protected ResourceLocation getEntityTexture(EntityUtilityGolem entity) {
      return entity.getTexture();
   }
}
