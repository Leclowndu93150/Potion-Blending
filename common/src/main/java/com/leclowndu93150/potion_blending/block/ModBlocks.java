package com.leclowndu93150.potion_blending.block;

import com.leclowndu93150.potion_blending.platform.Services;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Supplier;

public class ModBlocks {
    public static final Supplier<Block> POTION_BLENDING_STAND = Services.PLATFORM.registerBlock(
            "potion_blending_stand",
            () -> new PotionBlendingStandBlock(BlockBehaviour.Properties.of()
                    .strength(0.5F)
                    .lightLevel(state -> 1)
                    .noOcclusion()
                    .requiresCorrectToolForDrops())
    );

    public static void init() {
    }
}
