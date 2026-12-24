package com.shioh.sengoku.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import com.shioh.sengoku.Constants;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

@OnlyIn(Dist.CLIENT)
public class BoilingPotScreen extends AbstractContainerScreen<BoilingPotMenu> {
    private static final ResourceLocation BACKGROUND = Constants.ID("textures/gui/boiling_pot.png");

    public BoilingPotScreen(BoilingPotMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    protected void renderBg(GuiGraphics gui, float partialTicks, int mouseX, int mouseY) {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        gui.blit(BACKGROUND, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
        BoilingPotMenu m = (BoilingPotMenu)this.menu;
        if (m != null) {
            int litTime = m.getLitTime();
            int litDuration = m.getLitDuration();
            if (litTime > 0 && litDuration > 0) {
                int full = 14;
                int remaining = (int)((float)litTime / litDuration * full);
                if (remaining > 0) {
                    gui.blit(BACKGROUND, this.leftPos + 56, this.topPos + 36 + (full - remaining), 176, full - remaining, 14, remaining);
                }
            }

            int cook = m.getCookTime();
            int total = m.getCookTimeTotal();
            if (cook > 0 && total > 0) {
                int width = (int)((float)cook / total * 24.0F);
                if (width > 0) {
                    gui.blit(BACKGROUND, this.leftPos + 79, this.topPos + 35, 176, 14, width, 17);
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
