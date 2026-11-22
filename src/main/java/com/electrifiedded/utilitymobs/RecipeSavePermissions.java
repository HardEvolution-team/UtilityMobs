package com.electrifiedded.utilitymobs;

import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.registries.IForgeRegistryEntry;

public class RecipeSavePermissions extends IForgeRegistryEntry.Impl<IRecipe> implements IRecipe {
   @Override
   public boolean matches(InventoryCrafting craftMatrix, World world) {
      ItemStack targetBook = null;

      for (int i = 0; i < craftMatrix.getSizeInventory(); i++) {
         ItemStack ingredient = craftMatrix.getStackInSlot(i);
         if (!ingredient.isEmpty()) {
            if (targetBook != null
               || ingredient.getItem() != Items.WRITABLE_BOOK && ingredient.getItem() != Items.WRITTEN_BOOK
               || ingredient.getTagCompound() == null
               || !ingredient.getTagCompound().hasKey("umt")) {
               return false;
            }

            targetBook = ingredient;
         }
      }

      return targetBook != null;
   }

   @Override
   public ItemStack getCraftingResult(InventoryCrafting craftMatrix) {
      for (int i = 0; i < craftMatrix.getSizeInventory(); i++) {
         ItemStack ingredient = craftMatrix.getStackInSlot(i);
         if (!ingredient.isEmpty()) {
            ItemStack book = new ItemStack(Items.WRITABLE_BOOK);
            NBTTagCompound tag = ingredient.getTagCompound().copy();
            tag.setByte("umu", (byte)0);
            book.setTagCompound(tag);
            return book;
         }
      }

      return ItemStack.EMPTY;
   }

   @Override
   public boolean canFit(int width, int height) {
      return width * height >= 1;
   }

   @Override
   public ItemStack getRecipeOutput() {
      return ItemStack.EMPTY;
   }

   @Override
   public boolean isDynamic() {
      return true;
   }
}
