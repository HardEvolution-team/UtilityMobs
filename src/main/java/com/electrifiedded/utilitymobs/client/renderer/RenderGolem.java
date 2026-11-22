package com.electrifiedded.utilitymobs.client.renderer;

import com.electrifiedded.utilitymobs.golem.EntityUtilityGolem;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelZombie;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.layers.LayerBipedArmor;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class RenderGolem extends RenderBiped<EntityUtilityGolem> {
   public RenderGolem(RenderManager manager) {
      this(manager, new ModelBiped());
   }

   public RenderGolem(RenderManager manager, ModelBiped model) {
      super(manager, model, 0.5F);
      final boolean zombie = model instanceof ModelZombie;
      this.addLayer(new LayerBipedArmor(this) {
         @Override
         protected void initArmor() {
            if (zombie) {
               this.modelLeggings = new ModelZombie(0.5F, true);
               this.modelArmor = new ModelZombie(1.0F, true);
            } else {
               super.initArmor();
            }
         }
      });
   }

   @Override
   protected ResourceLocation getEntityTexture(EntityUtilityGolem entity) {
      return entity.getTexture();
   }
}
