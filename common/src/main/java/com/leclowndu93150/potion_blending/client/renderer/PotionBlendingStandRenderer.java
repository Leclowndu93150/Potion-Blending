package com.leclowndu93150.potion_blending.client.renderer;

import com.leclowndu93150.potion_blending.Constants;
import com.leclowndu93150.potion_blending.block.entity.PotionBlendingStandBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import org.joml.Matrix4f;

public class PotionBlendingStandRenderer implements BlockEntityRenderer<PotionBlendingStandBlockEntity> {
    
    private static final ResourceLocation GEM_0 = new ResourceLocation(Constants.MOD_ID, "block/crucible_potion_0");
    private static final ResourceLocation GEM_1 = new ResourceLocation(Constants.MOD_ID, "block/crucible_potion_1");
    private static final ResourceLocation GEM_2 = new ResourceLocation(Constants.MOD_ID, "block/crucible_potion_2");
    private static final ResourceLocation GEM_OUTPUT = new ResourceLocation(Constants.MOD_ID, "block/crucible_potion_output");
    
    public PotionBlendingStandRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(PotionBlendingStandBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        poseStack.pushPose();
        
        renderGems(blockEntity, poseStack, bufferSource, packedLight, packedOverlay);
        
        poseStack.popPose();
        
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
    
    private void renderGems(PotionBlendingStandBlockEntity blockEntity, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        renderGemOverlay(blockEntity, 0, GEM_0, poseStack, bufferSource, packedLight, packedOverlay);
        renderGemOverlay(blockEntity, 1, GEM_1, poseStack, bufferSource, packedLight, packedOverlay);
        renderGemOverlay(blockEntity, 2, GEM_2, poseStack, bufferSource, packedLight, packedOverlay);
        renderGemOverlay(blockEntity, 4, GEM_OUTPUT, poseStack, bufferSource, packedLight, packedOverlay);
    }
    
    private void renderGemOverlay(PotionBlendingStandBlockEntity blockEntity, int slot, ResourceLocation gemTexture, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        ItemStack stack = blockEntity.getItem(slot);
        if (!isPotion(stack)) return;
        
        int color = PotionUtils.getColor(stack);
        float r = ((color >> 16) & 0xFF) / 255f;
        float g = ((color >> 8) & 0xFF) / 255f;
        float b = (color & 0xFF) / 255f;
        
        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(gemTexture);
        VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityCutout(InventoryMenu.BLOCK_ATLAS));
        Matrix4f matrix = poseStack.last().pose();
        
        float offset = 0.001f;
        
        renderFaceNorth(consumer, matrix, sprite, offset, r, g, b, packedLight, packedOverlay);
        renderFaceSouth(consumer, matrix, sprite, offset, r, g, b, packedLight, packedOverlay);
        renderFaceEast(consumer, matrix, sprite, offset, r, g, b, packedLight, packedOverlay);
        renderFaceWest(consumer, matrix, sprite, offset, r, g, b, packedLight, packedOverlay);
    }
    
    private void renderFaceNorth(VertexConsumer consumer, Matrix4f matrix, TextureAtlasSprite sprite, float offset, float r, float g, float b, int packedLight, int packedOverlay) {
        float minU = sprite.getU0();
        float maxU = sprite.getU1();
        float minV = sprite.getV0();
        float maxV = sprite.getV1();
        
        consumer.vertex(matrix, 0, 0, 0 - offset).color(r, g, b, 1f).uv(minU, maxV).overlayCoords(packedOverlay).uv2(packedLight).normal(0, 0, -1).endVertex();
        consumer.vertex(matrix, 0, 1, 0 - offset).color(r, g, b, 1f).uv(minU, minV).overlayCoords(packedOverlay).uv2(packedLight).normal(0, 0, -1).endVertex();
        consumer.vertex(matrix, 1, 1, 0 - offset).color(r, g, b, 1f).uv(maxU, minV).overlayCoords(packedOverlay).uv2(packedLight).normal(0, 0, -1).endVertex();
        consumer.vertex(matrix, 1, 0, 0 - offset).color(r, g, b, 1f).uv(maxU, maxV).overlayCoords(packedOverlay).uv2(packedLight).normal(0, 0, -1).endVertex();
    }
    
