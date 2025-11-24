package com.leclowndu93150.potion_blending;

import com.leclowndu93150.potion_blending.block.ModBlockEntities;
import com.leclowndu93150.potion_blending.block.ModBlocks;
import com.leclowndu93150.potion_blending.block.ModMenuTypes;
import com.leclowndu93150.potion_blending.client.PotionBlendingStandColors;
import com.leclowndu93150.potion_blending.client.renderer.PotionBlendingStandRenderer;
import com.leclowndu93150.potion_blending.client.screen.PotionBlendingStandScreen;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;


@Mod.EventBusSubscriber(modid = Constants.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class PotionBlendingClient {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(ModMenuTypes.POTION_BLENDING_STAND.get(), PotionBlendingStandScreen::new);
        });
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
