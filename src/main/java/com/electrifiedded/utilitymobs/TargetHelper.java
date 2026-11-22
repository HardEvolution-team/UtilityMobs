package com.electrifiedded.utilitymobs;

import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.relauncher.Side;
import io.netty.buffer.ByteBuf;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map.Entry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.monster.EntitySilverfish;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import com.electrifiedded.utilitymobs.golem.EntityUtilityGolem;
import com.electrifiedded.utilitymobs.network.MessageFetchTargetHelper;
import com.electrifiedded.utilitymobs.network.MessageTargetHelper;

public class TargetHelper {
   private static final HashMap<String, TargetHelper> TARGET_HELPERS = new HashMap<>();
   public static File SAVE_DIRECTORY;
   public static final byte PERMISSION_TARGET = 1;
   public static final byte PERMISSION_USE = 2;
   public static final byte PERMISSION_OPEN = 4;
   public static final byte HIGHEST_PERMISSION = 4;
   public static final boolean HOSTILE = Properties.getBoolean("_general", "hostile");
   public String owner;
   private boolean destroy;
   private HashMap<String, Byte> permissions = new HashMap<>();
   private HashSet<Class> mobBlacklist = new HashSet<>();
   private ArrayList<Class> mobWhitelist = new ArrayList<>();

   private TargetHelper(String username) {
      this.owner = username;
      TARGET_HELPERS.put(this.owner, this);
      if (this.owner != null) {
         if (this.hasSave()) {
            this.load();
         } else {
            this.setPermissions(this.owner, 7);
            this.whitelist(EntityPlayer.class);
            this.whitelist(EntityUtilityGolem.class);
            this.whitelist(EntitySilverfish.class);
            this.whitelist(EntitySkeleton.class);
            this.whitelist(EntitySlime.class);
            this.whitelist(EntitySpider.class);
            this.whitelist(EntityWitch.class);
            this.whitelist(EntityZombie.class);
         }
      }
   }

   public static TargetHelper getTargetHelper(String owner) {
      if (owner != null && owner.isEmpty()) {
         owner = null;
      }

      TargetHelper targetHelper = TARGET_HELPERS.get(owner);
      if (targetHelper == null) {
         targetHelper = new TargetHelper(owner);
      }

      return targetHelper;
   }

   public static boolean hasOwner(Entity entity) {
      return entity.getEntityData().hasKey("UM|owner");
   }

   public static TargetHelper getOwnerTargetHelper(Entity entity) {
      return getTargetHelper(entity.getEntityData().getString("UM|owner"));
   }

   public EntityPlayer getOwner() {
      for (World world : FMLCommonHandler.instance().getMinecraftServerInstance().worlds) {
         EntityPlayer player = world.getPlayerEntityByName(this.owner);
         if (player != null) {
            return player;
         }
      }

      return null;
   }

   public void setOwned(Entity entity) {
      if (this.owner != null) {
         entity.getEntityData().setString("UM|owner", this.owner);
      }
   }

   public boolean canDamagePlayer(String username) {
      if (HOSTILE) {
         return true;
      } else {
         return this.permissions.containsKey(username)
            ? (this.permissions.get(username) & 1) == 0
            : !this.isBlacklisted(EntityPlayer.class) && this.isWhitelisted(EntityPlayer.class);
      }
   }

   public byte getPermissions(String username) {
      return this.owner != null && this.permissions.containsKey(username) ? this.permissions.get(username) : 0;
   }

   public boolean playerHasPermission(String username, int value) {
      return this.owner == null || (this.getPermissions(username) & value) == value;
   }

   public boolean maintainTarget(Entity entity) {
      return entity instanceof EntityLivingBase && entity.isEntityAlive();
   }

   public boolean isValidTarget(Entity entity) {
      if (!this.maintainTarget(entity)) {
         return false;
      } else if (this.owner == null) {
         return entity instanceof EntityUtilityGolem ? ((IEntityOwnable)entity).getOwner() != null : true;
      } else if (!(entity instanceof IEntityOwnable)
         || !this.owner.equals(ownerName(entity)) && this.canDamagePlayer(ownerName(entity))) {
         if (entity instanceof EntityPlayer) {
            return this.canDamagePlayer(((EntityPlayer)entity).getName());
         } else {
            Class entityClass = entity.getClass();
            return !this.isBlacklisted(entityClass) && this.isWhitelisted(entityClass);
         }
      } else {
         return false;
      }
   }