    private void renderFaceSouth(VertexConsumer consumer, Matrix4f matrix, TextureAtlasSprite sprite, float offset, float r, float g, float b, int packedLight, int packedOverlay) {
        float minU = sprite.getU0();
        float maxU = sprite.getU1();
        float minV = sprite.getV0();
        float maxV = sprite.getV1();
        
        consumer.vertex(matrix, 1, 0, 1 + offset).color(r, g, b, 1f).uv(minU, maxV).overlayCoords(packedOverlay).uv2(packedLight).normal(0, 0, 1).endVertex();
        consumer.vertex(matrix, 1, 1, 1 + offset).color(r, g, b, 1f).uv(minU, minV).overlayCoords(packedOverlay).uv2(packedLight).normal(0, 0, 1).endVertex();
        consumer.vertex(matrix, 0, 1, 1 + offset).color(r, g, b, 1f).uv(maxU, minV).overlayCoords(packedOverlay).uv2(packedLight).normal(0, 0, 1).endVertex();
        consumer.vertex(matrix, 0, 0, 1 + offset).color(r, g, b, 1f).uv(maxU, maxV).overlayCoords(packedOverlay).uv2(packedLight).normal(0, 0, 1).endVertex();
    }
    
    private void renderFaceEast(VertexConsumer consumer, Matrix4f matrix, TextureAtlasSprite sprite, float offset, float r, float g, float b, int packedLight, int packedOverlay) {
        float minU = sprite.getU0();
        float maxU = sprite.getU1();
        float minV = sprite.getV0();
        float maxV = sprite.getV1();
        
        consumer.vertex(matrix, 1 + offset, 0, 0).color(r, g, b, 1f).uv(maxU, maxV).overlayCoords(packedOverlay).uv2(packedLight).normal(1, 0, 0).endVertex();
        consumer.vertex(matrix, 1 + offset, 1, 0).color(r, g, b, 1f).uv(maxU, minV).overlayCoords(packedOverlay).uv2(packedLight).normal(1, 0, 0).endVertex();
        consumer.vertex(matrix, 1 + offset, 1, 1).color(r, g, b, 1f).uv(minU, minV).overlayCoords(packedOverlay).uv2(packedLight).normal(1, 0, 0).endVertex();
        consumer.vertex(matrix, 1 + offset, 0, 1).color(r, g, b, 1f).uv(minU, maxV).overlayCoords(packedOverlay).uv2(packedLight).normal(1, 0, 0).endVertex();
    }
    
    private void renderFaceWest(VertexConsumer consumer, Matrix4f matrix, TextureAtlasSprite sprite, float offset, float r, float g, float b, int packedLight, int packedOverlay) {
        float minU = sprite.getU0();
        float maxU = sprite.getU1();
        float minV = sprite.getV0();
        float maxV = sprite.getV1();
        
        consumer.vertex(matrix, 0 - offset, 0, 0).color(r, g, b, 1f).uv(minU, maxV).overlayCoords(packedOverlay).uv2(packedLight).normal(-1, 0, 0).endVertex();
        consumer.vertex(matrix, 0 - offset, 0, 1).color(r, g, b, 1f).uv(maxU, maxV).overlayCoords(packedOverlay).uv2(packedLight).normal(-1, 0, 0).endVertex();
        consumer.vertex(matrix, 0 - offset, 1, 1).color(r, g, b, 1f).uv(maxU, minV).overlayCoords(packedOverlay).uv2(packedLight).normal(-1, 0, 0).endVertex();
        consumer.vertex(matrix, 0 - offset, 1, 0).color(r, g, b, 1f).uv(minU, minV).overlayCoords(packedOverlay).uv2(packedLight).normal(-1, 0, 0).endVertex();
    }
    
    private boolean isPotion(ItemStack stack) {
        return stack.is(Items.POTION) || stack.is(Items.SPLASH_POTION) || stack.is(Items.LINGERING_POTION);
    }
    
    @Override
    public int getViewDistance() {
        return 256;
    }
}
