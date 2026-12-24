package com.shioh.sengoku.client.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import com.shioh.sengoku.Constants;
import com.shioh.sengoku.screen.SakeBreweryMenu;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

@OnlyIn(Dist.CLIENT)
public class SakeBreweryScreen extends AbstractContainerScreen<SakeBreweryMenu> {
    private static final ResourceLocation BACKGROUND = Constants.ID("textures/gui/sake_brewery.png");

    public SakeBreweryScreen(SakeBreweryMenu menu, Inventory inv, Component c) {
        super(menu, inv, c);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    protected void renderBg(GuiGraphics gui, float partialTicks, int mouseX, int mouseY) {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        gui.blit(BACKGROUND, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
        SakeBreweryMenu menu = (SakeBreweryMenu)this.menu;
        if (menu != null) {
            int brewTime = menu.getBrewTime();
            int brewMax = 400;
            int maxBrewHeight = 24;
            int brewHeight = (int)((float)brewTime / brewMax * maxBrewHeight);
            if (brewHeight > 0) {
                int barX = this.leftPos + 112;
                int barTopY = this.topPos + 16;
                int fullHeight = 54;
                int drawHeight = (int)((float)brewTime / brewMax * fullHeight);
                int srcY = 0 + (fullHeight - drawHeight);
                int destY = barTopY + (fullHeight - drawHeight);
                gui.blit(BACKGROUND, barX, destY, 176, srcY, 16, drawHeight);
            }

            int fuelUses = menu.getFuelUses();
            int fuelMax = menu.getFuelMax();
            if (fuelMax > 0 && fuelUses > 0) {
                int barX = this.leftPos + 17;
                int barTopY = this.topPos + 35;
                int fullFuelH = 16;
                int drawH = (int)((float)fuelUses / fuelMax * fullFuelH);
                if (drawH > 0) {
                    int srcY = 0 + (fullFuelH - drawH);
                    int destY = barTopY + (fullFuelH - drawH);
                    gui.blit(BACKGROUND, barX, destY, 192, srcY, 16, drawH);
                }
            }
        }
    }

    public void render(GuiGraphics gui, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(gui, mouseX, mouseY, partialTicks);
        super.render(gui, mouseX, mouseY, partialTicks);
        this.renderTooltip(gui, mouseX, mouseY);
    }
}
