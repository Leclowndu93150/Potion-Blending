package com.leclowndu93150.potion_blending.item;

import com.leclowndu93150.potion_blending.block.ModBlocks;
import com.leclowndu93150.potion_blending.platform.Services;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

import java.util.function.Supplier;

public class ModItems {
    public static final Supplier<Item> POTION_BLENDING_STAND = Services.PLATFORM.registerItem(
            "potion_blending_stand",
            () -> new BlockItem(ModBlocks.POTION_BLENDING_STAND.get(), new Item.Properties())
    );

    public static void init() {
    }
}