   public static void destroyAll() {
      for (Entry<String, TargetHelper> entry : TARGET_HELPERS.entrySet()) {
         entry.getValue().softDestroy();
      }

      TARGET_HELPERS.clear();
   }

   private void softDestroy() {
      this.destroy = true;
   }

   public void destroy() {
      this.destroy = true;
      TARGET_HELPERS.remove(this);
   }

   public boolean destroyed() {
      return this.destroy;
   }

   public void setPermissions(String username, int value) {
      if (value > 0) {
         this.permissions.put(username, (byte)value);
      } else {
         this.permissions.remove(username);
      }
   }

   public void addPermissions(String username, int value) {
      if (this.permissions.containsKey(username)) {
         byte prev = this.permissions.get(username);
         value |= prev;
      }

      this.permissions.put(username, (byte)value);
   }

   public void remPermissions(String username, int value) {
      if (this.permissions.containsKey(username)) {
         byte prev = this.permissions.get(username);
         prev = (byte)(prev & ~value);
         if (prev > 0) {
            this.permissions.put(username, prev);
         } else {
            this.permissions.remove(username);
         }
      }
   }

   public void blacklist(Class entityClass) {
      if (!this.isBlacklisted(entityClass) && this.isWhitelisted(entityClass)) {
         this.mobBlacklist.add(entityClass);
      }
   }

   public void unblacklist(Class entityClass) {
      this.mobBlacklist.remove(entityClass);
   }

   public void toggleBlacklist(Class entityClass) {
      if (this.isBlacklisted(entityClass)) {
         this.unblacklist(entityClass);
      } else {
         this.blacklist(entityClass);
      }
   }

   public void whitelist(Class entityClass) {
      if (!this.mobWhitelist.contains(entityClass) && EntityLivingBase.class.isAssignableFrom(entityClass) && this.clearWhitelistFor(entityClass)) {
         this.mobWhitelist.add(entityClass);
      }
   }

   public void unwhitelist(Class entityClass) {
      this.clearBlacklistFor(entityClass);
      this.mobWhitelist.remove(entityClass);
   }

   public void toggleWhitelist(Class entityClass) {
      if (this.mobWhitelist.contains(entityClass)) {
         this.unwhitelist(entityClass);
      } else {
         this.whitelist(entityClass);
      }
   }

   public boolean isWhitelisted(Class entityClass) {
      for (Class allowedClass : this.mobWhitelist) {
         if (allowedClass.isAssignableFrom(entityClass)) {
            return true;
         }
      }

      return false;
   }

   public boolean isBlacklisted(Class entityClass) {
      return this.mobBlacklist.contains(entityClass);
   }

   private boolean clearWhitelistFor(Class entityClass) {
      Iterator<Class> iterator = this.mobWhitelist.iterator();

      Class allowedClass;
      while (iterator.hasNext() && (allowedClass = iterator.next()) != null) {
         if (allowedClass.isAssignableFrom(entityClass)) {
            return false;
         }

         if (entityClass.isAssignableFrom(allowedClass)) {
            iterator.remove();
         }
      }

      return true;
   }

   private void clearBlacklistFor(Class entityClass) {
      Iterator<Class> iterator = this.mobBlacklist.iterator();

      Class disallowedClass;
      while (iterator.hasNext() && (disallowedClass = iterator.next()) != null) {
         if (entityClass.isAssignableFrom(disallowedClass)) {
            iterator.remove();
         }
      }
   }

   public boolean hasSave() {
      if (this.owner == null) {
         return false;
      } else {
         try {
            return new File(SAVE_DIRECTORY, this.owner + ".txt").exists();
         } catch (Exception var2) {
            _UtilityMobs.console("Failed to fetch target save data (" + this.owner + ".txt)!");
            var2.printStackTrace();
            return false;
         }
      }
   }

   public void save() {
      if (this.owner != null && !this.destroyed()) {
         this.updateTargetHelper();

         try {
            File saveTmp = new File(SAVE_DIRECTORY, this.owner + ".txt.tmp");
            File save = new File(SAVE_DIRECTORY, this.owner + ".txt");
            SAVE_DIRECTORY.mkdirs();
            saveTmp.createNewFile();
            FileWriter out = new FileWriter(saveTmp);
            out.write("player_permissions");

            for (Entry<String, Byte> entry : this.permissions.entrySet()) {
               out.write("\n" + Integer.toBinaryString(entry.getValue().intValue()) + " " + entry.getKey());
            }

            out.write("\n\nwhitelist");

            for (Class entityClass : this.mobWhitelist) {
               out.write("\n" + classToString(entityClass));
            }

            out.write("\n\nblacklist");

            for (Class entityClass : this.mobBlacklist) {
               out.write("\n" + classToString(entityClass));
            }

            out.close();
            save.delete();
            saveTmp.renameTo(save);
         } catch (Exception var6) {
            _UtilityMobs.console("Failed to save target data (" + this.owner + ".txt)!");
            var6.printStackTrace();
         }
      }
   }

