package com.leclowndu93150.potion_blending.client.renderer;

import com.leclowndu93150.potion_blending.block.entity.PotionBlendingStandBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;

public class PotionBlendingStandRenderer implements BlockEntityRenderer<PotionBlendingStandBlockEntity> {
    
    public PotionBlendingStandRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(PotionBlendingStandBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (blockEntity.isBrewing() && blockEntity.getLevel() != null && blockEntity.getLevel().getRandom().nextFloat() < 0.3f) {
            RandomSource random = blockEntity.getLevel().getRandom();
            int potionCount = blockEntity.getPotionCount();
            double baseY = blockEntity.getBlockPos().getY() + 0.25;
            double fluidHeight = 0.0625 * potionCount * 2;
            double x = blockEntity.getBlockPos().getX() + 0.5 + (random.nextDouble() - 0.5) * 0.3;
            double y = baseY + fluidHeight + 0.1;
            double z = blockEntity.getBlockPos().getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.3;
            blockEntity.getLevel().addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y, z, 0.0, 0.07, 0.0);
        }
    }
}
