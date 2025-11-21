package com.leclowndu93150.potion_blending;

import com.leclowndu93150.potion_blending.platform.NeoForgePlatformHelper;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(Constants.MOD_ID)
public class PotionBlending {

    public PotionBlending(IEventBus eventBus) {
        NeoForgePlatformHelper.BLOCKS.register(eventBus);
        NeoForgePlatformHelper.ITEMS.register(eventBus);
        NeoForgePlatformHelper.BLOCK_ENTITIES.register(eventBus);
        NeoForgePlatformHelper.MENU_TYPES.register(eventBus);
        NeoForgePlatformHelper.CREATIVE_TABS.register(eventBus);
        
        CommonClass.init();
    }
}
