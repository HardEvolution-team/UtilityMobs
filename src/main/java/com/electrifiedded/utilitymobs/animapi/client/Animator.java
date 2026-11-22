package com.electrifiedded.utilitymobs.animapi.client;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import java.util.HashMap;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.util.math.MathHelper;
import com.electrifiedded.utilitymobs.animapi.AnimationAPI;
import com.electrifiedded.utilitymobs.animapi.IAnimatedEntity;

@SideOnly(Side.CLIENT)
public class Animator {
   private int tempTick = 0;
   private int prevTempTick;
   private boolean correctAnim = false;
   private ModelBase mainModel;
   private IAnimatedEntity animEntity;
   private HashMap<ModelRenderer, Transform> transformMap;
   private HashMap<ModelRenderer, Transform> prevTransformMap;
   public static final float PI = (float) Math.PI;

   public Animator(ModelBase model) {
      this.mainModel = model;
      this.transformMap = new HashMap<>();
      this.prevTransformMap = new HashMap<>();
   }

   public IAnimatedEntity getEntity() {
      return this.animEntity;
   }

   public void update(IAnimatedEntity entity) {
      this.tempTick = this.prevTempTick = 0;
      this.correctAnim = false;
      this.animEntity = entity;
      this.transformMap.clear();
      this.prevTransformMap.clear();

      for (int i = 0; i < this.mainModel.boxList.size(); i++) {
         ModelRenderer box = (ModelRenderer)this.mainModel.boxList.get(i);
         box.rotateAngleX = 0.0F;
         box.rotateAngleY = 0.0F;
         box.rotateAngleZ = 0.0F;
      }
   }

   public boolean setAnim(int animID) {
      this.tempTick = this.prevTempTick = 0;
      this.correctAnim = this.animEntity.getAnimID() == animID;
      return this.correctAnim;
   }

   public void startPhase(int duration) {
      if (this.correctAnim) {
         this.prevTempTick = this.tempTick;
         this.tempTick += duration;
      }
   }

   public void setStationaryPhase(int duration) {
      this.startPhase(duration);
      this.endPhase(true);
   }

   public void resetPhase(int duration) {
      this.startPhase(duration);
      this.endPhase();
   }

   public void rotate(ModelRenderer box, float x, float y, float z) {
      if (this.correctAnim) {
         if (!this.transformMap.containsKey(box)) {
            this.transformMap.put(box, new Transform(x, y, z));
         } else {
            this.transformMap.get(box).addRot(x, y, z);
         }
      }
   }

   public void move(ModelRenderer box, float x, float y, float z) {
      if (this.correctAnim) {
         if (!this.transformMap.containsKey(box)) {
            this.transformMap.put(box, new Transform(x, y, z, 0.0F, 0.0F, 0.0F));
         } else {
            this.transformMap.get(box).addOffset(x, y, z);
         }
      }
   }

   public void endPhase() {
      this.endPhase(false);
   }

   private void endPhase(boolean stationary) {
      if (this.correctAnim) {
         int animTick = this.animEntity.getAnimTick();
         if (animTick >= this.prevTempTick && animTick < this.tempTick) {
            if (stationary) {
               for (ModelRenderer box : this.prevTransformMap.keySet()) {
                  Transform transform = this.prevTransformMap.get(box);
                  box.rotateAngleX = box.rotateAngleX + transform.rotX;
                  box.rotateAngleY = box.rotateAngleY + transform.rotY;
                  box.rotateAngleZ = box.rotateAngleZ + transform.rotZ;
                  box.rotationPointX = box.rotationPointX + transform.offsetX;
                  box.rotationPointY = box.rotationPointY + transform.offsetY;
                  box.rotationPointZ = box.rotationPointZ + transform.offsetZ;
               }
            } else {
               float tick = (animTick - this.prevTempTick + net.minecraft.client.Minecraft.getMinecraft().getRenderPartialTicks()) / (this.tempTick - this.prevTempTick);
               float inc = MathHelper.sin(tick * (float) Math.PI / 2.0F);
               float dec = 1.0F - inc;

               for (ModelRenderer box : this.prevTransformMap.keySet()) {
                  Transform transform = this.prevTransformMap.get(box);
                  box.rotateAngleX = box.rotateAngleX + dec * transform.rotX;
                  box.rotateAngleY = box.rotateAngleY + dec * transform.rotY;
                  box.rotateAngleZ = box.rotateAngleZ + dec * transform.rotZ;
                  box.rotationPointX = box.rotationPointX + dec * transform.offsetX;
                  box.rotationPointY = box.rotationPointY + dec * transform.offsetY;
                  box.rotationPointZ = box.rotationPointZ + dec * transform.offsetZ;
               }

               for (ModelRenderer box : this.transformMap.keySet()) {
                  Transform transform = this.transformMap.get(box);
                  box.rotateAngleX = box.rotateAngleX + inc * transform.rotX;
                  box.rotateAngleY = box.rotateAngleY + inc * transform.rotY;
                  box.rotateAngleZ = box.rotateAngleZ + inc * transform.rotZ;
                  box.rotationPointX = box.rotationPointX + inc * transform.offsetX;
                  box.rotationPointY = box.rotationPointY + inc * transform.offsetY;
                  box.rotationPointZ = box.rotationPointZ + inc * transform.offsetZ;
               }
            }
         }

         if (!stationary) {
            this.prevTransformMap.clear();
            this.prevTransformMap.putAll(this.transformMap);
            this.transformMap.clear();
         }
      }
   }
}
