package com.leclowndu93150.potion_blending;

import com.leclowndu93150.potion_blending.block.ModBlockEntities;
import com.leclowndu93150.potion_blending.block.ModBlocks;
import com.leclowndu93150.potion_blending.block.ModMenuTypes;
import com.leclowndu93150.potion_blending.client.PotionBlendingStandColors;
import com.leclowndu93150.potion_blending.client.renderer.PotionBlendingStandRenderer;
import com.leclowndu93150.potion_blending.client.screen.PotionBlendingStandScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;

public class PotionBlendingClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        MenuScreens.register(ModMenuTypes.POTION_BLENDING_STAND.get(), PotionBlendingStandScreen::new);
        BlockEntityRenderers.register(ModBlockEntities.POTION_BLENDING_STAND.get(), PotionBlendingStandRenderer::new);
        ColorProviderRegistry.BLOCK.register(new PotionBlendingStandColors(), ModBlocks.POTION_BLENDING_STAND.get());
    }
}
