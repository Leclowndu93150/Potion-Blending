package com.leclowndu93150.potion_blending.platform;

import com.leclowndu93150.potion_blending.Constants;
import com.leclowndu93150.potion_blending.platform.services.IPlatformHelper;
import com.mojang.datafixers.types.Type;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.Util;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.function.Supplier;

public class FabricPlatformHelper implements IPlatformHelper {

    @Override
    public String getPlatformName() {
        return "Fabric";
    }

    @Override
    public boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return FabricLoader.getInstance().isDevelopmentEnvironment();
    }

    @Override
    public <T extends Block> Supplier<T> registerBlock(String name, Supplier<T> block) {
        T registeredBlock = Registry.register(BuiltInRegistries.BLOCK, new ResourceLocation(Constants.MOD_ID, name), block.get());
        return () -> registeredBlock;
    }

    @Override
    public <T extends BlockEntity> Supplier<BlockEntityType<T>> registerBlockEntity(String name, Supplier<BlockEntityType<T>> blockEntity) {
        BlockEntityType<T> registeredBlockEntity = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, new ResourceLocation(Constants.MOD_ID, name), blockEntity.get());
        return () -> registeredBlockEntity;
    }

    @Override
    public <T extends BlockEntity> BlockEntityType<T> createBlockEntityType(BlockEntityFactory<T> factory, Block... blocks) {
        Type<?> type = Util.fetchChoiceType(References.BLOCK_ENTITY, Constants.MOD_ID + ":potion_blending_stand");
        return BlockEntityType.Builder.of(factory::create, blocks).build(type);
    }

    @Override
    public <T extends net.minecraft.world.inventory.AbstractContainerMenu> Supplier<MenuType<T>> registerMenuType(String name, Supplier<MenuType<T>> menuType) {
        MenuType<T> registeredMenuType = Registry.register(BuiltInRegistries.MENU, new ResourceLocation(Constants.MOD_ID, name), menuType.get());
        return () -> registeredMenuType;
    }

    @Override
    public <T extends net.minecraft.world.inventory.AbstractContainerMenu> MenuType<T> createMenuType(MenuFactory<T> factory) {
        return new MenuType<>(factory::create, FeatureFlags.DEFAULT_FLAGS);
    }

    @Override
    public <T extends net.minecraft.world.item.Item> Supplier<T> registerItem(String name, Supplier<T> item) {
        T registeredItem = Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(Constants.MOD_ID, name), item.get());
        return () -> registeredItem;
    }

    @Override
    public <T> Supplier<T> registerCreativeTab(ResourceKey<? extends Registry<T>> registry, String name, Supplier<T> tab) {
        Registry<T> reg = (Registry<T>) BuiltInRegistries.REGISTRY.get(registry.location());
        T registeredTab = Registry.register(reg, new ResourceLocation(Constants.MOD_ID, name), tab.get());
        return () -> registeredTab;
    }
}
