package com.mushokucraft.client.gui;

import com.mushokucraft.alchemy.ClientAlchemyState;
import com.mushokucraft.alchemy.plant.AlchemyPlant;
import com.mushokucraft.alchemy.plant.AlchemyPlants;
import com.mushokucraft.alchemy.plant.PlantAlchemyProperties;
import com.mushokucraft.alchemy.plant.PlantTrait;
import com.mushokucraft.client.gui.widget.FantasyButton;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;

public class HerbariumScreen extends Screen {
    private static final int BOOK_WIDTH = 356;
    private static final int BOOK_HEIGHT = 232;

    private final List<AlchemyPlant> plants;
    private int currentIndex = 0;
    private boolean indexMode = false;

    private FantasyButton prevButton;
    private FantasyButton nextButton;
    private FantasyButton indexButton;

    public HerbariumScreen() {
        this(null);
    }

    public HerbariumScreen(ResourceLocation initialPlantId) {
        super(Component.translatable("gui.mushokucraft.herbarium.title"));
        this.plants = AlchemyPlants.getAll();
        if (initialPlantId != null) {
            for (int i = 0; i < this.plants.size(); i++) {
                if (this.plants.get(i).getId().equals(initialPlantId)) {
                    this.currentIndex = i;
                    break;
                }
            }
        }
    }

    @Override
    protected void init() {
        super.init();
        int left = (this.width - BOOK_WIDTH) / 2;
        int top = (this.height - BOOK_HEIGHT) / 2;
        int btnY = top + BOOK_HEIGHT - 24;
        int btnH = 18;

        this.prevButton = this.addRenderableWidget(new FantasyButton(left + 12, btnY, 56, btnH,
                Component.translatable("gui.mushokucraft.herbarium.prev"), false, btn -> changePage(-1)));

        this.indexButton = this.addRenderableWidget(new FantasyButton(left + 74, btnY, 74, btnH,
                Component.translatable("gui.mushokucraft.herbarium.index_btn"), false, btn -> toggleIndexMode()));

        this.addRenderableWidget(new FantasyButton(left + BOOK_WIDTH / 2 + 22, btnY, 68, btnH,
                Component.translatable("gui.mushokucraft.ancient_manuscript.close"), true, btn -> {
            if (this.minecraft != null) {
                this.minecraft.setScreen(null);
            }
        }));

        this.nextButton = this.addRenderableWidget(new FantasyButton(left + BOOK_WIDTH - 12 - 56, btnY, 56, btnH,
                Component.translatable("gui.mushokucraft.herbarium.next"), false, btn -> changePage(1)));

        updateButtonStates();
    }

    private void toggleIndexMode() {
        this.indexMode = !this.indexMode;
        if (this.minecraft != null && this.minecraft.player != null) {
            this.minecraft.player.playSound(SoundEvents.BOOK_PAGE_TURN, 0.8f, 1.15f);
        }
        updateButtonStates();
    }

    private void changePage(int delta) {
        if (this.indexMode) return;
        int next = this.currentIndex + delta;
        if (next >= 0 && next < this.plants.size()) {
            this.currentIndex = next;
            if (this.minecraft != null && this.minecraft.player != null) {
                this.minecraft.player.playSound(SoundEvents.BOOK_PAGE_TURN, 0.8f, 1.0f);
            }
            updateButtonStates();
        }
    }

