package com.leclowndu93150.potion_blending;

import com.leclowndu93150.potion_blending.block.ModBlockEntities;
import com.leclowndu93150.potion_blending.block.ModBlocks;
import com.leclowndu93150.potion_blending.block.ModMenuTypes;
import com.leclowndu93150.potion_blending.item.ModCreativeTabs;
import com.leclowndu93150.potion_blending.item.ModItems;

public class CommonClass {

    public static void init() {
        ModBlocks.init();
        ModItems.init();
        ModBlockEntities.init();
        ModMenuTypes.init();
        ModCreativeTabs.init();
    }
}