   public void save(ByteBuf buf) {
      if (this.owner != null && !this.destroyed()) {
         String list = "";

         for (Entry<String, Byte> entry : this.permissions.entrySet()) {
            list = list + "\n" + Integer.toBinaryString(entry.getValue().intValue()) + " " + entry.getKey();
         }

         ByteBufUtils.writeUTF8String(buf, list);
         list = "";

         for (Class entityClass : this.mobWhitelist) {
            list = list + "\n" + classToString(entityClass);
         }

         ByteBufUtils.writeUTF8String(buf, list);
         list = "";

         for (Class entityClass : this.mobBlacklist) {
            list = list + "\n" + classToString(entityClass);
         }

         ByteBufUtils.writeUTF8String(buf, list);
      } else {
         ByteBufUtils.writeUTF8String(buf, "");
         ByteBufUtils.writeUTF8String(buf, "");
         ByteBufUtils.writeUTF8String(buf, "");
      }
   }

   public void load() {
      if (this.owner != null && !this.destroyed()) {
         try {
            this.permissions.clear();
            this.mobBlacklist.clear();
            this.mobWhitelist.clear();
            File save = new File(SAVE_DIRECTORY, this.owner + ".txt");
            if (!save.exists()) {
               return;
            }

            FileInputStream in = new FileInputStream(save);
            byte status = 0;
            String key = "";
            String value = "";

            int dat;
            while ((dat = in.read()) >= 0) {
               if (dat != 13) {
                  if (dat == 10) {
                     if (status == 0) {
                        if (key != "") {
                           if (!key.equalsIgnoreCase("player_permissions") && !key.equalsIgnoreCase("whitelist") && !key.equalsIgnoreCase("blacklist")) {
                              _UtilityMobs.console("Unrecognized value in player config: " + key + " (" + this.owner + ".txt)!");
                              key = "";
                           } else {
                              status = 1;
                           }
                        }
                     } else if (status == 1) {
                        if (value.isEmpty()) {
                           key = "";
                           status = 0;
                        } else {
                           if (key.equalsIgnoreCase("player_permissions")) {
                              for (int i = 0; i < value.length(); i++) {
                                 if (value.charAt(i) == ' ') {
                                    try {
                                       this.setPermissions(value.substring(i + 1), Integer.parseInt(value.substring(0, i), 2));
                                    } catch (Exception var9) {
                                       _UtilityMobs.console("Invalid player permissions entry: " + value + " (" + this.owner + ".txt)!");
                                    }
                                 }
                              }
                           } else if (key.equalsIgnoreCase("whitelist")) {
                              Class entry = stringToClass(value);
                              if (entry == null) {
                                 _UtilityMobs.console("Invalid whitelist entry: " + value + " (" + this.owner + ".txt)!");
                              } else {
                                 this.whitelist(entry);
                              }
                           } else if (key.equalsIgnoreCase("blacklist")) {
                              Class entry = stringToClass(value);
                              if (entry == null) {
                                 _UtilityMobs.console("Invalid blacklist entry: " + value + " (" + this.owner + ".txt)!");
                              } else {
                                 this.blacklist(entry);
                              }
                           }

                           value = "";
                        }
                     }
                  } else if (status == 0) {
                     key = key + Character.toString((char)dat);
                  } else if (status == 1) {
                     value = value + Character.toString((char)dat);
                  }
               }
            }

            in.close();
         } catch (Exception var10) {
            _UtilityMobs.console("Failed to load target data (" + this.owner + ".txt)!");
            var10.printStackTrace();
         }
      }
   }

