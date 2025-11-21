package com.leclowndu93150.potion_blending.block.entity;

import com.leclowndu93150.potion_blending.block.ModBlockEntities;
import com.leclowndu93150.potion_blending.menu.PotionBlendingStandMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class PotionBlendingStandBlockEntity extends BlockEntity implements Container, MenuProvider {
    private static final int SLOT_INPUT_1 = 0;
    private static final int SLOT_INPUT_2 = 1;
    private static final int SLOT_INPUT_3 = 2;
    private static final int SLOT_FUEL = 3;
    private static final int SLOT_OUTPUT = 4;
    private static final int NUM_SLOTS = 5;
    
    private static final int BREW_TIME = 400;
    
    private NonNullList<ItemStack> items = NonNullList.withSize(NUM_SLOTS, ItemStack.EMPTY);
    private int brewTime;
    private int fuel;
    
    protected final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> PotionBlendingStandBlockEntity.this.brewTime;
                case 1 -> PotionBlendingStandBlockEntity.this.fuel;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> PotionBlendingStandBlockEntity.this.brewTime = value;
                case 1 -> PotionBlendingStandBlockEntity.this.fuel = value;
            }
        }

        @Override
        public int getCount() {
            return 2;
        }
    };

    public PotionBlendingStandBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.POTION_BLENDING_STAND.get(), pos, blockState);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, this.items, registries);
        tag.putInt("BrewTime", this.brewTime);
        tag.putInt("Fuel", this.fuel);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, this.items, registries);
        this.brewTime = tag.getInt("BrewTime");
        this.fuel = tag.getInt("Fuel");
        if (this.level != null && this.level.isClientSide) {
            this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, PotionBlendingStandBlockEntity blockEntity) {
        ItemStack fuelStack = blockEntity.items.get(SLOT_FUEL);
        if (blockEntity.fuel <= 0 && !fuelStack.isEmpty() && fuelStack.is(Items.BLAZE_POWDER)) {
            blockEntity.fuel = 20;
            fuelStack.shrink(1);
            setChanged(level, pos, state);
            blockEntity.syncToClient(level, pos);
        }

        boolean canBrew = blockEntity.canBrew();
        boolean isBrewing = blockEntity.brewTime > 0;

        if (isBrewing) {
            blockEntity.brewTime--;
            boolean justFinished = blockEntity.brewTime == 0;
            if (justFinished && canBrew) {
                blockEntity.brew();
                setChanged(level, pos, state);
                blockEntity.syncToClient(level, pos);
            } else if (!canBrew) {
                blockEntity.brewTime = 0;
                setChanged(level, pos, state);
                blockEntity.syncToClient(level, pos);
            } else if (blockEntity.brewTime % 20 == 0) {
                blockEntity.syncToClient(level, pos);
            }
        } else if (canBrew && blockEntity.fuel > 0) {
            blockEntity.fuel--;
            blockEntity.brewTime = BREW_TIME;
            setChanged(level, pos, state);
            blockEntity.syncToClient(level, pos);
        }
    }

    private boolean canBrew() {
        ItemStack input1 = this.items.get(SLOT_INPUT_1);
        ItemStack input2 = this.items.get(SLOT_INPUT_2);
        ItemStack input3 = this.items.get(SLOT_INPUT_3);
        ItemStack output = this.items.get(SLOT_OUTPUT);

        if (input1.isEmpty() && input2.isEmpty() && input3.isEmpty()) {
            return false;
        }

        int potionCount = 0;
        if (isPotion(input1)) potionCount++;
        if (isPotion(input2)) potionCount++;
        if (isPotion(input3)) potionCount++;

        if (potionCount < 2) {
            return false;
        }

        if (!areSamePotionType(input1, input2, input3)) {
            return false;
        }

        if (!output.isEmpty() && output.getCount() >= output.getMaxStackSize()) {
            return false;
        }

        ItemStack result = createBlendedPotion();
        if (result.isEmpty()) {
            return false;
        }

        if (output.isEmpty()) {
            return true;
        }

        return ItemStack.isSameItemSameComponents(output, result);
    }

    private void brew() {
        ItemStack result = createBlendedPotion();
        ItemStack output = this.items.get(SLOT_OUTPUT);

        if (output.isEmpty()) {
            this.items.set(SLOT_OUTPUT, result);
        } else if (ItemStack.isSameItemSameComponents(output, result)) {
            output.grow(1);
        }

        if (isPotion(this.items.get(SLOT_INPUT_1))) this.items.get(SLOT_INPUT_1).shrink(1);
        if (isPotion(this.items.get(SLOT_INPUT_2))) this.items.get(SLOT_INPUT_2).shrink(1);
        if (isPotion(this.items.get(SLOT_INPUT_3))) this.items.get(SLOT_INPUT_3).shrink(1);
    }

    private ItemStack createBlendedPotion() {
        ItemStack input1 = this.items.get(SLOT_INPUT_1);
        ItemStack input2 = this.items.get(SLOT_INPUT_2);
        ItemStack input3 = this.items.get(SLOT_INPUT_3);

        ItemStack potionType = null;
        if (isPotion(input1)) potionType = input1;
        else if (isPotion(input2)) potionType = input2;
        else if (isPotion(input3)) potionType = input3;

        if (potionType == null) {
            return ItemStack.EMPTY;
        }

        Map<Holder<MobEffect>, MobEffectInstance> effectMap = new HashMap<>();
        int totalRed = 0;
        int totalGreen = 0;
        int totalBlue = 0;
        int colorCount = 0;
        
        if (isPotion(input1)) {
            PotionContents contents = input1.get(DataComponents.POTION_CONTENTS);
            if (contents != null) {
                contents.getAllEffects().forEach(effect -> mergeEffect(effectMap, effect));
                int color = contents.getColor();
                totalRed += (color >> 16) & 0xFF;
                totalGreen += (color >> 8) & 0xFF;
                totalBlue += color & 0xFF;
                colorCount++;
            }
        }
        if (isPotion(input2)) {
            PotionContents contents = input2.get(DataComponents.POTION_CONTENTS);
            if (contents != null) {
                contents.getAllEffects().forEach(effect -> mergeEffect(effectMap, effect));
                int color = contents.getColor();
                totalRed += (color >> 16) & 0xFF;
                totalGreen += (color >> 8) & 0xFF;
                totalBlue += color & 0xFF;
                colorCount++;
            }
        }
        if (isPotion(input3)) {
            PotionContents contents = input3.get(DataComponents.POTION_CONTENTS);
            if (contents != null) {
                contents.getAllEffects().forEach(effect -> mergeEffect(effectMap, effect));
                int color = contents.getColor();
                totalRed += (color >> 16) & 0xFF;
                totalGreen += (color >> 8) & 0xFF;
                totalBlue += color & 0xFF;
                colorCount++;
            }
        }

        int blendedColor = -1;
        if (colorCount > 0) {
            int avgRed = totalRed / colorCount;
            int avgGreen = totalGreen / colorCount;
            int avgBlue = totalBlue / colorCount;
            blendedColor = (avgRed << 16) | (avgGreen << 8) | avgBlue;
        }

        List<MobEffectInstance> allEffects = new ArrayList<>(effectMap.values());
        
        PotionContents blendedContents = new PotionContents(
            Optional.empty(), 
            blendedColor == -1 ? Optional.empty() : Optional.of(blendedColor), 
            allEffects
        );
        ItemStack result = new ItemStack(potionType.getItem());
        result.set(DataComponents.POTION_CONTENTS, blendedContents);
        result.set(DataComponents.CUSTOM_NAME, Component.translatable("item.potion_blending.blended_potion"));
        return result;
    }

    private void mergeEffect(Map<Holder<MobEffect>, MobEffectInstance> effectMap, MobEffectInstance newEffect) {
        Holder<MobEffect> effectType = newEffect.getEffect();
        
        if (effectMap.containsKey(effectType)) {
            MobEffectInstance existing = effectMap.get(effectType);
            int newDuration = existing.getDuration() + newEffect.getDuration();
            int maxAmplifier = Math.max(existing.getAmplifier(), newEffect.getAmplifier());
            
            effectMap.put(effectType, new MobEffectInstance(
                effectType,
                newDuration,
                maxAmplifier,
                existing.isAmbient(),
                existing.isVisible(),
                existing.showIcon()
            ));
        } else {
            effectMap.put(effectType, new MobEffectInstance(newEffect));
        }
    }

    private boolean isPotion(ItemStack stack) {
        return stack.is(Items.POTION) || stack.is(Items.SPLASH_POTION) || stack.is(Items.LINGERING_POTION);
    }

    private boolean areSamePotionType(ItemStack stack1, ItemStack stack2, ItemStack stack3) {
        ItemStack firstPotion = null;
        
        if (isPotion(stack1)) firstPotion = stack1;
        else if (isPotion(stack2)) firstPotion = stack2;
        else if (isPotion(stack3)) firstPotion = stack3;
        
        if (firstPotion == null) return false;
        
        if (isPotion(stack1) && !stack1.is(firstPotion.getItem())) return false;
        if (isPotion(stack2) && !stack2.is(firstPotion.getItem())) return false;
        if (isPotion(stack3) && !stack3.is(firstPotion.getItem())) return false;
        
        return true;
    }

    public void dropContents(Level level, BlockPos pos) {
        for (ItemStack stack : this.items) {
            if (!stack.isEmpty()) {
                net.minecraft.world.Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
            }
        }
    }

    @Override
    public int getContainerSize() {
        return NUM_SLOTS;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : this.items) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return slot >= 0 && slot < this.items.size() ? this.items.get(slot) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        return ContainerHelper.removeItem(this.items, slot, amount);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(this.items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (slot >= 0 && slot < this.items.size()) {
            this.items.set(slot, stack);
            setChanged();
            if (this.level != null) {
                if (!this.level.isClientSide) {
                    syncToClient(this.level, this.worldPosition);
                } else {
                    this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), 11);
                }
            }
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        this.items.clear();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.potion_blending.potion_blending_stand");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new PotionBlendingStandMenu(containerId, playerInventory, this, this.dataAccess);
    }

    public boolean isBrewing() {
        return this.brewTime > 0;
    }

    public int getPotionCount() {
        int count = 0;
        for (int i = 0; i < 3; i++) {
            if (isPotion(this.items.get(i))) {
                count++;
            }
        }
        return count;
    }

    public int getMixedColor() {
        int totalRed = 0;
        int totalGreen = 0;
        int totalBlue = 0;
        int colorCount = 0;

        for (int i = 0; i < 3; i++) {
            ItemStack stack = this.items.get(i);
            if (isPotion(stack)) {
                PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
                if (contents != null) {
                    int color = contents.getColor();
                    totalRed += (color >> 16) & 0xFF;
                    totalGreen += (color >> 8) & 0xFF;
                    totalBlue += color & 0xFF;
                    colorCount++;
                }
            }
        }

        if (colorCount == 0) {
            return -1;
        }

        int avgRed = totalRed / colorCount;
        int avgGreen = totalGreen / colorCount;
        int avgBlue = totalBlue / colorCount;
        return (avgRed << 16) | (avgGreen << 8) | avgBlue;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag, registries);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    private void syncToClient(Level level, BlockPos pos) {
        if (!level.isClientSide) {
            level.sendBlockUpdated(pos, getBlockState(), getBlockState(), 11);
        }
    }
}
