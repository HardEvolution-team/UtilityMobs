package com.electrifiedded.utilitymobs.event;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import com.electrifiedded.utilitymobs.BuildHelper;

public class BlockEvent extends UtilityMobsEvent {
   public EntityPlayer entityPlayer;
   public boolean holdingGolemHead;
   public int posX;
   public int posY;
   public int posZ;

   public BlockEvent(EntityPlayer player, int x, int y, int z) {
      this.entityPlayer = player;
      ItemStack held = com.electrifiedded.archaiclib.legacy.entity.LegacyEntityHelper.orNull(player.getHeldItemMainhand());
      this.holdingGolemHead = held != null
         && (held.getItem() == Item.getItemFromBlock(Blocks.PUMPKIN) || held.getItem() == Item.getItemFromBlock(Blocks.LIT_PUMPKIN));
      this.posX = x;
      this.posY = y;
      this.posZ = z;
   }

   @Override
   public void execute() {
      BuildHelper.place(this.entityPlayer.world, this.entityPlayer, this.holdingGolemHead, this.posX, this.posY, this.posZ);
   }
}