   public void load(ByteBuf buf) {
      if (this.owner != null && !this.destroyed()) {
         try {
            this.permissions.clear();
            this.mobBlacklist.clear();
            this.mobWhitelist.clear();
            String list = "";
            list = list + "player_permissions" + ByteBufUtils.readUTF8String(buf);
            list = list + "\n\nwhitelist" + ByteBufUtils.readUTF8String(buf);
            list = list + "\n\nblacklist" + ByteBufUtils.readUTF8String(buf);
            byte status = 0;
            String key = "";
            String value = "";

            for (int dat : list.toCharArray()) {
               if (dat != 13) {
                  if (dat != 10) {
                     if (status == 0) {
                        key = key + Character.toString((char)dat);
                     } else if (status == 1) {
                        value = value + Character.toString((char)dat);
                     }
                  } else if (status == 0) {
                     if (key != "") {
                        if (!key.equalsIgnoreCase("player_permissions") && !key.equalsIgnoreCase("whitelist") && !key.equalsIgnoreCase("blacklist")) {
                           _UtilityMobs.console("Unrecognized value in player config: " + key + " (" + this.owner + " packet)!");
                           key = "";
                        } else {
                           status = 1;
                        }
                     }
                  } else if (status == 1) {
                     if (value.isEmpty()) {
                        key = "";
                        status = 0;
                     } else {
                        if (key.equalsIgnoreCase("player_permissions")) {
                           for (int i = 0; i < value.length(); i++) {
                              if (value.charAt(i) == ' ') {
                                 try {
                                    this.setPermissions(value.substring(i + 1), Integer.parseInt(value.substring(0, i), 2));
                                 } catch (Exception var12) {
                                    _UtilityMobs.console("Invalid player permissions entry: " + value + " (" + this.owner + " packet)!");
                                 }
                              }
                           }
                        } else if (key.equalsIgnoreCase("whitelist")) {
                           Class entry = stringToClass(value);
                           if (entry == null) {
                              _UtilityMobs.console("Invalid whitelist entry: " + value + " (" + this.owner + " packet)!");
                           } else {
                              this.whitelist(entry);
                           }
                        } else if (key.equalsIgnoreCase("blacklist")) {
                           Class entry = stringToClass(value);
                           if (entry == null) {
                              _UtilityMobs.console("Invalid blacklist entry: " + value + " (" + this.owner + " packet)!");
                           } else {
                              this.blacklist(entry);
                           }
                        }

                        value = "";
                     }
                  }
               }
            }

            this.save();
         } catch (Exception var13) {
            _UtilityMobs.console("Failed to load target data (" + this.owner + " packet)!");
            var13.printStackTrace();
         }
      }
   }

   public static ItemStack book(int id) {
      ItemStack book = new ItemStack(Items.WRITABLE_BOOK);
      BookHelper.addPages(book, "").getTagCompound().setByte("umt", (byte)id);
      if (id == 0) {
         EffectHelper.setItemName(book, 11, "Player Permissions");
      } else if (id == 1) {
         EffectHelper.setItemName(book, 11, "Mob Target List");
      }

      EffectHelper.setItemGlowing(book);
      return book;
   }

   public static ItemStack write(String username, int id) {
      return write(username, new ItemStack(Items.WRITABLE_BOOK), id);
   }

   public static ItemStack write(String username, ItemStack book, int id) {
      return getTargetHelper(username).writeTo(book, id);
   }

