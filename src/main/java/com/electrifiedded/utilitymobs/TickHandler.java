package com.electrifiedded.utilitymobs;

import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.ItemCraftedEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.ClientTickEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.Phase;
import net.minecraftforge.fml.common.gameevent.TickEvent.ServerTickEvent;
import java.util.ArrayDeque;
import net.minecraft.init.Items;
import com.electrifiedded.utilitymobs.event.UtilityMobsEvent;

public class TickHandler {
   public static ArrayDeque<UtilityMobsEvent> eventStack = new ArrayDeque<>();
   private static int cleanupTicks = 0;

   public TickHandler() {
      net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(this);
   }

   @SubscribeEvent(priority = EventPriority.LOW)
   public void onPlayerLoggedIn(PlayerLoggedInEvent event) {
      TargetHelper.fetchTargetHelpers(event.player);
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public void onItemCrafted(ItemCraftedEvent event) {
      if (event.crafting != null
         && (event.crafting.getItem() == Items.WRITABLE_BOOK || event.crafting.getItem() == Items.WRITTEN_BOOK)
         && event.crafting.getTagCompound() != null
         && event.crafting.getTagCompound().hasKey("umu")) {
         event.crafting.getTagCompound().removeTag("umu");
         TargetHelper.read(event.player.getName(), event.crafting);
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public void onClientTick(ClientTickEvent event) {
      if (event.phase == Phase.END) {
         _UtilityMobs.proxy.handleClientTick();
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public void onServerTick(ServerTickEvent event) {
      if (event.phase == Phase.START) {
         if (++cleanupTicks > 12000) {
            TargetHelper.destroyAll();
            cleanupTicks = 0;
         }
      } else if (event.phase == Phase.END && !eventStack.isEmpty()) {
         byte limit = 10;

         UtilityMobsEvent modEvent;
         while (limit-- > 0 && (modEvent = eventStack.pollFirst()) != null) {
            modEvent.execute();
         }
      }
   }

   public static void register(UtilityMobsEvent event) {
      eventStack.add(event);
   }
}
