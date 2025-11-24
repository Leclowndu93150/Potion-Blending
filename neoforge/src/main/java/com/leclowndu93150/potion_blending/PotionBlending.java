package com.leclowndu93150.potion_blending;

import com.leclowndu93150.potion_blending.platform.NeoForgePlatformHelper;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Constants.MOD_ID)
public class PotionBlending {

    public PotionBlending() {
        IEventBus eventBus = FMLJavaModLoadingContext.get().getModEventBus();
        
        NeoForgePlatformHelper.BLOCKS.register(eventBus);
        NeoForgePlatformHelper.ITEMS.register(eventBus);
        NeoForgePlatformHelper.BLOCK_ENTITIES.register(eventBus);
        NeoForgePlatformHelper.MENU_TYPES.register(eventBus);
        NeoForgePlatformHelper.CREATIVE_TABS.register(eventBus);
        
        CommonClass.init();
    }
}