   private ItemStack writeTo(ItemStack book, int id) {
      if (book == null) {
         return null;
      } else {
         BookHelper.removePages(book);
         if (id == 0) {
            EffectHelper.setItemName(book, 11, "Player Permissions");
            EffectHelper.setItemText(book, 7, "by " + this.owner);
            EffectHelper.setItemGlowing(book);
            BookHelper.addPages(
               book,
               " §7Player Permissions§0\n\nTo change a player's permissions, simply add a new line with the permissions you want that player to have - any previous lines will be overwritten when the book is saved.\nTo save any changes, simply craft this book by itself.",
               " §7Player Permissions§0\n\nIf you do not save your changes, they will be erased the next time this book is right clicked!\n\nYou may also modify permissions by right clicking a player with this book, much like the Mob Target List.",
               " §7Player Permissions§0\n\nRight clicking a player will grant that player the lowest permission he or she does not have.\n\nIf you are sneaking, instead it will remove the highest permission that player has!",
               " §7Quick Permission Guide\n\nid:                    name§0\n\n000:                 none\n\n001:               target\n\n010:                   use\n\n100:                 open\n"
            );
            if (this.permissions.size() <= 0) {
               BookHelper.addPages(book, " §lPermissions:§r\n<no permissions>");
            } else {
               String[] pages = new String[this.permissions.size() / 9 + 2];
               int page = 0;
               byte line = 1;
               pages[0] = " §lPermissions:§r\n";

               for (Entry<String, Byte> entry : this.permissions.entrySet()) {
                  if (line++ == 10) {
                     line = 0;
                     pages[++page] = "";
                  }

                  pages[page] = pages[page] + Integer.toBinaryString(entry.getValue().intValue()) + " " + entry.getKey() + "\n";
               }

               BookHelper.addPages(book, java.util.Arrays.stream(pages).filter(java.util.Objects::nonNull).toArray(String[]::new));
            }
         } else if (id == 1) {
            EffectHelper.setItemName(book, 11, "Mob Target List");
            EffectHelper.setItemText(book, 7, "by " + this.owner);
            EffectHelper.setItemGlowing(book);
            BookHelper.addPages(
               book,
               " §7Mob Target List§0\n\nTo change your target list, simply add a new line with the entity you want to toggle - no need to delete lines.\nAn entity starting with '!' will NOT be targeted.\nTo save any changes, simply craft this book by itself.",
               " §7Mob Target List§0\n\nIf you do not save your changes, they will be erased the next time this book is right clicked!\nYou may also toggle entities by right clicking them.",
               " §7Mob Target List§0\n\nIf you right click while sneaking, the entity will be toggled with a '!'.\nOtherwise, it will be toggled normally."
            );
            if (this.mobWhitelist.size() + this.mobBlacklist.size() <= 0) {
               BookHelper.addPages(book, " §lTarget List:§r\n<no entries>");
            } else {
               String[] pages = new String[(this.mobWhitelist.size() + this.mobBlacklist.size()) / 9 + 2];
               int page = 0;
               byte line = 1;
               pages[0] = " §lTarget List:§r\n";

               for (Class entityClass : this.mobWhitelist) {
                  if (line++ == 10) {
                     line = 0;
                     pages[++page] = "";
                  }

                  pages[page] = pages[page] + classToString(entityClass) + "\n";
               }

               for (Class entityClass : this.mobBlacklist) {
                  if (++line == 10) {
                     line = 0;
                     pages[++page] = "";
                  }

                  pages[page] = pages[page] + "!" + classToString(entityClass) + "\n";
               }

               BookHelper.addPages(book, java.util.Arrays.stream(pages).filter(java.util.Objects::nonNull).toArray(String[]::new));
            }
         }

         book.getTagCompound().setByte("umt", (byte)id);
         return book;
      }
   }

   public static void read(String username, ItemStack book) {
      getTargetHelper(username).readFrom(book);
   }

   private void readFrom(ItemStack book) {
      if (book != null && book.getTagCompound() != null && book.getTagCompound().hasKey("pages")) {
         NBTTagList pages = book.getTagCompound().getTagList("pages", new NBTTagString().getId());
         byte id = book.getTagCompound().getByte("umt");
         if (id == 0) {
            this.permissions.clear();

            for (int p = 0; p < pages.tagCount(); p++) {
               String page = pages.getStringTagAt(p);

               int index;
               while ((index = page.indexOf("\n")) >= 0) {
                  String line = page.substring(0, index);
                  page = page.substring(index + 1);
                  this.readPermissionsLine(line);
               }

               this.readPermissionsLine(page);
            }
         } else if (id == 1) {
            this.mobBlacklist.clear();
            this.mobWhitelist.clear();

            for (int p = 0; p < pages.tagCount(); p++) {
               String page = pages.getStringTagAt(p);

               int index;
               while ((index = page.indexOf("\n")) >= 0) {
                  String line = page.substring(0, index);
                  page = page.substring(index + 1);
                  this.readTargetListLine(line);
               }

               this.readTargetListLine(page);
            }
         }

         this.writeTo(book, id);
         this.save();
      }
   }

   private void readPermissionsLine(String line) {
      int index = line.indexOf(" ");
      if (index > 0) {
         try {
            byte permission = (byte)Math.max(0, Integer.parseInt(line.substring(0, index), 2));
            String username = line.substring(index + 1);
            if (username.indexOf(" ") < 0) {
               this.setPermissions(username, permission);
            }
         } catch (Exception var5) {
         }
      }
   }

   private void readTargetListLine(String line) {
      if (!line.contains(" ")) {
         boolean blacklist = line.startsWith("!");
         if (blacklist) {
            line = line.substring(1);
         }

         try {
            Class entry = stringToClass(line);
            if (entry != null) {
               if (blacklist) {
                  this.toggleBlacklist(entry);
               } else {
                  this.toggleWhitelist(entry);
               }
            }
         } catch (Exception var4) {
         }
      }
   }

