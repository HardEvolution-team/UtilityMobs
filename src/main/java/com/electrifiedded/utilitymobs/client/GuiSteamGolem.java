package com.electrifiedded.utilitymobs.client;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import com.electrifiedded.utilitymobs.golem.ContainerSteamGolem;
import com.electrifiedded.utilitymobs.golem.EntitySteamGolem;

public class GuiSteamGolem extends GuiContainer {
   public static final ResourceLocation TEXTURE = new ResourceLocation("utilitymobs", "textures/gui/guisteamgolem.png");
   private EntitySteamGolem steamGolem;

   public GuiSteamGolem(InventoryPlayer player, EntitySteamGolem golem) {
      super(new ContainerSteamGolem(player, golem));
      this.steamGolem = golem;
   }

   protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
      String s = this.steamGolem.getDisplayName().getUnformattedText();
      this.fontRenderer.drawString(s, this.xSize / 2 - this.fontRenderer.getStringWidth(s) / 2, 6, 4210752);
      this.fontRenderer.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      this.drawDefaultBackground();
      super.drawScreen(mouseX, mouseY, partialTicks);
      this.renderHoveredToolTip(mouseX, mouseY);
   }

   @Override
   protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(TEXTURE);
      int x = (this.width - this.xSize) / 2;
      int y = (this.height - this.ySize) / 2;
      this.drawTexturedModalRect(x, y, 0, 0, this.xSize, this.ySize);
      if (this.steamGolem.getBurningState()) {
         int fireSize = this.steamGolem.getBurnTimeRemainingScaled(13);
         this.drawTexturedModalRect(x + 80, y + 27 + 12 - fireSize, 176, 12 - fireSize, 14, fireSize + 1);
      }
   }
}
