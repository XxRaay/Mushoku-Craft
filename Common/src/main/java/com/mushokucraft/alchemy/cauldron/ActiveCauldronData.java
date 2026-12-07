package com.mushokucraft.alchemy.cauldron;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public class ActiveCauldronData {
    private final BlockPos pos;
    private final List<ResourceLocation> ingredients = new ArrayList<>();
    private boolean isRuined = false;
    private boolean isBrewed = false;
    private ItemStack finishedElixir = ItemStack.EMPTY;
    private int color = 0x3366CC;

    public ActiveCauldronData(BlockPos pos) {
        this.pos = pos;
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public List<ResourceLocation> getIngredients() {
        return this.ingredients;
    }

    public void addIngredient(ResourceLocation plantId) {
        this.ingredients.add(plantId);
    }

    public boolean isRuined() {
        return this.isRuined;
    }

    public void setRuined(boolean ruined) {
        this.isRuined = ruined;
        if (ruined) {
            this.isBrewed = false;
            this.color = 0x333333; // Murky sludge
        }
    }

    public boolean isBrewed() {
        return this.isBrewed;
    }

    public void setBrewed(boolean brewed, ItemStack elixir, int fluidColor) {
        this.isBrewed = brewed;
        this.finishedElixir = elixir;
        this.color = fluidColor;
    }

    public ItemStack getFinishedElixir() {
        return this.finishedElixir;
    }

    public int getColor() {
        return this.color;
    }

    public void setColor(int color) {
        this.color = color;
    }

    public CompoundTag save(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        tag.putLong("Pos", this.pos.asLong());
        tag.putBoolean("Ruined", this.isRuined);
        tag.putBoolean("Brewed", this.isBrewed);
        tag.putInt("Color", this.color);

        ListTag ingTag = new ListTag();
        for (ResourceLocation id : this.ingredients) {
            ingTag.add(StringTag.valueOf(id.toString()));
        }
        tag.put("Ingredients", ingTag);

        if (!this.finishedElixir.isEmpty()) {
            tag.put("Elixir", this.finishedElixir.save(provider));
        }

        return tag;
    }

    public static ActiveCauldronData load(CompoundTag tag, HolderLookup.Provider provider) {
        BlockPos pos = BlockPos.of(tag.getLong("Pos"));
        ActiveCauldronData data = new ActiveCauldronData(pos);
        data.isRuined = tag.getBoolean("Ruined");
        data.isBrewed = tag.getBoolean("Brewed");
        data.color = tag.getInt("Color");

        if (tag.contains("Ingredients", Tag.TAG_LIST)) {
            ListTag ingTag = tag.getList("Ingredients", Tag.TAG_STRING);
            for (int i = 0; i < ingTag.size(); i++) {
                data.ingredients.add(ResourceLocation.parse(ingTag.getString(i)));
            }
        }

        if (tag.contains("Elixir")) {
            data.finishedElixir = ItemStack.parse(provider, tag.getCompound("Elixir")).orElse(ItemStack.EMPTY);
        }

        return data;
    }
}
