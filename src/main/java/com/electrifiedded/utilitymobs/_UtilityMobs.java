package com.electrifiedded.utilitymobs;

import com.electrifiedded.archaiclib.legacy.registry.LegacyGameRegistry;
import com.electrifiedded.archaiclib.legacy.registry.LegacyRecipes;
import com.electrifiedded.utilitymobs.network.GuiHelper;
import com.electrifiedded.utilitymobs.network.MessageFetchTargetHelper;
import com.electrifiedded.utilitymobs.network.MessageTargetHelper;
import com.electrifiedded.utilitymobs.network.MessageUseGolem;
import java.io.File;
import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

@Mod(modid = Reference.MOD_ID, name = Reference.MOD_NAME, version = Reference.VERSION, dependencies = "required-after:archaiclib@[1.47.0,)")
public class _UtilityMobs {
   public static final String MODID = Reference.MOD_ID;
   public static final String VERSION = Reference.VERSION;
   public static final boolean debug = false;
   @Mod.Instance(Reference.MOD_ID)
   public static _UtilityMobs instance;
   @SidedProxy(clientSide = "com.electrifiedded.utilitymobs.client.ClientProxy", serverSide = "com.electrifiedded.utilitymobs.CommonProxy")
   public static CommonProxy proxy;
   public static final Random random = new com.electrifiedded.archaiclib.util.FastRandom();
   public static SimpleNetworkWrapper CHANNEL;
   public static final String TEXTURE = "utilitymobs:textures/models/";
   public static final String[] UTILITY_TYPES = new String[]{"Block", "Golem", "Hostile", "Turret", "Colossal"};
   public static final String[][] UTILITY_NAMES = new String[][]{
      {"AnvilGolem", "ChestEnderGolem", "ChestGolem", "ChestTrappedGolem", "FurnaceGolem", "JukeboxGolem", "LanternGolem", "WorkbenchGolem"},
      {
            "ArmorGolem",
            "BoundSoul",
            "GildedGolem",
            "MelonGolem",
            "ObsidianGolem",
            "Scarecrow",
            "SteamGolem",
            "StoneGolem",
            "StoneLargeGolem",
            "UMIronGolem",
            "UMSnowGolem"
      },
      new String[0],
      {
            "BrickTurret",
            "FireballTurret",
            "FireTurret",
            "GatlingTurret",
            "GhastTurret",
            "KillerTurret",
            "ObsidianTurret",
            "ShotgunTurret",
            "SniperTurret",
            "SnowTurret",
            "StoneTurret",
            "VolleyTurret"
      },
      {"ArmorColossus", "ObsidianColossus", "StoneColossus"}
   };

   @SuppressWarnings("unchecked")
   private void registerMobs() {
      int id = 1;

      for (int i = 0; i < UTILITY_NAMES.length; i++) {
         String path = "com.electrifiedded.utilitymobs." + decap(UTILITY_TYPES[i]) + ".Entity";

         for (int j = 0; j < UTILITY_NAMES[i].length; j++) {
            try {
               LegacyGameRegistry.registerModEntity((Class<? extends Entity>)Class.forName(path + UTILITY_NAMES[i][j]), UTILITY_NAMES[i][j], id++, this, 80, 3, true);
            } catch (ClassNotFoundException var6) {
               debugException("@Entity" + UTILITY_NAMES[i][j] + ": class not found!");
            }
         }
      }

      LegacyGameRegistry.registerModEntity(EntityGolemFishHook.class, "UMFishHook", id++, this, 64, 5, true);
   }

