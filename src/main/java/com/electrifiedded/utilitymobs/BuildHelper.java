package com.electrifiedded.utilitymobs;

import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import java.util.ArrayList;
import java.util.HashSet;
import net.minecraft.block.Block;
import com.electrifiedded.archaiclib.legacy.world.LegacyWorld;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.monster.EntityGolem;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.monster.EntitySnowman;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySkull;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import com.electrifiedded.utilitymobs.block.EntityAnvilGolem;
import com.electrifiedded.utilitymobs.block.EntityChestEnderGolem;
import com.electrifiedded.utilitymobs.block.EntityChestGolem;
import com.electrifiedded.utilitymobs.block.EntityChestTrappedGolem;
import com.electrifiedded.utilitymobs.block.EntityContainerGolem;
import com.electrifiedded.utilitymobs.block.EntityFurnaceGolem;
import com.electrifiedded.utilitymobs.block.EntityJukeboxGolem;
import com.electrifiedded.utilitymobs.block.EntityLanternGolem;
import com.electrifiedded.utilitymobs.block.EntityWorkbenchGolem;
import com.electrifiedded.utilitymobs.colossal.EntityArmorColossus;
import com.electrifiedded.utilitymobs.colossal.EntityObsidianColossus;
import com.electrifiedded.utilitymobs.colossal.EntityStoneColossus;
import com.electrifiedded.utilitymobs.event.BlockEvent;
import com.electrifiedded.utilitymobs.golem.EntityArmorGolem;
import com.electrifiedded.utilitymobs.golem.EntityBoundSoul;
import com.electrifiedded.utilitymobs.golem.EntityGildedGolem;
import com.electrifiedded.utilitymobs.golem.EntityMelonGolem;
import com.electrifiedded.utilitymobs.golem.EntityObsidianGolem;
import com.electrifiedded.utilitymobs.golem.EntityScarecrow;
import com.electrifiedded.utilitymobs.golem.EntitySteamGolem;
import com.electrifiedded.utilitymobs.golem.EntityStoneGolem;
import com.electrifiedded.utilitymobs.golem.EntityStoneLargeGolem;
import com.electrifiedded.utilitymobs.golem.EntityUMIronGolem;
import com.electrifiedded.utilitymobs.golem.EntityUMSnowGolem;
import com.electrifiedded.utilitymobs.golem.EntityUtilityGolem;
import com.electrifiedded.utilitymobs.turret.EntityBrickTurret;
import com.electrifiedded.utilitymobs.turret.EntityFireTurret;
import com.electrifiedded.utilitymobs.turret.EntityFireballTurret;
import com.electrifiedded.utilitymobs.turret.EntityGatlingTurret;
import com.electrifiedded.utilitymobs.turret.EntityGhastTurret;
import com.electrifiedded.utilitymobs.turret.EntityKillerTurret;
import com.electrifiedded.utilitymobs.turret.EntityObsidianTurret;
import com.electrifiedded.utilitymobs.turret.EntityShotgunTurret;
import com.electrifiedded.utilitymobs.turret.EntitySniperTurret;
import com.electrifiedded.utilitymobs.turret.EntitySnowTurret;
import com.electrifiedded.utilitymobs.turret.EntityStoneTurret;
import com.electrifiedded.utilitymobs.turret.EntityVolleyTurret;

public class BuildHelper {
   public final HashSet<String> clickingBlock = new HashSet<>();

