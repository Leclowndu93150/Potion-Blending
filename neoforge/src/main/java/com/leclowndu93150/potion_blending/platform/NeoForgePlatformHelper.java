package com.leclowndu93150.potion_blending.platform;

import com.leclowndu93150.potion_blending.Constants;
import com.leclowndu93150.potion_blending.platform.services.IPlatformHelper;
import com.mojang.datafixers.types.Type;
import net.minecraft.Util;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

public class NeoForgePlatformHelper implements IPlatformHelper {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, Constants.MOD_ID);
    public static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Constants.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, Constants.MOD_ID);
    public static final DeferredRegister<MenuType<?>> MENU_TYPES = DeferredRegister.create(ForgeRegistries.MENU_TYPES, Constants.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Constants.MOD_ID);

    @Override
    public String getPlatformName() {
        return "NeoForge";
    }

    @Override
    public boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return !FMLLoader.isProduction();
    }

    @Override
    public <T extends Block> Supplier<T> registerBlock(String name, Supplier<T> block) {
        RegistryObject<T> obj = BLOCKS.register(name, block);
        return obj::get;
    }

    @Override
    public <T extends BlockEntity> Supplier<BlockEntityType<T>> registerBlockEntity(String name, Supplier<BlockEntityType<T>> blockEntity) {
        RegistryObject<BlockEntityType<T>> obj = BLOCK_ENTITIES.register(name, blockEntity);
        return obj::get;
    }

    @Override
    public <T extends BlockEntity> BlockEntityType<T> createBlockEntityType(BlockEntityFactory<T> factory, Block... blocks) {
        Type<?> type = Util.fetchChoiceType(References.BLOCK_ENTITY, Constants.MOD_ID + ":potion_blending_stand");
        return BlockEntityType.Builder.of(factory::create, blocks).build(type);
    }

    @Override
    public <T extends AbstractContainerMenu> Supplier<MenuType<T>> registerMenuType(String name, Supplier<MenuType<T>> menuType) {
        RegistryObject<MenuType<T>> obj = MENU_TYPES.register(name, menuType);
        return obj::get;
    }

    @Override
    public <T extends AbstractContainerMenu> MenuType<T> createMenuType(MenuFactory<T> factory) {
        return new MenuType<>(factory::create, FeatureFlags.DEFAULT_FLAGS);
    }

    @Override
    public <T extends Item> Supplier<T> registerItem(String name, Supplier<T> item) {
        RegistryObject<T> obj = ITEMS.register(name, item);
        return obj::get;
    }

    @Override
    public <T> Supplier<T> registerCreativeTab(ResourceKey<? extends Registry<T>> registry, String name, Supplier<T> tab) {
        if (registry.location().equals(Registries.CREATIVE_MODE_TAB.location())) {
            RegistryObject<CreativeModeTab> obj = CREATIVE_TABS.register(name, (Supplier<CreativeModeTab>) tab);
            return (Supplier<T>) (Supplier<?>) obj::get;
        }
        throw new IllegalArgumentException("Unsupported registry: " + registry);
    }
}
