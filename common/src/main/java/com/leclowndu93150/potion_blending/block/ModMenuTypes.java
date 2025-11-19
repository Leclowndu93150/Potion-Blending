package com.leclowndu93150.potion_blending.block;

import com.leclowndu93150.potion_blending.menu.PotionBlendingStandMenu;
import com.leclowndu93150.potion_blending.platform.Services;
import net.minecraft.world.inventory.MenuType;

import java.util.function.Supplier;

public class ModMenuTypes {
    public static final Supplier<MenuType<PotionBlendingStandMenu>> POTION_BLENDING_STAND = Services.PLATFORM.registerMenuType(
            "potion_blending_stand",
            () -> Services.PLATFORM.createMenuType(PotionBlendingStandMenu::new)
    );

    public static void init() {
    }
}
