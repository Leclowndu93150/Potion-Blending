package com.leclowndu93150.potion_blending.block;

import com.leclowndu93150.potion_blending.block.entity.PotionBlendingStandBlockEntity;
import com.leclowndu93150.potion_blending.platform.Services;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.function.Supplier;

public class ModBlockEntities {
    public static final Supplier<BlockEntityType<PotionBlendingStandBlockEntity>> POTION_BLENDING_STAND = Services.PLATFORM.registerBlockEntity(
            "potion_blending_stand",
            () -> {
                Block block = ModBlocks.POTION_BLENDING_STAND.get();
                return Services.PLATFORM.createBlockEntityType(PotionBlendingStandBlockEntity::new, block);
            }
    );

    public static void init() {
    }
}