   public static void interact(String username, ItemStack book, int id, EntityLivingBase entity, boolean sneaking) {
      getTargetHelper(username).interactWith(book, id, entity, sneaking);
   }

   private void interactWith(ItemStack book, int id, EntityLivingBase entity, boolean sneaking) {
      if (id == 0) {
         if (!(entity instanceof EntityPlayer)) {
            return;
         }

         byte playerPermissions = this.getPermissions(((EntityPlayer)entity).getName());
         if (sneaking) {
            if (playerPermissions > 0) {
               for (byte permission = 4; permission > 0; permission = (byte)(permission >> 1)) {
                  if ((permission & playerPermissions) > 0) {
                     this.remPermissions(((EntityPlayer)entity).getName(), permission);
                     this.save();
                     break;
                  }
               }
            }
         } else {
            for (byte permissionx = 1; permissionx <= 4; permissionx = (byte)(permissionx << 1)) {
               if ((permissionx & playerPermissions) == 0) {
                  this.addPermissions(((EntityPlayer)entity).getName(), permissionx);
                  this.save();
                  break;
               }
            }
         }
      } else if (id == 1) {
         if (sneaking) {
            this.toggleBlacklist(entity.getClass());
         } else {
            this.toggleWhitelist(entity.getClass());
         }

         this.save();
      }

      this.writeTo(book, id);
   }

   public static void fetchTargetHelpers(EntityPlayer player) {
      if (FMLCommonHandler.instance().getSide() == Side.SERVER && player instanceof EntityPlayerMP) {
         _UtilityMobs.CHANNEL.sendTo(new MessageFetchTargetHelper(), (EntityPlayerMP)player);

         for (Entry<String, TargetHelper> entry : TARGET_HELPERS.entrySet()) {
            if (entry.getKey() != null && !entry.getValue().destroyed()) {
               _UtilityMobs.CHANNEL.sendTo(new MessageTargetHelper(entry.getValue()), (EntityPlayerMP)player);
            }
         }
      }
   }

   private void updateTargetHelper() {
      if (FMLCommonHandler.instance().getSide() == Side.CLIENT) {
         if (FMLCommonHandler.instance().getMinecraftServerInstance() == null && this.owner != null && this.owner.equals(_UtilityMobs.proxy.getPlayer())) {
            _UtilityMobs.CHANNEL.sendToServer(new MessageTargetHelper(this));
         }
      } else {
         MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
         if (server != null) {
            for (WorldServer world : server.worlds) {
               for (Object entity : new ArrayList(world.playerEntities)) {
                  if (entity instanceof EntityPlayerMP && !this.owner.equals(((EntityPlayerMP)entity).getName())) {
                     _UtilityMobs.CHANNEL.sendTo(new MessageTargetHelper(this), (EntityPlayerMP)entity);
                  }
               }
            }
         }
      }
   }

   private static String classToString(Class entityClass) {
      String name = null;
      if (entityClass == EntityPlayer.class) {
         name = "Player";
      } else {
         try {
            name = classToName(entityClass);
         } catch (Exception var3) {
         }

         if (name == null) {
            name = entityClass.getName();
         }
      }

      return name;
   }

   private static Class stringToClass(String line) {
      Class entityClass = null;
      if (line.equals("Player")) {
         entityClass = EntityPlayer.class;
      } else {
         try {
            entityClass = com.electrifiedded.archaiclib.legacy.entity.LegacyEntityList.getClassFromName(line);
         } catch (Exception var4) {
         }

         if (entityClass == null) {
            try {
               entityClass = Class.forName(line);
            } catch (Exception var3) {
            }
         }
      }

      return entityClass;
   }

   private static String classToName(Class entityClass) {
      net.minecraftforge.fml.common.registry.EntityEntry e = net.minecraftforge.fml.common.registry.EntityRegistry.getEntry(entityClass);
      return e == null ? null : e.getName();
   }

   /** Owner name of an ownable entity (our golems store names; vanilla tameables store UUIDs). */
   public static String ownerName(Entity entity) {
      if (entity instanceof EntityUtilityGolem) {
         return ((EntityUtilityGolem)entity).getOwnerName();
      } else if (entity instanceof IEntityOwnable) {
         Entity o = ((IEntityOwnable)entity).getOwner();
         if (o instanceof EntityPlayer) return o.getName();
         java.util.UUID id = ((IEntityOwnable)entity).getOwnerId();
         return id == null ? "" : id.toString();
      }
      return "";
   }
}
