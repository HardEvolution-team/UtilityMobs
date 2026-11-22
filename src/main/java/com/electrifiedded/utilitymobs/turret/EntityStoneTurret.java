package com.electrifiedded.utilitymobs.turret;

import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class EntityStoneTurret extends EntityTurretGolem {
   public static final ResourceLocation TEXTURE = new ResourceLocation("utilitymobs:textures/models/turret/stoneturret.png");

   public EntityStoneTurret(World world) {
      super(world);
      this.texture = TEXTURE;
   }

   @Override
   protected Item getDropItem() {
      return Item.getItemFromBlock(Blocks.COBBLESTONE);
   }
}
