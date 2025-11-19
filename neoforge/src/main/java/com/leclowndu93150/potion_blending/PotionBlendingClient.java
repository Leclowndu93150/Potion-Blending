package com.leclowndu93150.potion_blending;

import com.leclowndu93150.potion_blending.block.ModBlockEntities;
import com.leclowndu93150.potion_blending.block.ModBlocks;
import com.leclowndu93150.potion_blending.block.ModMenuTypes;
import com.leclowndu93150.potion_blending.client.PotionBlendingStandColors;
import com.leclowndu93150.potion_blending.client.renderer.PotionBlendingStandRenderer;
import com.leclowndu93150.potion_blending.client.screen.PotionBlendingStandScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = Constants.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class PotionBlendingClient {

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenuTypes.POTION_BLENDING_STAND.get(), PotionBlendingStandScreen::new);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.POTION_BLENDING_STAND.get(), PotionBlendingStandRenderer::new);
    }

    @SubscribeEvent
    public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register(new PotionBlendingStandColors(), ModBlocks.POTION_BLENDING_STAND.get());
    }
}
