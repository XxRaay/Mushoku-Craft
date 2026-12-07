package com.mushokucraft.mixin;

import com.mushokucraft.client.creative.CreativeTabLayout;
import com.mushokucraft.client.creative.CreativeTabLayoutAccess;
import com.mushokucraft.client.creative.CreativeTabLayouts;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeModeInventoryScreenMixin extends EffectRenderingInventoryScreen<CreativeModeInventoryScreen.ItemPickerMenu> implements CreativeTabLayoutAccess {

    @Shadow
    private float scrollOffs;

    @Unique
    private CreativeTabLayout.BuiltLayout mushokucraft$activeLayout;

    protected CreativeModeInventoryScreenMixin(CreativeModeInventoryScreen.ItemPickerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Inject(
            method = "selectTab",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen$ItemPickerMenu;scrollTo(F)V"
            )
    )
    private void mushokucraft$applyAdaptiveTabLayout(CreativeModeTab tab, CallbackInfo ci) {
        CreativeTabLayout.BuiltLayout built = CreativeTabLayouts.buildForTab(tab);
        this.mushokucraft$activeLayout = built;
        if (built != null) {
            this.menu.items.clear();
            this.menu.items.addAll(built.items());
        }
    }

    @Inject(method = "renderBg", at = @At("TAIL"))
    private void mushokucraft$renderSectionBanners(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY, CallbackInfo ci) {
        CreativeTabLayout.BuiltLayout layout = this.mushokucraft$activeLayout;
        if (layout == null) {
            return;
        }

        int startRow = mushokucraft$getStartRow();
        int gridX = this.leftPos + 9;
        int gridY = this.topPos + 18;
        int gridWidth = 9 * 18;

        for (int k = 0; k < 5; k++) {
            int absRow = startRow + k;
            int rowY = gridY + k * 18;

            CreativeTabLayout.Banner banner = layout.getBanner(absRow);
            if (banner != null) {
                mushokucraft$drawBanner(guiGraphics, gridX, rowY, gridWidth, banner);
            } else {
                for (int col = 0; col < 9; col++) {
                    int absSlot = absRow * 9 + col;
                    if (layout.spacerSlots().contains(absSlot)) {
                        int sx = gridX + col * 18;
                        guiGraphics.fill(sx, rowY, sx + 18, rowY + 18, 0xFFC6C6C6);
                    }
                }
            }
        }
    }

    @Unique
    private void mushokucraft$drawBanner(GuiGraphics guiGraphics, int x, int y, int width, CreativeTabLayout.Banner banner) {
        // Cover vanilla 18px slot row background cleanly
        guiGraphics.fill(x, y, x + width, y + 18, 0xFFC6C6C6);

        int bx = x;
        int by = y + 1;
        int bw = width;
        int bh = 16;
        int rgb = banner.accentColor() & 0x00FFFFFF;

        // Outer border & dark slate card
        guiGraphics.fill(bx, by, bx + bw, by + bh, 0x99000000 | rgb);
        guiGraphics.fillGradient(bx + 1, by + 1, bx + bw - 1, by + bh - 1, 0xFF1D2234, 0xFF111421);

        // Subtle top inner highlight
        guiGraphics.fill(bx + 1, by + 1, bx + bw - 1, by + 2, 0x22FFFFFF);

        // Left accent bar + soft tint wash
        guiGraphics.fill(bx + 1, by + 1, bx + 4, by + bh - 1, 0xFF000000 | rgb);
        guiGraphics.fill(bx + 4, by + 1, bx + 22, by + bh - 1, 0x26000000 | rgb);

        // Scaled 12x12 item icon
        ItemStack icon = banner.icon();
        int textX = bx + 8;
        if (!icon.isEmpty()) {
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(bx + 6, by + 2, 0);
            guiGraphics.pose().scale(0.75f, 0.75f, 1.0f);
            guiGraphics.renderItem(icon, 0, 0);
            guiGraphics.pose().popPose();
            textX = bx + 21;
        }

        // Localized title
        Component title = banner.title();
        int titleWidth = this.font.width(title);
        guiGraphics.drawString(this.font, title, textX, by + 4, 0xFFF8FAFC, true);

        // Decorative rule extending to the right edge
        int lineStart = textX + titleWidth + 6;
        int lineEnd = bx + bw - 6;
        if (lineStart < lineEnd) {
            guiGraphics.fill(lineStart, by + 7, lineEnd, by + 8, 0x55000000 | rgb);
            guiGraphics.fill(lineStart, by + 8, lineEnd, by + 9, 0x22000000);
        }
    }

    @Unique
    private int mushokucraft$getStartRow() {
        int totalRows = (this.menu.items.size() + 9 - 1) / 9;
        int scrollableRows = Math.max(0, totalRows - 5);
        return Math.max(0, (int) ((double) (this.scrollOffs * (float) scrollableRows) + 0.5));
    }

    @Override
    public boolean mushokucraft$isHiddenSlot(Slot slot) {
        CreativeTabLayout.BuiltLayout layout = this.mushokucraft$activeLayout;
        if (layout == null || slot == null || slot.container instanceof Inventory) {
            return false;
        }
        int containerSlot = slot.getContainerSlot();
        if (containerSlot < 0 || containerSlot >= 45) {
            return false;
        }
        int startRow = mushokucraft$getStartRow();
        int absRow = startRow + (containerSlot / 9);
        int absSlot = absRow * 9 + (containerSlot % 9);
        return layout.isHiddenSlot(absRow, absSlot);
    }
}
