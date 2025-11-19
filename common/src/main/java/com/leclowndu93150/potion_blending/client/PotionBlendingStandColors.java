package com.leclowndu93150.potion_blending.client;

import com.leclowndu93150.potion_blending.block.entity.PotionBlendingStandBlockEntity;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class PotionBlendingStandColors implements BlockColor {
    @Override
    public int getColor(BlockState state, @Nullable BlockAndTintGetter level, @Nullable BlockPos pos, int tintIndex) {
        if (level != null && pos != null && level.getBlockEntity(pos) instanceof PotionBlendingStandBlockEntity blockEntity) {
            int color = blockEntity.getMixedColor();
            if (color != -1) {
                return color | 0xFF000000;
            }
        }
        return 0x3F76E4;
    }
}