   public BuildHelper() {
      MinecraftForge.EVENT_BUS.register(this);
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
      EntityPlayer player = event.getEntityPlayer();
      if (event.getHand() != net.minecraft.util.EnumHand.MAIN_HAND) {
         return;
      }
      if (player.world.getBlockState(event.getPos()).getBlock() != Blocks.CRAFTING_TABLE) {
         BookHelper.checkBook(player);
      }

      if (!player.world.isRemote) {
         net.minecraft.util.math.BlockPos p = event.getFace() == null ? event.getPos() : event.getPos().offset(event.getFace());
         new BlockEvent(player, p.getX(), p.getY(), p.getZ());
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
      if (event.getHand() == net.minecraft.util.EnumHand.MAIN_HAND) {
         BookHelper.checkBook(event.getEntityPlayer());
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
      if (event.getHand() == net.minecraft.util.EnumHand.MAIN_HAND && event.getTarget() instanceof EntityLivingBase
         && BookHelper.interact(event.getEntityPlayer(), (EntityLivingBase)event.getTarget())) {
         event.setCanceled(true);
         event.setCancellationResult(net.minecraft.util.EnumActionResult.SUCCESS);
      }
   }

   public static boolean place(World world, EntityPlayer player, boolean holdingGolemHead, int x, int y, int z) {
      Block block = LegacyWorld.getBlock(world, x, y, z);
      if (block == Blocks.PUMPKIN || block == Blocks.LIT_PUMPKIN) {
         return placeGolem(world, player, x, y, z);
      } else if (block == Blocks.DISPENSER) {
         return placeTurret(world, player, x, y, z);
      } else if (block == Blocks.SKULL) {
         switch (getSkullType(world, x, y, z)) {
            case 0:
               return placeBlock(world, player, x, y, z);
            case 1:
               return placeHostile(world, player, x, y, z);
            case 2:
            case 3:
            default:
               return false;
            case 4:
               return placeColossal(world, player, x, y, z);
         }
      } else {
         return holdingGolemHead ? replaceGolem(world, player, x, y, z) : false;
      }
   }

   public static int getSkullType(World world, int x, int y, int z) {
      try {
         return ((TileEntitySkull)LegacyWorld.getTileEntity(world, x, y, z)).getSkullType();
      } catch (Exception var5) {
         return -1;
      }
   }

   public static boolean placeGolem(World world, EntityPlayer player, int x, int y, int z) {
      if (!Properties.getBoolean("golems", "_all")) {
         return false;
      } else {
         Block top = LegacyWorld.getBlock(world, x, y - 1, z);
         Block bottom = LegacyWorld.getBlock(world, x, y - 2, z);
         Block armLX = LegacyWorld.getBlock(world, x - 1, y - 1, z);
         Block armRX = LegacyWorld.getBlock(world, x + 1, y - 1, z);
         Block armLZ = LegacyWorld.getBlock(world, x, y - 1, z - 1);
         Block armRZ = LegacyWorld.getBlock(world, x, y - 1, z + 1);
         String owner = null;
         if (player != null) {
            owner = player.getName();
         }

         if (top == Blocks.COBBLESTONE && bottom == Blocks.COBBLESTONE) {
            boolean xAxis = armLX == Blocks.COBBLESTONE && armRX == Blocks.COBBLESTONE;
            boolean zAxis = armLZ == Blocks.COBBLESTONE && armRZ == Blocks.COBBLESTONE;
            if (!Properties.getBoolean("golems", "StoneLargeGolem")) {
               xAxis = false;
               zAxis = false;
            }

            if (xAxis || zAxis) {
               EntityUtilityGolem golem = new EntityStoneLargeGolem(world);
               golem.setOwner(owner);
               init(golem, world, x, y, z);
               removeLarge(world, xAxis, x, y, z);
               particleEffect(world, "snowballpoof", x, y, z);
               return true;
            } else if (!Properties.getBoolean("golems", "StoneGolem")) {
               return false;
            } else {
               EntityUtilityGolem golem = new EntityStoneGolem(world);
               golem.setOwner(owner);
               init(golem, world, x, y, z);
               removeStandard(world, x, y, z);
               particleEffect(world, "snowshovel", x, y, z);
               return true;
            }
         } else if ((top == Blocks.FURNACE || top == Blocks.LIT_FURNACE) && bottom == Blocks.COBBLESTONE) {
            if (!Properties.getBoolean("golems", "SteamGolem")) {
               return false;
            } else {
               boolean xAxisx = armLX == Blocks.COBBLESTONE && armRX == Blocks.COBBLESTONE;
               boolean zAxisx = armLZ == Blocks.COBBLESTONE && armRZ == Blocks.COBBLESTONE;
               if (!xAxisx && !zAxisx) {
                  return false;
               } else {
                  EntityUtilityGolem golem = new EntitySteamGolem(world);
                  golem.setOwner(owner);
                  init(golem, world, x, y, z);
                  removeLarge(world, xAxisx, x, y, z);
                  particleEffect(world, "largesmoke", x, y, z);
                  return true;
               }
            }
         } else if (top == Blocks.IRON_BLOCK && bottom == Blocks.IRON_BLOCK) {
            if ((armLX != Blocks.IRON_BLOCK || armRX != Blocks.IRON_BLOCK) && (armLZ != Blocks.IRON_BLOCK || armRZ != Blocks.IRON_BLOCK)) {
               if (!Properties.getBoolean("golems", "ArmorGolem")) {
                  return false;
               } else {
                  EntityUtilityGolem golem = new EntityArmorGolem(world);
                  golem.setOwner(owner);
                  init(golem, world, x, y, z);
                  removeStandard(world, x, y, z);
                  particleEffect(world, "snowballpoof", x, y, z);
                  return true;
               }
            } else {
               return false;
            }
         } else if (Properties.getBoolean("golems", "Scarecrow") && top == Blocks.WOOL && bottom == Blocks.OAK_FENCE) {
            boolean xAxisx = armLX == Blocks.OAK_FENCE && armRX == Blocks.OAK_FENCE;
            boolean zAxisx = armLZ == Blocks.OAK_FENCE && armRZ == Blocks.OAK_FENCE;
            if (!xAxisx && !zAxisx) {
               return false;
            } else {
               EntityUtilityGolem golem = new EntityScarecrow(world);
               golem.setOwner(owner);
               init(golem, world, x, y, z);
               removeLarge(world, xAxisx, x, y, z);
               particleEffect(world, "snowballpoof", x, y, z);
               return true;
            }
         } else if (top == Blocks.GOLD_BLOCK && bottom == Blocks.GOLD_BLOCK) {
            if (!Properties.getBoolean("golems", "GildedGolem")) {
               return false;
            } else {
               EntityUtilityGolem golem = new EntityGildedGolem(world);
               golem.setOwner(owner);
               init(golem, world, x, y, z);
               removeStandard(world, x, y, z);
               particleEffect(world, "crit", x, y, z);
               return true;
            }
         } else if (top == Blocks.MELON_BLOCK && bottom == Blocks.MELON_BLOCK) {
            if (!Properties.getBoolean("golems", "MelonGolem")) {
               return false;
            } else {
               EntityUtilityGolem golem = new EntityMelonGolem(world);
               golem.setOwner(owner);
               init(golem, world, x, y, z);
               removeStandard(world, x, y, z);
               particleEffect(world, "snowballpoof", x, y, z);
               return true;
            }
         } else if (top == Blocks.SOUL_SAND && bottom == Blocks.SOUL_SAND) {
            if (!Properties.getBoolean("golems", "BoundSoul")) {
               return false;
            } else {
               EntityUtilityGolem golem = new EntityBoundSoul(world);
               golem.setOwner(owner);
               init(golem, world, x, y, z);
               removeStandard(world, x, y, z);
               particleEffect(world, "magicCrit", x, y, z);
               return true;
            }
         } else if (top != Blocks.OBSIDIAN || bottom != Blocks.OBSIDIAN) {
            return false;
         } else if (!Properties.getBoolean("golems", "ObsidianGolem")) {
            return false;
         } else {
            boolean xAxisx = armLX == Blocks.OBSIDIAN && armRX == Blocks.OBSIDIAN;
            boolean zAxisx = armLZ == Blocks.OBSIDIAN && armRZ == Blocks.OBSIDIAN;
            if (!xAxisx && !zAxisx) {
               return false;
            } else {
               EntityUtilityGolem golem = new EntityObsidianGolem(world);
               golem.setOwner(owner);
               init(golem, world, x, y, z);
               removeLarge(world, xAxisx, x, y, z);
               particleEffect(world, "magicCrit", x, y, z);
               return true;
            }
         }
      }
   }

   public static boolean placeTurret(World world, EntityPlayer player, int x, int y, int z) {
      if (!Properties.getBoolean("turrets", "_all")) {
         return false;
      } else {
         Block top = LegacyWorld.getBlock(world, x, y - 1, z);
         if (top != Blocks.OAK_FENCE && top != Blocks.NETHER_BRICK_FENCE) {
            return false;
         } else {
            Block bottom = LegacyWorld.getBlock(world, x, y - 2, z);
            String owner = null;
            if (player != null) {
               owner = player.getName();
            }

            if (bottom == Blocks.COBBLESTONE) {
               if (!Properties.getBoolean("turrets", "StoneTurret")) {
                  return false;
               } else {
                  EntityUtilityGolem golem = new EntityStoneTurret(world);
                  golem.setOwner(owner);
                  init(golem, world, x, y, z);
                  removeStandard(world, x, y, z);
                  particleEffect(world, "snowballpoof", x, y, z);
                  return true;
               }
            } else if (bottom == Blocks.SNOW) {
               if (!Properties.getBoolean("turrets", "SnowTurret")) {
                  return false;
               } else {
                  EntityUtilityGolem golem = new EntitySnowTurret(world);
                  golem.setOwner(owner);
                  init(golem, world, x, y, z);
                  removeStandard(world, x, y, z);
                  particleEffect(world, "snowballpoof", x, y, z);
                  return true;
               }
            } else if (bottom == Blocks.STONEBRICK) {
               if (!Properties.getBoolean("turrets", "BrickTurret")) {
                  return false;
               } else {
                  EntityUtilityGolem golem = new EntityBrickTurret(world);
                  golem.setOwner(owner);
                  init(golem, world, x, y, z);
                  removeStandard(world, x, y, z);
                  particleEffect(world, "snowballpoof", x, y, z);
                  return true;
               }
            } else if (bottom == Blocks.GOLD_BLOCK) {
               if (!Properties.getBoolean("turrets", "GatlingTurret")) {
                  return false;
               } else {
                  EntityUtilityGolem golem = new EntityGatlingTurret(world);
                  golem.setOwner(owner);
                  init(golem, world, x, y, z);
                  removeStandard(world, x, y, z);
                  particleEffect(world, "snowballpoof", x, y, z);
                  return true;
               }
            } else if (bottom == Blocks.IRON_BLOCK) {
               if (!Properties.getBoolean("turrets", "ShotgunTurret")) {
                  return false;
               } else {
                  EntityUtilityGolem golem = new EntityShotgunTurret(world);
                  golem.setOwner(owner);
                  init(golem, world, x, y, z);
                  removeStandard(world, x, y, z);
                  particleEffect(world, "snowballpoof", x, y, z);
                  return true;
               }
            } else if (bottom == Blocks.LAPIS_BLOCK) {
               if (!Properties.getBoolean("turrets", "SniperTurret")) {
                  return false;
               } else {
                  EntityUtilityGolem golem = new EntitySniperTurret(world);
                  golem.setOwner(owner);
                  init(golem, world, x, y, z);
                  removeStandard(world, x, y, z);
                  particleEffect(world, "snowballpoof", x, y, z);
                  return true;
               }
            } else if (bottom == Blocks.REDSTONE_BLOCK) {
               if (!Properties.getBoolean("turrets", "FireTurret")) {
                  return false;
               } else {
                  EntityUtilityGolem golem = new EntityFireTurret(world);
                  golem.setOwner(owner);
                  init(golem, world, x, y, z);
                  removeStandard(world, x, y, z);
                  particleEffect(world, "snowballpoof", x, y, z);
                  return true;
               }
            } else if (bottom == Blocks.NETHERRACK) {
               if (!Properties.getBoolean("turrets", "FireballTurret")) {
                  return false;
               } else {
                  EntityUtilityGolem golem = new EntityFireballTurret(world);
                  golem.setOwner(owner);
                  init(golem, world, x, y, z);
                  removeStandard(world, x, y, z);
                  particleEffect(world, "snowballpoof", x, y, z);
                  return true;
               }
            } else if (top == Blocks.NETHER_BRICK_FENCE && bottom == Blocks.NETHER_BRICK) {
               if (!Properties.getBoolean("turrets", "GhastTurret")) {
                  return false;
               } else {
                  EntityUtilityGolem golem = new EntityGhastTurret(world);
                  golem.setOwner(owner);
                  init(golem, world, x, y, z);
                  removeStandard(world, x, y, z);
                  particleEffect(world, "snowballpoof", x, y, z);
                  return true;
               }
            } else if (bottom == Blocks.EMERALD_BLOCK) {
               if (!Properties.getBoolean("turrets", "VolleyTurret")) {
                  return false;
               } else {
                  EntityUtilityGolem golem = new EntityVolleyTurret(world);
                  golem.setOwner(owner);
                  init(golem, world, x, y, z);
                  removeStandard(world, x, y, z);
                  particleEffect(world, "snowballpoof", x, y, z);
                  return true;
               }
            } else if (bottom == Blocks.DIAMOND_BLOCK) {
               if (!Properties.getBoolean("turrets", "KillerTurret")) {
                  return false;
               } else {
                  EntityUtilityGolem golem = new EntityKillerTurret(world);
                  golem.setOwner(owner);
                  init(golem, world, x, y, z);
                  removeStandard(world, x, y, z);
                  particleEffect(world, "snowballpoof", x, y, z);
                  return true;
               }
            } else if (top != Blocks.NETHER_BRICK_FENCE || bottom != Blocks.OBSIDIAN) {
               return false;
            } else if (!Properties.getBoolean("turrets", "ObsidianTurret")) {
               return false;
            } else {
               EntityUtilityGolem golem = new EntityObsidianTurret(world);
               golem.setOwner(owner);
               init(golem, world, x, y, z);
               removeStandard(world, x, y, z);
               particleEffect(world, "snowballpoof", x, y, z);
               return true;
            }
         }
      }
   }

   public static boolean placeBlock(World world, EntityPlayer player, int x, int y, int z) {
      if (!Properties.getBoolean("blocks", "_all")) {
         return false;
      } else {
         Block block = LegacyWorld.getBlock(world, x, y - 1, z);
         String owner = null;
         if (player != null) {
            owner = player.getName();
         }

         if (block == Blocks.CRAFTING_TABLE) {
            if (!Properties.getBoolean("blocks", "WorkbenchGolem")) {
               return false;
            } else {
               EntityUtilityGolem golem = new EntityWorkbenchGolem(world);
               golem.setOwner(owner);
               golem.sitAI.sit = true;
               init(golem, world, x, y + 1, z);
               removeShort(world, x, y, z);
               particleEffect(world, "snowballpoof", x, y, z);
               return true;
            }
         } else if (block == Blocks.LIT_PUMPKIN) {
            if (!Properties.getBoolean("blocks", "LanternGolem")) {
               return false;
            } else {
               EntityUtilityGolem golem = new EntityLanternGolem(world);
               golem.setOwner(owner);
               golem.sitAI.sit = true;
               init(golem, world, x, y + 1, z);
               removeShort(world, x, y, z);
               particleEffect(world, "snowballpoof", x, y, z);
               return true;
            }
         } else if (block == Blocks.CHEST) {
            if (!Properties.getBoolean("blocks", "ChestGolem")) {
               return false;
            } else {
               EntityUtilityGolem golem = new EntityChestGolem(world);
               golem.setOwner(owner);
               getContents(world, (EntityContainerGolem)golem, x, y - 1, z);
               golem.sitAI.sit = true;
               init(golem, world, x, y + 1, z);
               removeShort(world, x, y, z);
               particleEffect(world, "snowballpoof", x, y, z);
               return true;
            }
         } else if (block == Blocks.TRAPPED_CHEST) {
            if (!Properties.getBoolean("blocks", "ChestTrappedGolem")) {
               return false;
            } else {
               EntityUtilityGolem golem = new EntityChestTrappedGolem(world);
               golem.setOwner(owner);
               getContents(world, (EntityContainerGolem)golem, x, y - 1, z);
               golem.sitAI.sit = true;
               init(golem, world, x, y + 1, z);
               removeShort(world, x, y, z);
               particleEffect(world, "snowballpoof", x, y, z);
               return true;
            }
         } else if (block == Blocks.ENDER_CHEST) {
            if (!Properties.getBoolean("blocks", "ChestEnderGolem")) {
               return false;
            } else {
               EntityUtilityGolem golem = new EntityChestEnderGolem(world);
               golem.setOwner(owner);
               getContents(world, (EntityContainerGolem)golem, x, y - 1, z);
               golem.sitAI.sit = true;
               init(golem, world, x, y + 1, z);
               removeShort(world, x, y, z);
               particleEffect(world, "snowballpoof", x, y, z);
               return true;
            }
         } else if (block != Blocks.FURNACE && block != Blocks.LIT_FURNACE) {
            if (block == Blocks.ANVIL) {
               if (!Properties.getBoolean("blocks", "AnvilGolem")) {
                  return false;
               } else {
                  int damage = world.getBlockState(LegacyWorld.pos(x, y - 1, z)).getValue(net.minecraft.block.BlockAnvil.DAMAGE);
                  EntityUtilityGolem golem = new EntityAnvilGolem(world);
                  golem.setOwner(owner);
                  ((EntityAnvilGolem)golem).setDamage(damage);
                  getContents(world, (EntityContainerGolem)golem, x, y - 1, z);
                  golem.sitAI.sit = true;
                  init(golem, world, x, y + 1, z);
                  removeShort(world, x, y, z);
                  particleEffect(world, "snowballpoof", x, y, z);
                  return true;
               }
            } else if (block != Blocks.JUKEBOX) {
               return false;
            } else if (!Properties.getBoolean("blocks", "JukeboxGolem")) {
               return false;
            } else {
               EntityUtilityGolem golem = new EntityJukeboxGolem(world);
               golem.setOwner(owner);
               golem.sitAI.sit = true;
               init(golem, world, x, y + 1, z);
               removeShort(world, x, y, z);
               particleEffect(world, "snowballpoof", x, y, z);
               return true;
            }
         } else if (!Properties.getBoolean("blocks", "FurnaceGolem")) {
            return false;
         } else {
            EntityUtilityGolem golem = new EntityFurnaceGolem(world);
            golem.setOwner(owner);
            getContents(world, (EntityContainerGolem)golem, x, y - 1, z);
            golem.sitAI.sit = true;
            init(golem, world, x, y + 1, z);
            removeShort(world, x, y, z);
            particleEffect(world, "snowballpoof", x, y, z);
            return true;
         }
      }
   }

   public static boolean placeHostile(World world, EntityPlayer player, int x, int y, int z) {
      if (!Properties.getBoolean("hostiles", "_all")) {
         return false;
      } else {
         Block top = LegacyWorld.getBlock(world, x, y - 1, z);
         Block bottom = LegacyWorld.getBlock(world, x, y - 2, z);
         String owner = null;
         if (player != null) {
            owner = player.getName();
         }

         return false;
      }
   }

   public static boolean placeColossal(World world, EntityPlayer player, int x, int y, int z) {
      if (!Properties.getBoolean("colossals", "_all")) {
         return false;
      } else {
         int[] xOff = new int[]{-1, 1, 0, 0};
         int[] zOff = new int[]{0, 0, -1, 1};
         String owner = null;
         if (player != null) {
            owner = player.getName();
         }

         int direction = checkColossal(world, Blocks.COBBLESTONE, x, y, z);
         if (direction >= 0) {
            if (!Properties.getBoolean("colossals", "StoneColossus")) {
               return false;
            } else {
               EntityUtilityGolem golem = new EntityStoneColossus(world);
               golem.setOwner(owner);
               init(golem, world, x + xOff[direction], y - 1, z + zOff[direction]);
               removeColossal(world, direction, x, y, z);
               particleEffect(world, "crit", x, y, z);
               return true;
            }
         } else {
            direction = checkColossal(world, Blocks.OBSIDIAN, x, y, z);
            if (direction >= 0) {
               if (!Properties.getBoolean("colossals", "ObsidianColossus")) {
                  return false;
               } else {
                  EntityUtilityGolem golem = new EntityObsidianColossus(world);
                  golem.setOwner(owner);
                  init(golem, world, x + xOff[direction], y - 1, z + zOff[direction]);
                  removeColossal(world, direction, x, y, z);
                  particleEffect(world, "crit", x, y, z);
                  return true;
               }
            } else {
               direction = checkColossal(world, Blocks.IRON_BLOCK, x, y, z);
               if (direction >= 0) {
                  if (!Properties.getBoolean("colossals", "ArmorColossus")) {
                     return false;
                  } else {
                     EntityUtilityGolem golem = new EntityArmorColossus(world);
                     golem.setOwner(owner);
                     init(golem, world, x + xOff[direction], y - 1, z + zOff[direction]);
                     removeColossal(world, direction, x, y, z);
                     particleEffect(world, "crit", x, y, z);
                     return true;
                  }
               } else {
                  return false;
               }
            }
         }
      }
   }

   public static boolean replaceGolem(World world, EntityPlayer player, int x, int y, int z) {
      if (!Properties.getBoolean("golems", "_all")) {
         return false;
      } else {
         String owner = null;
         if (player != null) {
            owner = player.getName();
         }

         for (Object entity : new ArrayList(world.loadedEntityList)) {
            if (entity instanceof EntityGolem) {
               EntityGolem golem = (EntityGolem)entity;
               if (golem.posY == y - 1.95 && golem.posX == x + 0.5 && golem.posZ == z + 0.5) {
                  if (golem instanceof EntityIronGolem && ((EntityIronGolem)golem).isPlayerCreated()) {
                     if (!Properties.getBoolean("golems", "UMIronGolem")) {
                        return false;
                     }

                     EntityUtilityGolem newGolem = new EntityUMIronGolem(world);
                     newGolem.setOwner(owner);
                     init(newGolem, world, x, y, z);
                     golem.setDead();
                     return true;
                  }

                  if (golem instanceof EntitySnowman) {
                     if (!Properties.getBoolean("golems", "UMSnowGolem")) {
                        return false;
                     }

                     EntityUtilityGolem newGolem = new EntityUMSnowGolem(world);
                     newGolem.setOwner(owner);
                     init(newGolem, world, x, y, z);
                     golem.setDead();
                     return true;
                  }
               }
            }
         }

         return false;
      }
   }

   public static void init(EntityUtilityGolem golem, World world, int x, int y, int z) {
      golem.setLocationAndAngles(x + 0.5, y - 1.95, z + 0.5, 0.0F, 0.0F);
      golem.onInitialSpawn(world.getDifficultyForLocation(new net.minecraft.util.math.BlockPos(golem)), (IEntityLivingData)null);
      world.spawnEntity(golem);
   }

   public static int checkColossal(World world, Block block, int x, int y, int z) {
      boolean failedXn = false;
      boolean failedXp = false;
      boolean failedZn = false;
      boolean failedZp = false;

      for (int i = -2; i <= 2; i++) {
         for (int j = 0; j >= -3; j--) {
            if ((j >= -1 || i != -2 && i != 2) && (j != -3 || i != 0)) {
               if (!failedXn && LegacyWorld.getBlock(world, x - 1, y + j, z + i) != block) {
                  failedXn = true;
               }

               if (!failedXp && LegacyWorld.getBlock(world, x + 1, y + j, z + i) != block) {
                  failedXp = true;
               }

               if (!failedZn && LegacyWorld.getBlock(world, x + i, y + j, z - 1) != block) {
                  failedZn = true;
               }

               if (!failedZp && LegacyWorld.getBlock(world, x + i, y + j, z + 1) != block) {
                  failedZp = true;
               }
            }
         }
      }

      if (!failedXn) {
         return 0;
      } else if (!failedXp) {
         return 1;
      } else if (!failedZn) {
         return 2;
      } else {
         return !failedZp ? 3 : -1;
      }
   }

   public static void removeColossal(World world, int direction, int x, int y, int z) {
      removeBlock(world, x, y, z);

      for (int i = -2; i <= 2; i++) {
         for (int j = 0; j >= -3; j--) {
            if ((j >= -1 || i != -2 && i != 2) && (j != -3 || i != 0)) {
               switch (direction) {
                  case 0:
                     removeBlock(world, x - 1, y + j, z + i);
                     break;
                  case 1:
                     removeBlock(world, x + 1, y + j, z + i);
                     break;
                  case 2:
                     removeBlock(world, x + i, y + j, z - 1);
                     break;
                  case 3:
                     removeBlock(world, x + i, y + j, z + 1);
               }
            }
         }
      }
   }

   public static void removeBlock(World world, int x, int y, int z) {
      world.setBlockState(LegacyWorld.pos(x, y, z), Blocks.AIR.getDefaultState(), 2);
   }

   public static void removeShort(World world, int x, int y, int z) {
      removeBlock(world, x, y, z);
      removeBlock(world, x, y - 1, z);
   }

   public static void removeStandard(World world, int x, int y, int z) {
      removeBlock(world, x, y, z);
      removeBlock(world, x, y - 1, z);
      removeBlock(world, x, y - 2, z);
   }

   public static void removeLarge(World world, boolean xAxis, int x, int y, int z) {
      removeStandard(world, x, y, z);
      if (xAxis) {
         removeBlock(world, x - 1, y - 1, z);
         removeBlock(world, x + 1, y - 1, z);
      } else {
         removeBlock(world, x, y - 1, z - 1);
         removeBlock(world, x, y - 1, z + 1);
      }
   }

   public static void getContents(World world, EntityContainerGolem golem, int x, int y, int z) {
      TileEntity tileEntity = LegacyWorld.getTileEntity(world, x, y, z);
      if (tileEntity != null) {
         NBTTagCompound tag = new NBTTagCompound();
         tileEntity.writeToNBT(tag);
         golem.takeContentsFromNBT(tag);
         tileEntity.readFromNBT(tag);
      }
   }

   public static void particleEffect(World world, String particle, int x, int y, int z) {
      int i = 120;

      while (i-- > 0) {
         com.electrifiedded.archaiclib.legacy.world.LegacyParticles.spawnBroadcast(world,
            particle, x + world.rand.nextDouble(), y - 2 + world.rand.nextDouble() * 2.5, z + world.rand.nextDouble(), 0.0, 0.0, 0.0
         );
      }
   }
}
