package com.electrifiedded.utilitymobs;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;

public abstract class BookHelper {
   public static boolean checkBook(EntityPlayer player) {
      ItemStack held = com.electrifiedded.archaiclib.legacy.entity.LegacyEntityHelper.orNull(player.getHeldItemMainhand());
      if (held != null && held.getTagCompound() != null && (held.getItem() == Items.WRITTEN_BOOK || held.getItem() == Items.WRITABLE_BOOK)) {
         if (held.getTagCompound().hasKey("umb")) {
            ManualHelper.manual(held, held.getTagCompound().getByte("umb"));
         } else if (held.getTagCompound().hasKey("umt")) {
            TargetHelper.write(player.getName(), held, held.getTagCompound().getByte("umt"));
            return true;
         }

         return false;
      } else {
         return false;
      }
   }

   public static boolean interact(EntityPlayer player, EntityLivingBase entity) {
      ItemStack held = com.electrifiedded.archaiclib.legacy.entity.LegacyEntityHelper.orNull(player.getHeldItemMainhand());
      if (held != null
         && held.getTagCompound() != null
         && (held.getItem() == Items.WRITTEN_BOOK || held.getItem() == Items.WRITABLE_BOOK)
         && held.getTagCompound().hasKey("umt")) {
         if (player.world.isRemote) {
            TargetHelper.interact(player.getName(), held, held.getTagCompound().getByte("umt"), entity, player.isSneaking());
         }

         return true;
      } else {
         return false;
      }
   }

   public static ItemStack setTitleAndAuthor(ItemStack book, String title, String author) {
      if (book.getTagCompound() == null) {
         book.setTagCompound(new NBTTagCompound());
      }

      book.getTagCompound().setString("title", title);
      book.getTagCompound().setString("author", author);
      book.getTagCompound().setBoolean("resolved", true);
      return book;
   }

   public static ItemStack setTitle(ItemStack book, String title) {
      if (book.getTagCompound() == null) {
         book.setTagCompound(new NBTTagCompound());
      }

      book.getTagCompound().setString("title", title);
      return book;
   }

   public static ItemStack setAuthor(ItemStack book, String author) {
      if (book.getTagCompound() == null) {
         book.setTagCompound(new NBTTagCompound());
      }

      book.getTagCompound().setString("author", author);
      return book;
   }

   public static ItemStack removePages(ItemStack book) {
      if (book.getTagCompound() != null && book.getTagCompound().hasKey("pages")) {
         book.getTagCompound().removeTag("pages");
      }

      return book;
   }

   public static ItemStack addPages(ItemStack book, String... pages) {
      if (pages.length > 0) {
         if (book.getTagCompound() == null) {
            book.setTagCompound(new NBTTagCompound());
         }

         if (!book.getTagCompound().hasKey("pages")) {
            book.getTagCompound().setTag("pages", new NBTTagList());
         }

         NBTTagList tag = book.getTagCompound().getTagList("pages", new NBTTagString().getId());

         for (int p = 0; p < pages.length; p++) {
            if (pages[p] != null) {
               tag.appendTag(new NBTTagString(book.getItem() == Items.WRITTEN_BOOK
                  ? net.minecraft.util.text.ITextComponent.Serializer.componentToJson(new net.minecraft.util.text.TextComponentString(pages[p]))
                  : pages[p]));
            }
         }
      }

      return book;
   }
}
