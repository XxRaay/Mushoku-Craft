package com.mushokucraft.client.gui;

import com.mushokucraft.client.hud.ManaDisplayMode;
import com.mushokucraft.config.MushokuConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;

/**
 * In-game configuration screen for Mushoku Craft with client (HUD) and server tabs.
 */
public class MushokuConfigScreen extends Screen {
    private static final int COL_WIDTH = 200;
    private static final int COL_GAP = 12;
    private static final int BUTTON_HEIGHT = 20;
    private static final int ROW_SPACING = 24;

    private enum Tab {
        HUD("mushokucraft.configuration.tab.hud", false),
        MAGIC("mushokucraft.configuration.tab.magic", true),
        WORLD("mushokucraft.configuration.tab.world", true);

        final String titleKey;
        final boolean isServerSide;

        Tab(String titleKey, boolean isServerSide) {
            this.titleKey = titleKey;
            this.isServerSide = isServerSide;
        }
    }

    private final Screen parent;
    private Tab activeTab = Tab.HUD;

    public MushokuConfigScreen(Screen parent) {
        super(Component.translatable("mushokucraft.configuration.mushokucraft"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;

        // Top tabs
        int tabWidth = 114;
        int tabGap = 6;
        int tabsTotalWidth = tabWidth * 3 + tabGap * 2;
        int tabStartX = centerX - tabsTotalWidth / 2;
        Tab[] tabs = Tab.values();
        for (int i = 0; i < tabs.length; i++) {
            Tab tab = tabs[i];
            Button tabBtn = Button.builder(Component.translatable(tab.titleKey), btn -> {
                        this.activeTab = tab;
                        this.rebuildWidgets();
                    })
                    .bounds(tabStartX + i * (tabWidth + tabGap), 26, tabWidth, BUTTON_HEIGHT)
                    .build();
            tabBtn.active = (tab != this.activeTab);
            this.addRenderableWidget(tabBtn);
        }

        int startY = 68;
        int leftColX = centerX - COL_WIDTH - COL_GAP / 2;
        int rightColX = centerX + COL_GAP / 2;
        int singleColX = centerX - COL_WIDTH / 2;

        switch (this.activeTab) {
            case HUD -> initHudTab(singleColX, startY);
            case MAGIC -> initMagicTab(leftColX, rightColX, startY);
            case WORLD -> initWorldTab(leftColX, rightColX, startY);
        }

        // Bottom buttons: Reset & Done
        int bottomY = this.height - 28;
        this.addRenderableWidget(
                Button.builder(Component.translatable("mushokucraft.config.reset"), btn -> resetDefaults())
                        .bounds(centerX - 154, bottomY, 150, BUTTON_HEIGHT)
                        .build()
        );
        this.addRenderableWidget(
                Button.builder(CommonComponents.GUI_DONE, btn -> saveAndClose())
                        .bounds(centerX + 4, bottomY, 150, BUTTON_HEIGHT)
                        .build()
        );
    }

    private void initHudTab(int x, int startY) {
        this.addRenderableWidget(
                CycleButton.<ManaDisplayMode>builder(mode -> Component.translatable(mode.getTranslationKey()))
                        .withValues(ManaDisplayMode.values())
                        .withInitialValue(MushokuConfig.MANA_DISPLAY_MODE.get())
                        .withTooltip(mode -> Tooltip.create(Component.translatable("mushokucraft.config.mana_display_mode.tooltip")))
                        .create(
                                x, startY, COL_WIDTH, BUTTON_HEIGHT,
                                Component.translatable("mushokucraft.config.mana_display_mode"),
                                (btn, value) -> MushokuConfig.MANA_DISPLAY_MODE.set(value)
                        )
        );

        ConfigSlider opacitySlider = new ConfigSlider(
                x, startY + ROW_SPACING, COL_WIDTH, BUTTON_HEIGHT,
                0.3, 1.0, 0.05, MushokuConfig.MANA_BAR_OPACITY.get(),
                val -> Component.translatable("mushokucraft.config.mana_bar_opacity")
                        .append(": " + Math.round(val * 100.0) + "%"),
                MushokuConfig.MANA_BAR_OPACITY::set
        );
        opacitySlider.setTooltip(Tooltip.create(Component.translatable("mushokucraft.config.mana_bar_opacity.tooltip")));
        this.addRenderableWidget(opacitySlider);

        this.addRenderableWidget(
                CycleButton.onOffBuilder(MushokuConfig.SHOW_MANA_NUMBERS.get())
                        .withTooltip(val -> Tooltip.create(Component.translatable("mushokucraft.config.show_mana_numbers.tooltip")))
                        .create(
                                x, startY + ROW_SPACING * 2, COL_WIDTH, BUTTON_HEIGHT,
                                Component.translatable("mushokucraft.config.show_mana_numbers"),
                                (btn, value) -> MushokuConfig.SHOW_MANA_NUMBERS.set(value)
                        )
        );
    }

    private void initMagicTab(int leftX, int rightX, int startY) {
        // Row 0
        addDoubleSlider(leftX, startY, "mushokucraft.config.default_max_mana",
                20.0, 1000.0, 10.0, MushokuConfig.DEFAULT_MAX_MANA,
                val -> String.valueOf(Math.round(val)));
        addDoubleSlider(rightX, startY, "mushokucraft.config.max_mana_cap",
                1000.0, 100000.0, 1000.0, MushokuConfig.MAX_MANA_CAP,
                val -> String.valueOf(Math.round(val)));

        // Row 1
        addDoubleSlider(leftX, startY + ROW_SPACING, "mushokucraft.config.mana_regen_rate",
                0.0, 1.0, 0.01, MushokuConfig.DEFAULT_MANA_REGEN_RATE,
                val -> String.format("%.2f", val));
        addDoubleSlider(rightX, startY + ROW_SPACING, "mushokucraft.config.mana_growth_rate",
                0.0, 0.2, 0.005, MushokuConfig.MANA_GROWTH_RATE,
                val -> String.format("%.3f", val));

        // Row 2
        addDoubleSlider(leftX, startY + ROW_SPACING * 2, "mushokucraft.config.spell_mastery_per_cast",
                0.0, 0.05, 0.001, MushokuConfig.SPELL_MASTERY_PER_CAST,
                val -> String.format("%.3f", val));
        addDoubleSlider(rightX, startY + ROW_SPACING * 2, "mushokucraft.config.school_mastery_per_cast",
                0.0, 0.05, 0.001, MushokuConfig.SCHOOL_MASTERY_PER_CAST,
                val -> String.format("%.3f", val));

        // Row 3
        addBoolToggle(leftX, startY + ROW_SPACING * 3, "mushokucraft.config.enable_mana_growth_decay",
                MushokuConfig.ENABLE_MANA_GROWTH_DECAY);
        addBoolToggle(rightX, startY + ROW_SPACING * 3, "mushokucraft.config.allow_sword_arts_mana_growth",
                MushokuConfig.ALLOW_SWORD_ARTS_MANA_GROWTH);

        // Row 4
        addBoolToggle(leftX, startY + ROW_SPACING * 4, "mushokucraft.config.show_mana_growth_notifications",
                MushokuConfig.SHOW_MANA_GROWTH_NOTIFICATIONS);
    }

    private void initWorldTab(int leftX, int rightX, int startY) {
        // Row 0: Touki
        addDoubleSlider(leftX, startY, "mushokucraft.config.touki_min_mastery",
                0.0, 1.0, 0.05, MushokuConfig.TOUKI_MIN_MASTERY,
                val -> Math.round(val * 100.0) + "%");
        addDoubleSlider(rightX, startY, "mushokucraft.config.touki_damage_base",
                0.0, 20.0, 0.5, MushokuConfig.TOUKI_DAMAGE_BASE,
                val -> String.format("%.1f", val));

        // Row 1: Touki & Dungeon entry
        addDoubleSlider(leftX, startY + ROW_SPACING, "mushokucraft.config.touki_damage_scaling",
                0.0, 30.0, 0.5, MushokuConfig.TOUKI_DAMAGE_SCALING,
                val -> String.format("%.1f", val));
        addDoubleSlider(rightX, startY + ROW_SPACING, "mushokucraft.config.teleport_dungeon_entry_mana",
                0.0, 500.0, 10.0, MushokuConfig.TELEPORT_DUNGEON_ENTRY_MANA,
                val -> String.valueOf(Math.round(val)));

        // Row 2: Dungeon toggles
        addBoolToggle(leftX, startY + ROW_SPACING * 2, "mushokucraft.config.dungeon_trigger_in_creative",
                MushokuConfig.DUNGEON_TRIGGER_IN_CREATIVE);
        addBoolToggle(rightX, startY + ROW_SPACING * 2, "mushokucraft.config.dungeon_allow_torch_placement",
                MushokuConfig.DUNGEON_ALLOW_TORCH_PLACEMENT);

        // Row 3
        addBoolToggle(leftX, startY + ROW_SPACING * 3, "mushokucraft.config.dungeon_protect_structures",
                MushokuConfig.DUNGEON_PROTECT_STRUCTURES);
    }

    private void addBoolToggle(int x, int y, String key, MushokuConfig.ConfigValue<Boolean> target) {
        this.addRenderableWidget(
                CycleButton.onOffBuilder(target.get())
                        .create(
                                x, y, COL_WIDTH, BUTTON_HEIGHT,
                                Component.translatable(key),
                                (btn, value) -> target.set(value)
                        )
        );
    }

    private void addDoubleSlider(int x, int y, String key, double min, double max, double step,
                                 MushokuConfig.ConfigValue<Double> target, DoubleFunction<String> formatter) {
        this.addRenderableWidget(new ConfigSlider(
                x, y, COL_WIDTH, BUTTON_HEIGHT,
                min, max, step, target.get(),
                val -> Component.translatable(key).append(": " + formatter.apply(val)),
                target::set
        ));
    }

    private void resetDefaults() {
        MushokuConfig.MANA_DISPLAY_MODE.reset();
        MushokuConfig.MANA_BAR_OPACITY.reset();
        MushokuConfig.SHOW_MANA_NUMBERS.reset();
        MushokuConfig.DEFAULT_MAX_MANA.reset();
        MushokuConfig.DEFAULT_MANA_REGEN_RATE.reset();
        MushokuConfig.MANA_GROWTH_RATE.reset();
        MushokuConfig.MAX_MANA_CAP.reset();
        MushokuConfig.ENABLE_MANA_GROWTH_DECAY.reset();
        MushokuConfig.ALLOW_SWORD_ARTS_MANA_GROWTH.reset();
        MushokuConfig.SHOW_MANA_GROWTH_NOTIFICATIONS.reset();
        MushokuConfig.SPELL_MASTERY_PER_CAST.reset();
        MushokuConfig.SCHOOL_MASTERY_PER_CAST.reset();
        MushokuConfig.TOUKI_MIN_MASTERY.reset();
        MushokuConfig.TOUKI_DAMAGE_BASE.reset();
        MushokuConfig.TOUKI_DAMAGE_SCALING.reset();
        MushokuConfig.TELEPORT_DUNGEON_ENTRY_MANA.reset();
        MushokuConfig.DUNGEON_TRIGGER_IN_CREATIVE.reset();
        MushokuConfig.DUNGEON_ALLOW_TORCH_PLACEMENT.reset();
        MushokuConfig.DUNGEON_PROTECT_STRUCTURES.reset();
        this.rebuildWidgets();
    }

    private void saveAndClose() {
        MushokuConfig.save();
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }

    @Override
    public void onClose() {
        saveAndClose();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 10, 0xFFFFFF);
        if (this.activeTab.isServerSide) {
            graphics.drawCenteredString(this.font, Component.translatable("mushokucraft.configuration.server_note"), this.width / 2, 52, 0xFFCC66);
        } else {
            graphics.drawCenteredString(this.font, Component.translatable("mushokucraft.configuration.client_note"), this.width / 2, 52, 0xAAAAAA);
        }
    }

    private static class ConfigSlider extends AbstractSliderButton {
        private final double min;
        private final double max;
        private final double step;
        private final DoubleFunction<Component> labelProvider;
        private final DoubleConsumer onChanged;

        public ConfigSlider(int x, int y, int width, int height, double min, double max, double step,
                            double currentVal, DoubleFunction<Component> labelProvider, DoubleConsumer onChanged) {
            super(x, y, width, height, Component.empty(), clampRatio((currentVal - min) / (max - min)));
            this.min = min;
            this.max = max;
            this.step = step;
            this.labelProvider = labelProvider;
            this.onChanged = onChanged;
            updateMessage();
        }

        private static double clampRatio(double ratio) {
            return Math.max(0.0, Math.min(1.0, ratio));
        }

        private double getSnappedValue() {
            double raw = this.min + this.value * (this.max - this.min);
            if (this.step > 0) {
                raw = Math.round(raw / this.step) * this.step;
            }
            return Math.max(this.min, Math.min(this.max, raw));
        }

        @Override
        protected void updateMessage() {
            this.setMessage(this.labelProvider.apply(getSnappedValue()));
        }

        @Override
        protected void applyValue() {
            this.onChanged.accept(getSnappedValue());
        }
    }
}