   private static void addRecipes() {
      Item book = Properties.getBoolean("_general", "alternate_manuals") ? Items.WRITABLE_BOOK : Items.BOOK;
      ItemStack[] items = new ItemStack[]{
         new ItemStack(Items.SKULL, 1, 0),
         new ItemStack(Blocks.PUMPKIN),
         new ItemStack(Items.SKULL, 1, 1),
         new ItemStack(Blocks.DISPENSER, 1, 0),
         new ItemStack(Items.SKULL, 1, 4)
      };
      int i = items.length;

      while (i-- > 0) {
         LegacyRecipes.addShapelessRecipe(ManualHelper.manual(i), book, items[i]);
      }

      LegacyRecipes.addShapelessRecipe(ManualHelper.upgradeManual(), book, Items.ENDER_PEARL);
      LegacyRecipes.addShapelessRecipe(TargetHelper.book(0), book, Items.BONE);
      LegacyRecipes.addShapelessRecipe(TargetHelper.book(1), book, Items.ROTTEN_FLESH);
      if (Properties.getBoolean("_general", "wither_conversion")) {
         LegacyRecipes.addRecipe(new ItemStack(Items.SKULL), "&&&", "&@&", "&&&", '@', new ItemStack(Items.SKULL, 1, 1), '&', Items.SPECKLED_MELON);
      }
   }

   @SubscribeEvent
   public void onRecipes(RegistryEvent.Register<IRecipe> event) {
      addRecipes();
      event.getRegistry().register(new RecipeSavePermissions().setRegistryName(new ResourceLocation(MODID, "save_permissions")));
   }

   @Mod.EventHandler
   public void preInit(FMLPreInitializationEvent event) {
      com.electrifiedded.archaiclib.legacy.sound.LegacySoundNames17.register();
      Properties.init(new Configuration(event.getSuggestedConfigurationFile()));
      TargetHelper.SAVE_DIRECTORY = new File(event.getModConfigurationDirectory(), "UtilityMobs");
      CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel("UM|Info");
      CHANNEL.registerMessage(MessageUseGolem.Handler.class, MessageUseGolem.class, 0, Side.SERVER);
      CHANNEL.registerMessage(MessageTargetHelper.Handler.class, MessageTargetHelper.class, 1, Side.SERVER);
      CHANNEL.registerMessage(MessageTargetHelper.Handler.class, MessageTargetHelper.class, 1, Side.CLIENT);
      CHANNEL.registerMessage(MessageFetchTargetHelper.Handler.class, MessageFetchTargetHelper.class, 2, Side.CLIENT);
      CHANNEL.registerMessage(com.electrifiedded.utilitymobs.animapi.packet.PacketAnim.Handler.class, com.electrifiedded.utilitymobs.animapi.packet.PacketAnim.class, 3, Side.CLIENT);
      MinecraftForge.EVENT_BUS.register(this);
      this.registerMobs();
      proxy.preInit();
   }

   @Mod.EventHandler
   public void init(FMLInitializationEvent event) {
      NetworkRegistry.INSTANCE.registerGuiHandler(this, new GuiHelper());
      new BuildHelper();
      new TickHandler();
      new EventHandler();
      com.electrifiedded.utilitymobs.compat.UMJei.register();
   }

   public static String parseName(String name) {
      if (name.length() > 1) {
         for (int i = 1; i < name.length(); i++) {
            if (Character.isUpperCase(name.charAt(i))) {
               return name.substring(0, i) + " " + parseName(name.substring(i));
            }
         }
      }

      return name;
   }

   public static String cap(String string) {
      return string.length() > 0 ? string.substring(0, 1).toUpperCase() + string.substring(1) : string;
   }

   public static String decap(String string) {
      return string.length() > 0 ? string.substring(0, 1).toLowerCase() + string.substring(1) : string;
   }

   public static void console(String... messages) {
      String message = "[UtilityMobs] [" + FMLCommonHandler.instance().getSide().name() + "] ";

      for (String part : messages) {
         message = message + part;
      }

      System.out.println(message);
   }

   public static void debugConsole(String... messages) {
   }

   public static void debugException(String... messages) {
      if (messages.length > 0) {
         messages[0] = "[ERROR] " + messages[0];
      }

      console(messages);
   }
}