    private void updateButtonStates() {
        if (this.prevButton != null) this.prevButton.active = !this.indexMode && this.currentIndex > 0;
        if (this.nextButton != null) this.nextButton.active = !this.indexMode && this.currentIndex < this.plants.size() - 1;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && this.indexMode) {
            int clicked = getHoveredIndexSlot(mouseX, mouseY);
            if (clicked >= 0 && clicked < this.plants.size()) {
                this.currentIndex = clicked;
                this.indexMode = false;
                if (this.minecraft != null && this.minecraft.player != null) {
                    this.minecraft.player.playSound(SoundEvents.BOOK_PAGE_TURN, 0.8f, 1.0f);
                }
                updateButtonStates();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (!this.indexMode) {
            if (scrollY > 0 && this.currentIndex > 0) {
                changePage(-1);
                return true;
            } else if (scrollY < 0 && this.currentIndex < this.plants.size() - 1) {
                changePage(1);
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!this.indexMode) {
            if (keyCode == 263 && this.currentIndex > 0) {
                changePage(-1);
                return true;
            } else if (keyCode == 262 && this.currentIndex < this.plants.size() - 1) {
                changePage(1);
                return true;
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        renderBookBase(guiGraphics);
    }

    private void renderBookBase(GuiGraphics guiGraphics) {
        int left = (this.width - BOOK_WIDTH) / 2;
        int top = (this.height - BOOK_HEIGHT) / 2;

        // Leather cover + brass corner clasps
        guiGraphics.fill(left - 6, top - 6, left + BOOK_WIDTH + 6, top + BOOK_HEIGHT + 6, 0xFF1B100A);
        guiGraphics.fill(left - 3, top - 3, left + BOOK_WIDTH + 3, top + BOOK_HEIGHT + 3, 0xFF3E2718);

        int[] cx = {left - 6, left + BOOK_WIDTH + 1};
        int[] cy = {top - 6, top + BOOK_HEIGHT + 1};
        for (int x : cx) {
            for (int y : cy) {
                guiGraphics.fill(x, y, x + 5, y + 5, 0xFFC89B4B);
            }
        }

        // Parchment pages
        guiGraphics.fillGradient(left, top, left + BOOK_WIDTH / 2 - 2, top + BOOK_HEIGHT, 0xFFEEE0BD, 0xFFE2D0A0);
        guiGraphics.fill(left + BOOK_WIDTH / 2 - 2, top, left + BOOK_WIDTH / 2 + 2, top + BOOK_HEIGHT, 0xFF7D623D);
        guiGraphics.fill(left + BOOK_WIDTH / 2 - 1, top, left + BOOK_WIDTH / 2 + 1, top + BOOK_HEIGHT, 0xFF5C4426);
        guiGraphics.fillGradient(left + BOOK_WIDTH / 2 + 2, top, left + BOOK_WIDTH, top + BOOK_HEIGHT, 0xFFE2D0A0, 0xFFEEE0BD);

        // Page decorative borders
        guiGraphics.renderOutline(left + 8, top + 8, BOOK_WIDTH / 2 - 14, BOOK_HEIGHT - 38, 0x999A7B4D);
        guiGraphics.renderOutline(left + BOOK_WIDTH / 2 + 6, top + 8, BOOK_WIDTH / 2 - 14, BOOK_HEIGHT - 38, 0x999A7B4D);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        int left = (this.width - BOOK_WIDTH) / 2;
        int top = (this.height - BOOK_HEIGHT) / 2;

        if (this.indexMode) {
            renderIndexPages(guiGraphics, left, top, mouseX, mouseY);
        } else {
            AlchemyPlant plant = this.plants.get(this.currentIndex);
            boolean discovered = ClientAlchemyState.isDiscovered(plant.getId());
            renderLeftPage(guiGraphics, plant, discovered, left + 14, top + 14);
            renderRightPage(guiGraphics, plant, discovered, left + BOOK_WIDTH / 2 + 14, top + 14);
        }
    }

    private int getHoveredIndexSlot(double mouseX, double mouseY) {
        int left = (this.width - BOOK_WIDTH) / 2;
        int top = (this.height - BOOK_HEIGHT) / 2;
        int startXLeft = left + 20;
        int startXRight = left + BOOK_WIDTH / 2 + 18;
        int startY = top + 34;
        int cellW = 34;
        int cellH = 38;

        for (int i = 0; i < this.plants.size(); i++) {
            boolean rightPage = i >= 12;
            int localIdx = rightPage ? i - 12 : i;
            int col = localIdx % 4;
            int row = localIdx / 4;
            int sx = (rightPage ? startXRight : startXLeft) + col * cellW;
            int sy = startY + row * cellH;
            if (mouseX >= sx && mouseX <= sx + 28 && mouseY >= sy && mouseY <= sy + 28) {
                return i;
            }
        }
        return -1;
    }

    private void renderIndexPages(GuiGraphics guiGraphics, int left, int top, int mouseX, int mouseY) {
        int discoveredCount = 0;
        for (AlchemyPlant p : this.plants) {
            if (ClientAlchemyState.isDiscovered(p.getId())) discoveredCount++;
        }

        guiGraphics.drawString(this.font, Component.translatable("gui.mushokucraft.herbarium.index_title").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD),
                left + 16, top + 14, 0xFF5A1A10, false);
        String prog = discoveredCount + " / " + this.plants.size();
        guiGraphics.drawString(this.font, prog, left + BOOK_WIDTH - 16 - this.font.width(prog), top + 14, 0xFF4E342E, false);
        guiGraphics.fill(left + 16, top + 25, left + BOOK_WIDTH / 2 - 12, top + 26, 0xFF8A6E46);
        guiGraphics.fill(left + BOOK_WIDTH / 2 + 12, top + 25, left + BOOK_WIDTH - 16, top + 26, 0xFF8A6E46);

        int startXLeft = left + 20;
        int startXRight = left + BOOK_WIDTH / 2 + 18;
        int startY = top + 34;
        int cellW = 34;
        int cellH = 38;
        int hovered = getHoveredIndexSlot(mouseX, mouseY);

        for (int i = 0; i < this.plants.size(); i++) {
            AlchemyPlant p = this.plants.get(i);
            boolean rightPage = i >= 12;
            int localIdx = rightPage ? i - 12 : i;
            int col = localIdx % 4;
            int row = localIdx / 4;
            int sx = (rightPage ? startXRight : startXLeft) + col * cellW;
            int sy = startY + row * cellH;

            int traits = countTraits(p.getId());
            boolean isDiscovered = traits > 0;
            boolean isMastered = traits == PlantTrait.values().length;

            int bg = isDiscovered ? 0xFFD9C393 : 0xFF3A2E24;
            int outline = (i == hovered) ? 0xFFFFFFFF : (isMastered ? 0xFFD4AF37 : (isDiscovered ? 0xFF3E8E41 : 0xFF6B553E));

            guiGraphics.fill(sx, sy, sx + 28, sy + 28, bg);
            guiGraphics.renderOutline(sx, sy, 28, 28, outline);

            if (isDiscovered) {
                guiGraphics.renderItem(p.createItemStack(), sx + 6, sy + 6);
                String tStr = traits + "/6";
                guiGraphics.drawCenteredString(this.font, tStr, sx + 14, sy + 29, isMastered ? 0xFFB8860B : 0xFF4E342E);
            } else {
                guiGraphics.drawCenteredString(this.font, "?", sx + 14, sy + 10, 0xFF998877);
            }
        }

        if (hovered >= 0 && hovered < this.plants.size()) {
            AlchemyPlant p = this.plants.get(hovered);
            int traits = countTraits(p.getId());
            List<Component> tip = new ArrayList<>();
            if (traits > 0) {
                tip.add(p.getDisplayName().copy().withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
                tip.add(Component.translatable("gui.mushokucraft.herbarium.traits_count", traits, 6).withStyle(ChatFormatting.GREEN));
            } else {
                tip.add(Component.translatable("gui.mushokucraft.herbarium.unknown_title").withStyle(ChatFormatting.GRAY));
            }
            guiGraphics.renderComponentTooltip(this.font, tip, mouseX, mouseY);
        }
    }

    private static int countTraits(ResourceLocation plantId) {
        int count = 0;
        for (PlantTrait t : PlantTrait.values()) {
            if (ClientAlchemyState.isTraitDiscovered(plantId, t)) count++;
        }
        return count;
    }

    private void renderLeftPage(GuiGraphics guiGraphics, AlchemyPlant plant, boolean discovered, int x, int y) {
        int contentWidth = 148;
        if (!discovered) {
            Component title = Component.translatable("gui.mushokucraft.herbarium.unknown_title").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.BOLD);
            guiGraphics.drawWordWrap(this.font, title, x, y, contentWidth, 0xFF333333);

            Component subtitle = Component.translatable("gui.mushokucraft.herbarium.undiscovered_specimen").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC);
            guiGraphics.drawWordWrap(this.font, subtitle, x, y + 12, contentWidth, 0xFF666666);

            int boxSize = 42;
            int boxX = x + (contentWidth - boxSize) / 2;
            int boxY = y + 26;
            guiGraphics.fill(boxX, boxY, boxX + boxSize, boxY + boxSize, 0xFF221C16);
            guiGraphics.renderOutline(boxX, boxY, boxSize, boxSize, 0xFF5A4530);
            guiGraphics.drawCenteredString(this.font, "?", boxX + boxSize / 2, boxY + 16, 0xFFAAAAAA);

            int textY = boxY + boxSize + 8;
            guiGraphics.drawWordWrap(this.font, Component.translatable("gui.mushokucraft.herbarium.study_instruction"), x, textY, contentWidth, 0xFF4A3B2C);

            int propY = textY + 36;
            guiGraphics.fill(x, propY - 3, x + contentWidth, propY - 2, 0xFF9E8462);
            guiGraphics.drawString(this.font, "• " + Component.translatable("gui.mushokucraft.herbarium.prop_primary").getString() + ": ???", x, propY + 3, 0xFF705A44, false);
            guiGraphics.drawString(this.font, "• " + Component.translatable("gui.mushokucraft.herbarium.prop_heat").getString() + ": ???", x, propY + 14, 0xFF705A44, false);
            guiGraphics.drawString(this.font, "• " + Component.translatable("gui.mushokucraft.herbarium.prop_safety").getString() + ": ???", x, propY + 25, 0xFF705A44, false);
        } else {
            Component title = plant.getDisplayName().copy().withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD);
            guiGraphics.drawWordWrap(this.font, title, x, y, contentWidth, 0xFF5A1A10);

            Component botanical = plant.getBotanicalName().copy().withStyle(ChatFormatting.DARK_GREEN, ChatFormatting.ITALIC);
            guiGraphics.drawWordWrap(this.font, botanical, x, y + 12, contentWidth, 0xFF2A5520);

            int boxSize = 42;
            int boxX = x + (contentWidth - boxSize) / 2;
            int boxY = y + 26;
            guiGraphics.fill(boxX, boxY, boxX + boxSize, boxY + boxSize, 0xFFD8C496);
            guiGraphics.renderOutline(boxX, boxY, boxSize, boxSize, 0xFFA07B42);

            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(boxX + boxSize / 2.0f, boxY + boxSize / 2.0f, 100);
            guiGraphics.pose().scale(1.7f, 1.7f, 1.7f);
            guiGraphics.renderItem(plant.createItemStack(), -8, -8);
            guiGraphics.pose().popPose();

            // 6 Trait discovery pips under the box
            PlantTrait[] traits = PlantTrait.values();
            int pipStartX = x + (contentWidth - (traits.length * 10 - 4)) / 2;
            int pipY = boxY + boxSize + 3;
            for (int t = 0; t < traits.length; t++) {
                boolean known = ClientAlchemyState.isTraitDiscovered(plant.getId(), traits[t]);
                guiGraphics.fill(pipStartX + t * 10, pipY, pipStartX + t * 10 + 6, pipY + 4, known ? 0xFF2E7D32 : 0xFF8C7355);
            }

            PlantAlchemyProperties props = ClientAlchemyState.getProperties(plant);
            int lineY = pipY + 10;
            guiGraphics.fill(x, lineY - 3, x + contentWidth, lineY - 2, 0xFF9E8462);

            if (props != null) {
                boolean effKnown = ClientAlchemyState.isTraitDiscovered(plant.getId(), PlantTrait.PRIMARY_EFFECT);
                boolean manaKnown = ClientAlchemyState.isTraitDiscovered(plant.getId(), PlantTrait.MANA);
                boolean modKnown = ClientAlchemyState.isTraitDiscovered(plant.getId(), PlantTrait.MODIFIER);
                boolean sideKnown = ClientAlchemyState.isTraitDiscovered(plant.getId(), PlantTrait.SIDE_EFFECT);
                boolean heatKnown = ClientAlchemyState.isTraitDiscovered(plant.getId(), PlantTrait.HEAT);
                boolean safeKnown = ClientAlchemyState.isTraitDiscovered(plant.getId(), PlantTrait.SAFETY);

                if (effKnown && props.getPrimaryEffect() != null) {
                    Component effName = Component.translatable(props.getPrimaryEffect().value().getDescriptionId());
                    String amp = props.getPrimaryAmplifier() > 0 ? " " + (props.getPrimaryAmplifier() + 1) : "";
                    String durStr = props.getPrimaryEffect().value().isInstantenous()
                            ? Component.translatable("tooltip.mushokucraft.elixir.instant_duration").getString()
                            : (props.getPrimaryDurationTicks() / 20) + "с";
                    String text = "• " + effName.getString() + amp + " (" + durStr + ")";
                    guiGraphics.drawString(this.font, this.font.plainSubstrByWidth(text, contentWidth), x, lineY + 2, 0xFF1B5E20, false);
                } else {
                    guiGraphics.drawString(this.font, "• " + Component.translatable("gui.mushokucraft.herbarium.prop_primary").getString() + ": ???", x, lineY + 2, 0xFF665544, false);
                }
                lineY += 11;

                if (manaKnown) {
                    if (props.getManaRestoration() > 0) {
                        String text = "• Мана: +" + (int) props.getManaRestoration() + " мгн.";
                        guiGraphics.drawString(this.font, this.font.plainSubstrByWidth(text, contentWidth), x, lineY + 2, 0xFF0D47A1, false);
                    } else if (props.getManaRegenBonus() > 0) {
                        String text = "• Реген: +" + String.format(java.util.Locale.ROOT, "%.1f", props.getManaRegenBonus()) + "/с";
                        guiGraphics.drawString(this.font, this.font.plainSubstrByWidth(text, contentWidth), x, lineY + 2, 0xFF4A148C, false);
                    } else {
                        guiGraphics.drawString(this.font, "• Без мана-эффекта", x, lineY + 2, 0xFF555555, false);
                    }
                } else {
                    guiGraphics.drawString(this.font, "• Мана / Реген: ???", x, lineY + 2, 0xFF665544, false);
                }
                lineY += 11;

                if (modKnown) {
                    if (props.getDurationMultiplier() > 1.0f) {
                        int percent = (int) ((props.getDurationMultiplier() - 1.0f) * 100);
                        guiGraphics.drawString(this.font, "• Длительность: +" + percent + "%", x, lineY + 2, 0xFF006064, false);
                    } else if (props.getAmplifierModifier() > 0) {
                        guiGraphics.drawString(this.font, "• Сила зелья: +1 ур.", x, lineY + 2, 0xFFB71C1C, false);
                    } else {
                        guiGraphics.drawString(this.font, "• Без модификатора", x, lineY + 2, 0xFF555555, false);
                    }
                } else {
                    guiGraphics.drawString(this.font, "• Модификатор силы: ???", x, lineY + 2, 0xFF665544, false);
                }
                lineY += 11;

                if (sideKnown) {
                    if (props.getSideEffect() != null) {
                        Component debuff = Component.translatable(props.getSideEffect().value().getDescriptionId());
                        int debuffDur = props.getSideDurationTicks() / 20;
                        String text = "• Побочка: " + debuff.getString() + " (" + debuffDur + "с)";
                        guiGraphics.drawString(this.font, this.font.plainSubstrByWidth(text, contentWidth), x, lineY + 2, 0xFF8B0000, false);
                    } else {
                        guiGraphics.drawString(this.font, "• Чистый образец (без побочек)", x, lineY + 2, 0xFF2E7D32, false);
                    }
                } else {
                    guiGraphics.drawString(this.font, "• Побочный эффект: ???", x, lineY + 2, 0xFF665544, false);
                }
                lineY += 11;

                if (heatKnown) {
                    String heatText = "• Нагрев: " + props.getOptimalHeat().getDisplayName().getString();
                    guiGraphics.drawString(this.font, this.font.plainSubstrByWidth(heatText, contentWidth), x, lineY + 2, props.getOptimalHeat().getColor(), false);
                } else {
                    guiGraphics.drawString(this.font, "• " + Component.translatable("gui.mushokucraft.herbarium.prop_heat").getString() + ": ???", x, lineY + 2, 0xFF665544, false);
                }
                lineY += 11;

                if (safeKnown) {
                    if (props.isExplosive()) {
                        guiGraphics.drawString(this.font, "⚠ ВЗРЫВООПАСНО на лаве!", x, lineY + 2, 0xFFC62828, false);
                    } else {
                        guiGraphics.drawString(this.font, "• Термостабильно", x, lineY + 2, 0xFF4E342E, false);
                    }
                } else {
                    guiGraphics.drawString(this.font, "• " + Component.translatable("gui.mushokucraft.herbarium.prop_safety").getString() + ": ???", x, lineY + 2, 0xFF665544, false);
                }
            }
        }
    }

    private void renderRightPage(GuiGraphics guiGraphics, AlchemyPlant plant, boolean discovered, int x, int y) {
        int contentWidth = 148;

        guiGraphics.drawString(this.font, Component.translatable("gui.mushokucraft.herbarium.section_notes").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD), x, y, 0xFF5A1A10, false);
        String pageInfo = "[" + (this.currentIndex + 1) + " / " + this.plants.size() + "]";
        guiGraphics.drawString(this.font, pageInfo, x + contentWidth - this.font.width(pageInfo), y, 0xFF7A5E36, false);
        guiGraphics.fill(x, y + 10, x + contentWidth, y + 11, 0xFF8A6E46);

        int textY = y + 14;
        Component desc = discovered ? plant.getDescription() : Component.translatable("gui.mushokucraft.herbarium.secret_notes");
        guiGraphics.drawWordWrap(this.font, desc, x, textY, contentWidth, discovered ? 0xFF3E2723 : 0xFF5D4037);

        int descHeight = Math.max(26, this.font.wordWrapHeight(desc.getString(), contentWidth));

        int guideY = textY + descHeight + 6;
        guiGraphics.drawString(this.font, Component.translatable("gui.mushokucraft.herbarium.crafting_guide").withStyle(ChatFormatting.DARK_GREEN, ChatFormatting.BOLD), x, guideY, 0xFF1B5E20, false);
        guiGraphics.fill(x, guideY + 10, x + contentWidth, guideY + 11, 0xFF8A6E46);

        int stepY = guideY + 14;
        guiGraphics.drawString(this.font, Component.translatable("gui.mushokucraft.herbarium.step_water_cauldron"), x, stepY, 0xFF4E342E, false);
        stepY += 11;

        guiGraphics.drawString(this.font, Component.translatable("gui.mushokucraft.herbarium.step_insert_plants"), x, stepY, 0xFF4E342E, false);
        stepY += 11;

        boolean heatKnown = discovered && ClientAlchemyState.isTraitDiscovered(plant.getId(), PlantTrait.HEAT);
        PlantAlchemyProperties props = discovered ? ClientAlchemyState.getProperties(plant) : null;

        if (heatKnown && props != null) {
            String heatName = props.getOptimalHeat().getDisplayName().getString();
            Component heatComp = Component.translatable("gui.mushokucraft.herbarium.step_heat", heatName);
            guiGraphics.drawString(this.font, this.font.plainSubstrByWidth(heatComp.getString(), contentWidth), x, stepY, props.getOptimalHeat().getColor(), false);
        } else {
            guiGraphics.drawString(this.font, Component.translatable("gui.mushokucraft.herbarium.step_heat_unknown"), x, stepY, 0xFF705A44, false);
        }
        stepY += 11;

        guiGraphics.drawString(this.font, Component.translatable("gui.mushokucraft.herbarium.step_start_brewing"), x, stepY, 0xFF0D47A1, false);
        stepY += 11;

        boolean safeKnown = discovered && ClientAlchemyState.isTraitDiscovered(plant.getId(), PlantTrait.SAFETY);
        if (safeKnown && props != null) {
            if (props.isExplosive()) {
                guiGraphics.drawString(this.font, Component.translatable("gui.mushokucraft.herbarium.step_explosive"), x, stepY, 0xFFC62828, false);
            } else {
                guiGraphics.drawString(this.font, Component.translatable("gui.mushokucraft.herbarium.step_stable"), x, stepY, 0xFF2E7D32, false);
            }
        } else {
            guiGraphics.drawString(this.font, Component.translatable("gui.mushokucraft.herbarium.step_caution"), x, stepY, 0xFF5D4037, false);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
