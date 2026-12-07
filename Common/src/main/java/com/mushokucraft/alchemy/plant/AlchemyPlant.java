package com.mushokucraft.alchemy.plant;

import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class AlchemyPlant {
    private final ResourceLocation id;
    private final Supplier<Item> itemSupplier;
    private final Supplier<Block> blockSupplier;
    private final String botanicalNameKey;
    private final String descriptionKey;
    private final int defaultColor;

    public AlchemyPlant(
            ResourceLocation id,
            Supplier<Item> itemSupplier,
            Supplier<Block> blockSupplier,
            String botanicalNameKey,
            String descriptionKey,
            int defaultColor
    ) {
        this.id = id;
        this.itemSupplier = itemSupplier;
        this.blockSupplier = blockSupplier;
        this.botanicalNameKey = botanicalNameKey;
        this.descriptionKey = descriptionKey;
        this.defaultColor = defaultColor;
    }

    public ResourceLocation getId() {
        return this.id;
    }

    public Item getItem() {
        return this.itemSupplier.get();
    }

    public Block getBlock() {
        return this.blockSupplier.get();
    }

    public ItemStack createItemStack() {
        return new ItemStack(this.getItem());
    }

    public Component getDisplayName() {
        return this.getItem().getDescription();
    }

    public Component getBotanicalName() {
        return Component.translatable(this.botanicalNameKey);
    }

    public Component getDescription() {
        return Component.translatable(this.descriptionKey);
    }

    public int getDefaultColor() {
        return this.defaultColor;
    }

    public boolean matches(BlockState state) {
        return state.is(this.getBlock());
    }

    public boolean matches(ItemStack stack) {
        return stack.is(this.getItem());
    }
}
