package com.mushokucraft.client.creative;

import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Adaptive 9-column layout builder for CreativeModeTab screens.
 * Supports section banners, auto-padded item rows, and vertical column sets (e.g. armor sets).
 */
public class CreativeTabLayout {
    public static final int COLUMNS = 9;

    public record Banner(Component title, int accentColor, Supplier<ItemStack> iconSupplier) {
        public ItemStack icon() {
            return iconSupplier != null ? iconSupplier.get() : ItemStack.EMPTY;
        }
    }

    public record BuiltLayout(
            NonNullList<ItemStack> items,
            Map<Integer, Banner> bannersByRow,
            Set<Integer> spacerSlots
    ) {
        public Banner getBanner(int row) {
            return bannersByRow.get(row);
        }

        public boolean isBannerRow(int row) {
            return bannersByRow.containsKey(row);
        }

        public boolean isHiddenSlot(int absoluteRow, int absoluteSlot) {
            return isBannerRow(absoluteRow) || spacerSlots.contains(absoluteSlot);
        }
    }

    private sealed interface Section permits BannerSection, FlowSection, VerticalSetsSection {}

    private record BannerSection(Banner banner) implements Section {}

    private record FlowSection(Consumer<List<ItemStack>> populator) implements Section {}

    private record VerticalSetsSection(List<List<Supplier<ItemStack>>> sets) implements Section {}

    private final List<Section> sections = new ArrayList<>();

    public CreativeTabLayout banner(String translationKey, int accentColor, Supplier<ItemStack> iconSupplier) {
        sections.add(new BannerSection(new Banner(Component.translatable(translationKey), accentColor, iconSupplier)));
        return this;
    }

    public CreativeTabLayout items(Supplier<? extends ItemLike>... itemSuppliers) {
        sections.add(new FlowSection(list -> {
            for (Supplier<? extends ItemLike> supplier : itemSuppliers) {
                list.add(supplier.get().asItem().getDefaultInstance());
            }
        }));
        return this;
    }

    public CreativeTabLayout dynamicItems(Consumer<List<ItemStack>> populator) {
        sections.add(new FlowSection(populator));
        return this;
    }

    public CreativeTabLayout verticalSets(List<List<Supplier<ItemStack>>> sets) {
        sections.add(new VerticalSetsSection(sets));
        return this;
    }

    @SafeVarargs
    public final CreativeTabLayout verticalArmorSets(List<Supplier<? extends ItemLike>>... armorSets) {
        List<List<Supplier<ItemStack>>> converted = new ArrayList<>(armorSets.length);
        for (List<Supplier<? extends ItemLike>> set : armorSets) {
            List<Supplier<ItemStack>> column = new ArrayList<>(set.size());
            for (Supplier<? extends ItemLike> piece : set) {
                column.add(() -> piece.get().asItem().getDefaultInstance());
            }
            converted.add(column);
        }
        sections.add(new VerticalSetsSection(converted));
        return this;
    }

    public BuiltLayout build() {
        NonNullList<ItemStack> grid = NonNullList.create();
        Map<Integer, Banner> bannersByRow = new HashMap<>();
        Set<Integer> spacerSlots = new HashSet<>();

        for (Section section : sections) {
            if (section instanceof BannerSection bannerSection) {
                padToNextRow(grid, spacerSlots);
                int row = grid.size() / COLUMNS;
                bannersByRow.put(row, bannerSection.banner());
                for (int c = 0; c < COLUMNS; c++) {
                    grid.add(ItemStack.EMPTY);
                }
            } else if (section instanceof FlowSection flowSection) {
                padToNextRow(grid, spacerSlots);
                List<ItemStack> collected = new ArrayList<>();
                flowSection.populator().accept(collected);
                for (ItemStack stack : collected) {
                    if (!stack.isEmpty()) {
                        grid.add(stack);
                    }
                }
                padToNextRow(grid, spacerSlots);
            } else if (section instanceof VerticalSetsSection verticalSection) {
                padToNextRow(grid, spacerSlots);
                layoutVerticalSets(grid, spacerSlots, verticalSection.sets());
            }
        }

        // Remove trailing empty spacer rows only if there are no banners on them,
        // keeping the last section's partial row padded cleanly.
        return new BuiltLayout(grid, bannersByRow, spacerSlots);
    }

    private static void padToNextRow(NonNullList<ItemStack> grid, Set<Integer> spacerSlots) {
        int rem = grid.size() % COLUMNS;
        if (rem != 0) {
            int toAdd = COLUMNS - rem;
            for (int i = 0; i < toAdd; i++) {
                spacerSlots.add(grid.size());
                grid.add(ItemStack.EMPTY);
            }
        }
    }

    private static void layoutVerticalSets(
            NonNullList<ItemStack> grid,
            Set<Integer> spacerSlots,
            List<List<Supplier<ItemStack>>> sets
    ) {
        if (sets.isEmpty()) {
            return;
        }

        int index = 0;
        while (index < sets.size()) {
            int remaining = sets.size() - index;
            // Adaptive chunking:
            // - Up to 4 sets fit with 1-column spacing and symmetric centering (e.g. cols 1, 3, 5, 7)
            // - 5..9 sets pack side-by-side centered
            boolean spaced = remaining <= 4;
            int chunkCount = Math.min(remaining, COLUMNS);
            List<List<Supplier<ItemStack>>> chunk = sets.subList(index, index + chunkCount);
            index += chunkCount;

            int maxHeight = 0;
            for (List<Supplier<ItemStack>> col : chunk) {
                maxHeight = Math.max(maxHeight, col.size());
            }
            if (maxHeight == 0) {
                continue;
            }

            int usedWidth = spaced ? (chunkCount * 2 - 1) : chunkCount;
            int startCol = Math.max(0, (COLUMNS - usedWidth) / 2);

            // Map column index (0..8) -> vertical set index in chunk
            int[] colToSet = new int[COLUMNS];
            java.util.Arrays.fill(colToSet, -1);
            for (int s = 0; s < chunkCount; s++) {
                int targetCol = startCol + (spaced ? s * 2 : s);
                if (targetCol < COLUMNS) {
                    colToSet[targetCol] = s;
                }
            }

            for (int r = 0; r < maxHeight; r++) {
                for (int c = 0; c < COLUMNS; c++) {
                    int setIdx = colToSet[c];
                    if (setIdx >= 0 && r < chunk.get(setIdx).size()) {
                        ItemStack stack = chunk.get(setIdx).get(r).get();
                        if (stack.isEmpty()) {
                            spacerSlots.add(grid.size());
                        }
                        grid.add(stack);
                    } else {
                        spacerSlots.add(grid.size());
                        grid.add(ItemStack.EMPTY);
                    }
                }
            }
        }
    }
}
