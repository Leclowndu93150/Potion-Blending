package com.leclowndu93150.potion_blending.client.screen;

import com.leclowndu93150.potion_blending.menu.PotionBlendingStandMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.BrewingStandScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

public class PotionBlendingStandScreen extends AbstractContainerScreen<PotionBlendingStandMenu> {
    private static final ResourceLocation FUEL_LENGTH_SPRITE = ResourceLocation.withDefaultNamespace("container/brewing_stand/fuel_length");
    private static final ResourceLocation BREW_PROGRESS_SPRITE = ResourceLocation.withDefaultNamespace("container/brewing_stand/brew_progress");
    private static final ResourceLocation BUBBLES_SPRITE = ResourceLocation.withDefaultNamespace("container/brewing_stand/bubbles");
    private static final ResourceLocation BREWING_STAND_LOCATION = ResourceLocation.fromNamespaceAndPath("potion_blending", "texture/gui/potion_blending_stand.png");
    private static final int[] BUBBLELENGTHS = new int[]{29, 24, 20, 16, 11, 6, 0};

    public PotionBlendingStandScreen(PotionBlendingStandMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    protected void init() {
        super.init();
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        this.renderTooltip(guiGraphics, mouseX, mouseY);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        String leftPart = "Potion";
        String rightPart = "Combiner";
        
        int slotX = 79;
        int slotWidth = 16;
        int spacing = 4;
        
        int leftWidth = this.font.width(leftPart);
        int rightX = slotX + slotWidth + spacing;
        int leftX = slotX - spacing - leftWidth;
        
        guiGraphics.drawString(this.font, leftPart, leftX, this.titleLabelY, 4210752, false);
        guiGraphics.drawString(this.font, rightPart, rightX, this.titleLabelY, 4210752, false);
        
        guiGraphics.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 4210752, false);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int i = (this.width - this.imageWidth) / 2;
        int j = (this.height - this.imageHeight) / 2;
        guiGraphics.blit(BREWING_STAND_LOCATION, i, j, 0, 0, this.imageWidth, this.imageHeight);
        
        int fuel = this.menu.getFuel();
        int fuelHeight = Mth.clamp((18 * fuel + 20 - 1) / 20, 0, 18);
        if (fuelHeight > 0) {
            guiGraphics.blitSprite(FUEL_LENGTH_SPRITE, 18, 4, 0, 0, i + 55, j + 64, fuelHeight, 4);
        }

        int brewTime = this.menu.getBrewTime();
        if (brewTime > 0) {
            int brewProgress = (int) (28.0F * (1.0F - (float) brewTime / 400.0F));
            if (brewProgress > 0) {
                guiGraphics.blitSprite(BREW_PROGRESS_SPRITE, 9, 28, 0, 0, i + 97, j + 35, 9, brewProgress);
            }

            brewProgress = BUBBLELENGTHS[brewTime / 2 % 7];
            if (brewProgress > 0) {
                guiGraphics.blitSprite(BUBBLES_SPRITE, 12, 29, 0, 29 - brewProgress, i + 58, j + 34 + 29 - brewProgress, 12, brewProgress);
            }
        }
    }
}
