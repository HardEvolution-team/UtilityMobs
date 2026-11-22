package com.electrifiedded.utilitymobs;

import java.util.HashMap;
import java.util.Random;
import net.minecraftforge.common.config.Configuration;

public abstract class Properties {
   private static final HashMap<String, Object> map = new HashMap<>();
   public static final String GENERAL = "_general";

   public static void init(Configuration config) {
      config.load();
      add(config, "_general", "alternate_manuals", false, "If this is true, manual recipes will require a book and quill instead of just a book.");
      add(
         config,
         "_general",
         "creeper_head_rarity",
         80,
         "The rarity for a creeper to drop its head when killed. Setting this to 0 disables skull drops. Drop chance is 1/(rarity - looting)."
      );
      add(config, "_general", "hostile", false, "If this is true, all utility mobs added by this mod will be hostile towards players.");
      add(config, "_general", "wither_conversion", true, "Setting this to false disables the wither skull to skeleton skull recipe.");
      add(
         config,
         "_general",
         "skull_rarity",
         60,
         "The rarity for a skeleton to drop its skull when killed. Setting this to 0 disables skull drops. Drop chance is 1/(rarity - looting)."
      );
      int i = _UtilityMobs.UTILITY_TYPES.length;

      while (i-- > 0) {
         String category = _UtilityMobs.UTILITY_TYPES[i].toLowerCase() + "s";
         add(
            config,
            category,
            "_all",
            true,
            "If false, " + (category == "golems" ? "standard" : _UtilityMobs.UTILITY_TYPES[i].toLowerCase()) + " golems will not be buildable."
         );
         int j = _UtilityMobs.UTILITY_NAMES[i].length;

         while (j-- > 0) {
            add(config, category, _UtilityMobs.UTILITY_NAMES[i][j], true);
         }

         config.addCustomCategoryComment(category, "Options to disable the building of specific golems or all golems of this type.");
      }

      config.addCustomCategoryComment("_general", "General and/or miscellaneous options.");
      config.save();
   }

   public static Random random() {
      return _UtilityMobs.random;
   }

   public static void debugException(String message) {
      _UtilityMobs.debugException(message);
   }

   public static void add(Configuration config, String category, String field, String defaultValue, String comment) {
      map.put(category + "@" + field, config.get(category, field, defaultValue, comment).getString());
   }

   public static void add(Configuration config, String category, String field, int defaultValue, String comment) {
      map.put(category + "@" + field, config.get(category, field, defaultValue, comment).getInt(defaultValue));
   }

   public static void add(Configuration config, String category, String field, boolean defaultValue) {
      map.put(category + "@" + field, config.get(category, field, defaultValue).getBoolean(defaultValue));
   }

   public static void add(Configuration config, String category, String field, boolean defaultValue, String comment) {
      map.put(category + "@" + field, config.get(category, field, defaultValue, comment).getBoolean(defaultValue));
   }

   public static void add(Configuration config, String category, String field, double defaultValue, String comment) {
      map.put(category + "@" + field, config.get(category, field, defaultValue, comment).getDouble(defaultValue));
   }

   public static Object getProperty(String category, String field) {
      return map.get(category + "@" + field);
   }

   public static String getString(String category, String field) {
      return getProperty(category, field).toString();
   }

   public static boolean getBoolean(String category, String field) {
      Object property = getProperty(category, field);
      if (property instanceof Boolean) {
         return (Boolean)property;
      } else if (property instanceof Integer) {
         return random().nextInt(((Number)property).intValue()) == 0;
      } else if (property instanceof Double) {
         return random().nextDouble() < ((Number)property).doubleValue();
      } else {
         debugException("Tried to get boolean for invalid property! @" + property == null ? "(null)" : property.getClass().getName());
         return false;
      }
   }

   public static int getInt(String category, String field) {
      Object property = getProperty(category, field);
      if (property instanceof Number) {
         return ((Number)property).intValue();
      } else if (property instanceof Boolean) {
         return (Boolean)property ? 1 : 0;
      } else {
         debugException("Tried to get int for invalid property! @" + property == null ? "(null)" : property.getClass().getName());
         return 0;
      }
   }

   public static double getDouble(String category, String field) {
      Object property = getProperty(category, field);
      if (property instanceof Number) {
         return ((Number)property).doubleValue();
      } else if (property instanceof Boolean) {
         return (Boolean)property ? 1.0 : 0.0;
      } else {
         debugException("Tried to get double for invalid property! @" + property == null ? "(null)" : property.getClass().getName());
         return 0.0;
      }
   }
}
