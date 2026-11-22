package com.electrifiedded.utilitymobs.block;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import com.electrifiedded.utilitymobs.network.GuiHelper;

public class EntityWorkbenchGolem extends EntityContainerGolem {
   public static final ResourceLocation TEXTURE = new ResourceLocation("utilitymobs:textures/models/block/workbenchgolem.png");

   public EntityWorkbenchGolem(World world) {
      super(world);
      this.texture = TEXTURE;
   }

   @Override
   protected Item getDropItem() {
      return Item.getItemFromBlock(Blocks.CRAFTING_TABLE);
   }

   @Override
   public boolean openGUI(EntityPlayer player) {
      if (!this.world.isRemote) {
         GuiHelper.displayGUIWorkbench(player, this);
      }

      return true;
   }
}
