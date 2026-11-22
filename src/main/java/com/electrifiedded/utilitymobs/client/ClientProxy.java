package com.electrifiedded.utilitymobs.client;

import com.electrifiedded.utilitymobs.CommonProxy;
import com.electrifiedded.utilitymobs.EntityGolemFishHook;
import com.electrifiedded.utilitymobs._UtilityMobs;
import com.electrifiedded.utilitymobs.animapi.IAnimatedEntity;
import com.electrifiedded.utilitymobs.block.EntityAnvilGolem;
import com.electrifiedded.utilitymobs.block.EntityBlockGolem;
import com.electrifiedded.utilitymobs.block.EntityChestGolem;
import com.electrifiedded.utilitymobs.block.EntityFurnaceGolem;
import com.electrifiedded.utilitymobs.block.EntityJukeboxGolem;
import com.electrifiedded.utilitymobs.block.EntityLanternGolem;
import com.electrifiedded.utilitymobs.client.model.ModelAnvilGolem;
import com.electrifiedded.utilitymobs.client.model.ModelBlockGolem;
import com.electrifiedded.utilitymobs.client.model.ModelChestGolem;
import com.electrifiedded.utilitymobs.client.model.ModelColossalGolem;
import com.electrifiedded.utilitymobs.client.model.ModelLargeGolem;
import com.electrifiedded.utilitymobs.client.model.ModelSkeletonGolem;
import com.electrifiedded.utilitymobs.client.model.ModelTurret;
import com.electrifiedded.utilitymobs.client.renderer.RenderGolem;
import com.electrifiedded.utilitymobs.client.renderer.RenderGolemFishHook;
import com.electrifiedded.utilitymobs.client.renderer.RenderGolemLiving;
import com.electrifiedded.utilitymobs.client.renderer.RenderStackGolem;
import com.electrifiedded.utilitymobs.colossal.EntityColossalGolem;
import com.electrifiedded.utilitymobs.golem.EntityLargeGolem;
import com.electrifiedded.utilitymobs.golem.EntityScarecrow;
import com.electrifiedded.utilitymobs.golem.EntityStackGolem;
import com.electrifiedded.utilitymobs.golem.EntitySteamGolem;
import com.electrifiedded.utilitymobs.golem.EntityStoneGolem;
import com.electrifiedded.utilitymobs.golem.EntityUtilityGolem;
import com.electrifiedded.utilitymobs.network.GuiHelper;
import com.electrifiedded.utilitymobs.network.MessageUseGolem;
import com.electrifiedded.utilitymobs.turret.EntityTurretGolem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.GuiRepair;
import net.minecraft.client.gui.inventory.GuiCrafting;
import net.minecraft.client.gui.inventory.GuiFurnace;
import net.minecraft.client.model.ModelZombie;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemRecord;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class ClientProxy extends CommonProxy {
   private int packetCooldown;

   @Override
   public String getPlayer() {
      EntityPlayerSP p = Minecraft.getMinecraft().player;
      return p == null ? null : p.getName();
   }

   /** Most specific class first: RenderManager looks up the exact class, then walks superclasses. */
   @Override
   public void preInit() {
      RenderingRegistry.registerEntityRenderingHandler(EntityGolemFishHook.class, RenderGolemFishHook::new);
      RenderingRegistry.registerEntityRenderingHandler(EntityUtilityGolem.class, m -> new RenderGolem(m));
      RenderingRegistry.registerEntityRenderingHandler(EntityLargeGolem.class, m -> new RenderGolemLiving<EntityLargeGolem>(m, new ModelLargeGolem(), 0.5F, 1.0F, true));
      RenderingRegistry.registerEntityRenderingHandler(EntityStackGolem.class, RenderStackGolem::new);
      RenderingRegistry.registerEntityRenderingHandler(EntityScarecrow.class, m -> new RenderGolem(m, new ModelSkeletonGolem()));
      RenderingRegistry.registerEntityRenderingHandler(EntityStoneGolem.class, m -> new RenderGolem(m, new ModelZombie(0.0F, true)));
      RenderingRegistry.registerEntityRenderingHandler(EntityTurretGolem.class, m -> new RenderGolemLiving<EntityTurretGolem>(m, new ModelTurret(), 0.5F));
      RenderingRegistry.registerEntityRenderingHandler(EntityBlockGolem.class, m -> new RenderGolemLiving<EntityBlockGolem>(m, new ModelBlockGolem(), 0.5F));
      RenderingRegistry.registerEntityRenderingHandler(EntityAnvilGolem.class, m -> new RenderGolemLiving<EntityAnvilGolem>(m, new ModelAnvilGolem(), 0.5F));
      RenderingRegistry.registerEntityRenderingHandler(EntityChestGolem.class, m -> new RenderGolemLiving<EntityChestGolem>(m, new ModelChestGolem(), 0.5F));
      RenderingRegistry.registerEntityRenderingHandler(EntityColossalGolem.class, m -> new RenderGolemLiving<EntityColossalGolem>(m, new ModelColossalGolem(), 1.0F, 1.35F, true));
   }

   @Override
   public Object getClientGui(int id, EntityPlayer player, Entity entity) {
      switch (id) {
         case GuiHelper.CUSTOM:
            if (entity instanceof EntitySteamGolem) {
               return new GuiSteamGolem(player.inventory, (EntitySteamGolem)entity);
            }
            return entity instanceof EntityLanternGolem
               ? new GuiGenericInventory(
                  new com.electrifiedded.utilitymobs.block.ContainerLanternGolem(player.inventory, (EntityLanternGolem)entity),
                  (IInventory)entity,
                  GuiGenericInventory.TEXTURE_DISPENSER
               )
               : null;
         case GuiHelper.ANVIL:
            return entity == null ? null : new GuiRepair(player.inventory, player.world);
         case GuiHelper.FURNACE:
            return entity instanceof EntityFurnaceGolem ? new GuiFurnace(player.inventory, (EntityFurnaceGolem)entity) : null;
         case GuiHelper.WORKBENCH:
            return entity == null ? null : new GuiCrafting(player.inventory, player.world, new BlockPos(entity));
         default:
            return null;
      }
   }

   @Override
   public void handleAnim(int entityId, int animId) {
      Minecraft mc = Minecraft.getMinecraft();
      mc.addScheduledTask(() -> {
         if (mc.world == null) {
            return;
         }
         Entity e = mc.world.getEntityByID(entityId);
         if (e instanceof IAnimatedEntity && animId != -1) {
            IAnimatedEntity entity = (IAnimatedEntity)e;
            entity.setAnimID(animId);
            if (animId == 0) {
               entity.setAnimTick(0);
            }
         }
      });
   }

   @Override
   public void playRecordGolem(EntityJukeboxGolem golem, String record) {
      if (!"".equals(record)) {
         try {
            Minecraft client = Minecraft.getMinecraft();
            Item item = Item.REGISTRY.getObject(new ResourceLocation(record));
            if (item instanceof ItemRecord) {
               ItemRecord itemRecord = (ItemRecord)item;
               client.ingameGUI.setRecordPlayingMessage(itemRecord.getRecordNameLocal());
               client.getSoundHandler().playSound(new MovingSoundRecord(golem, record, itemRecord.getSound()));
            }
         } catch (Exception var8) {
            _UtilityMobs.console("[WARNING] Unable to play record \"", record, "\" in record golem!");
            var8.printStackTrace();
         }
      }
   }

   @Override
   public void handleClientTick() {
      if (this.packetCooldown > 0) {
         this.packetCooldown--;
      } else {
         EntityPlayerSP player = Minecraft.getMinecraft().player;
         if (player != null
            && player.movementInput != null
            && player.movementInput.jump
            && player.getRidingEntity() instanceof EntityColossalGolem
            && ((EntityColossalGolem)player.getRidingEntity()).getAnimID() == 0) {
            this.packetCooldown = 20;
            _UtilityMobs.CHANNEL.sendToServer(new MessageUseGolem());
         }
      }
   }
}
