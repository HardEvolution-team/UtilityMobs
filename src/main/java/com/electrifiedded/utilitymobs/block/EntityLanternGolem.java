package com.electrifiedded.utilitymobs.block;

import net.minecraft.block.Block;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import com.electrifiedded.utilitymobs.network.GuiHelper;

public class EntityLanternGolem extends EntityContainerGolem {
   public static final ResourceLocation TEXTURE = new ResourceLocation("utilitymobs:textures/models/block/lanterngolem.png");

   public EntityLanternGolem(World world) {
      super(world);
      this.texture = TEXTURE;
      this.aiFollow.minDistance = 2.0F;
   }

   @Override
   public IEntityLivingData onInitialSpawn(net.minecraft.world.DifficultyInstance difficulty, IEntityLivingData data) {
      data = super.onInitialSpawn(difficulty, data);
      this.setEquip(4, new ItemStack(Blocks.LIT_PUMPKIN));
      this.setDropChance(4, 0.0F);
      return data;
   }

   @Override
   public int getSizeInventory() {
      return 9;
   }

   @Override
   public String getInventoryName() {
      return this.hasCustomName() ? this.getCustomNameTag() : "Jack o'Lantern Golem";
   }

   @Override
   protected Item getDropItem() {
      return Item.getItemFromBlock(Blocks.PUMPKIN);
   }

   @Override
   public boolean openGUI(EntityPlayer player) {
      if (!this.world.isRemote) {
         GuiHelper.displayGUICustom(player, this);
      }

      return true;
   }

   @Override
   public int getUsePermissions() {
      return super.getUsePermissions() | 4;
   }

   public void onLivingUpdate() {
      super.onLivingUpdate();
      int blockX = MathHelper.floor(this.posX);
      int blockY = MathHelper.floor(this.posY);
      int blockZ = MathHelper.floor(this.posZ);
      if (!this.world.isRemote
         && !this.sitAI.sit
         && this.world.getLightFromNeighbors(new net.minecraft.util.math.BlockPos(blockX, blockY, blockZ)) <= 7
         && this.world.getBlockState(new net.minecraft.util.math.BlockPos(blockX, blockY, blockZ)).getMaterial().isReplaceable()) {
         int i = this.getSizeInventory();

         while (i-- > 0) {
            ItemStack itemStack = this.raw(i);
            if (itemStack != null) {
               Block block = Block.getBlockFromItem(itemStack.getItem());
               @SuppressWarnings("deprecation")
               net.minecraft.block.state.IBlockState state = block == Blocks.AIR ? null : block.getStateFromMeta(itemStack.getItem().getMetadata(itemStack.getMetadata()));
               if (state != null && state.getLightValue() > 7 && !state.isOpaqueCube()) {
                  this.world.setBlockState(new net.minecraft.util.math.BlockPos(blockX, blockY, blockZ), state, 2);
                  itemStack.shrink(1);
                  if (itemStack.getCount() <= 0) {
                     this.setInventorySlotContents(i, null);
                  }
                  break;
               }
            }
         }
      }
   }
}
