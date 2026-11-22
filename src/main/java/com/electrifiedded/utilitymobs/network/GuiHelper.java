package com.electrifiedded.utilitymobs.network;

import com.electrifiedded.utilitymobs._UtilityMobs;
import com.electrifiedded.utilitymobs.block.ContainerAnvilGolem;
import com.electrifiedded.utilitymobs.block.ContainerFurnaceGolem;
import com.electrifiedded.utilitymobs.block.ContainerLanternGolem;
import com.electrifiedded.utilitymobs.block.ContainerWorkbenchGolem;
import com.electrifiedded.utilitymobs.block.EntityAnvilGolem;
import com.electrifiedded.utilitymobs.block.EntityContainerGolem;
import com.electrifiedded.utilitymobs.block.EntityFurnaceGolem;
import com.electrifiedded.utilitymobs.block.EntityLanternGolem;
import com.electrifiedded.utilitymobs.golem.ContainerSteamGolem;
import com.electrifiedded.utilitymobs.golem.EntitySteamGolem;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;

/** 1.12: every golem GUI goes through this handler (ID = gui type, x = entity id). */
public class GuiHelper implements IGuiHandler {
   public static final int CUSTOM = 0;
   public static final int ANVIL = 1;
   public static final int FURNACE = 2;
   public static final int WORKBENCH = 3;

   @Override
   public Object getServerGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
      Entity entity = world.getEntityByID(x);
      switch (ID) {
         case CUSTOM:
            if (entity instanceof EntitySteamGolem) {
               return new ContainerSteamGolem(player.inventory, (EntitySteamGolem)entity);
            }
            return entity instanceof EntityLanternGolem ? new ContainerLanternGolem(player.inventory, (EntityLanternGolem)entity) : null;
         case ANVIL:
            return entity instanceof EntityAnvilGolem ? new ContainerAnvilGolem(player.inventory, (EntityAnvilGolem)entity, player) : null;
         case FURNACE:
            return entity instanceof EntityFurnaceGolem ? new ContainerFurnaceGolem(player.inventory, (EntityFurnaceGolem)entity) : null;
         case WORKBENCH:
            return entity instanceof EntityContainerGolem ? new ContainerWorkbenchGolem(player.inventory, (EntityContainerGolem)entity) : null;
         default:
            return null;
      }
   }

   @Override
   public Object getClientGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return _UtilityMobs.proxy.getClientGui(ID, player, world.getEntityByID(x));
   }

   private static void open(EntityPlayer player, int id, Entity golem) {
      if (player instanceof EntityPlayerMP) {
         player.openGui(_UtilityMobs.instance, id, player.world, golem.getEntityId(), 0, 0);
      }
   }

   public static void displayGUIAnvil(EntityPlayer player, EntityAnvilGolem golem) {
      open(player, ANVIL, golem);
   }

   public static void displayGUIFurnace(EntityPlayer player, EntityFurnaceGolem golem) {
      open(player, FURNACE, golem);
   }

   public static void displayGUIWorkbench(EntityPlayer player, EntityContainerGolem golem) {
      open(player, WORKBENCH, golem);
   }

   public static void displayGUICustom(EntityPlayer player, Entity golem) {
      open(player, CUSTOM, golem);
   }
}
