package com.leclowndu93150.potion_blending.item;

import com.leclowndu93150.potion_blending.Constants;
import com.leclowndu93150.potion_blending.block.ModBlocks;
import com.leclowndu93150.potion_blending.platform.Services;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

import java.util.function.Supplier;

public class ModCreativeTabs {
    public static final Supplier<CreativeModeTab> POTION_BLENDING_TAB = Services.PLATFORM.registerCreativeTab(
            Registries.CREATIVE_MODE_TAB,
            Constants.MOD_ID,
            () -> CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
                    .title(Component.translatable("itemGroup." + Constants.MOD_ID))
                    .icon(() -> new ItemStack(ModBlocks.POTION_BLENDING_STAND.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModBlocks.POTION_BLENDING_STAND.get());
                    })
                    .build()
    );

    public static void init() {
    }
}
