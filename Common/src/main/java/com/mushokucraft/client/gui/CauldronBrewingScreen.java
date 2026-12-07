package com.mushokucraft.client.gui;

import com.mushokucraft.alchemy.ClientAlchemyState;
import com.mushokucraft.alchemy.plant.AlchemyPlant;
import com.mushokucraft.alchemy.plant.AlchemyPlants;
import com.mushokucraft.alchemy.plant.HeatLevel;
import com.mushokucraft.alchemy.plant.PlantAlchemyProperties;
import com.mushokucraft.alchemy.plant.PlantTrait;
import com.mushokucraft.alchemy.plant.WorldSeedAlchemyGenerator;
import com.mushokucraft.client.gui.widget.FantasyButton;
import com.mushokucraft.data.PlayerMasteryData;
import com.mushokucraft.data.PlayerMasteryProvider;
import com.mushokucraft.network.CompleteBrewingPacket;
import com.mushokucraft.network.FailBrewingPacket;
import dev.architectury.networking.NetworkManager;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

public class CauldronBrewingScreen extends Screen {
    private static final int GUI_WIDTH = 296;
    private static final int GUI_HEIGHT = 256;

    private final BlockPos pos;
    private final HeatLevel currentHeat;
    private final List<AlchemyPlant> plants = new ArrayList<>();
    private final List<PlantAlchemyProperties> plantProps = new ArrayList<>();

    // Crucible minigame state
    private float needlePos = 50.0f;
    private float prevNeedlePos = 50.0f;
    private float needleVel = 0.0f;
    private float stability = 100.0f;
    private float progress = 0.0f;
    private float pressure = 15.0f;
    private int ventCooldown = 0;

    private boolean isHoldingChannel = false;
    private int ticksActive = 0;

    // Volatile Surge Flare
    private boolean flareActive = false;
    private int flareX = 0;
    private int flareY = 0;
    private int flareTicksRemaining = 0;
    private int flareMaxTicks = 26;

    // Thermal mechanics
    private int heatMatches = 0;
    private boolean thermalResonance = false;
    private boolean isExplosiveRisk = false;
    private float sweetWidth = 30.0f;
    private float sweetCenter = 50.0f;
    private float prevSweetCenter = 50.0f;
    private float sweetMin = 35.0f;
    private float sweetMax = 65.0f;
    private float masterpieceThreshold = 85.0f;
    private int fluidColor = 0x3366CC;

    public CauldronBrewingScreen(BlockPos pos, HeatLevel currentHeat, List<ResourceLocation> ingredients) {
        super(Component.translatable("gui.mushokucraft.crucible.title"));
        this.pos = pos;
        this.currentHeat = currentHeat;

        long seed = ClientAlchemyState.getClientSeed();
        int rSum = 0, gSum = 0, bSum = 0;

        for (ResourceLocation id : ingredients) {
            AlchemyPlant p = AlchemyPlants.getById(id);
            if (p != null) {
                this.plants.add(p);
                PlantAlchemyProperties props = WorldSeedAlchemyGenerator.getProperties(seed, p);
                this.plantProps.add(props);

                int col = props.getLiquidColor();
                rSum += (col >> 16) & 0xFF;
                gSum += (col >> 8) & 0xFF;
                bSum += col & 0xFF;

                if (props.getOptimalHeat() == currentHeat) {
                    this.heatMatches++;
                }
                if (props.isExplosive() && currentHeat == HeatLevel.LAVA) {
                    this.isExplosiveRisk = true;
                }
            }
        }

        if (!this.plantProps.isEmpty()) {
            int c = this.plantProps.size();
            this.fluidColor = ((rSum / c) << 16) | ((gSum / c) << 8) | (bSum / c);
            this.thermalResonance = this.heatMatches == c;
        }

        if (this.thermalResonance) {
            this.sweetWidth = 34.0f;
            this.masterpieceThreshold = 80.0f;
        } else if (this.heatMatches > 0) {
            this.sweetWidth = 28.0f;
            this.masterpieceThreshold = 85.0f;
        } else {
            this.sweetWidth = currentHeat == HeatLevel.LAVA ? 24.0f : 26.0f;
            this.masterpieceThreshold = 92.0f;
        }
        this.sweetMin = 50.0f - this.sweetWidth / 2.0f;
        this.sweetMax = 50.0f + this.sweetWidth / 2.0f;
    }

    @Override
    protected void init() {
        super.init();
        int left = (this.width - GUI_WIDTH) / 2;
        int top = (this.height - GUI_HEIGHT) / 2;

        this.addRenderableWidget(new FantasyButton(left + 14, top + GUI_HEIGHT - 24, 96, 16,
                Component.translatable("gui.mushokucraft.crucible.vent_btn"), false, btn -> ventPressure()));

        this.addRenderableWidget(new FantasyButton(left + GUI_WIDTH - 78, top + GUI_HEIGHT - 24, 68, 16,
                Component.translatable("gui.mushokucraft.ancient_manuscript.close"), true, btn -> {
            onFail(false);
            if (this.minecraft != null) {
                this.minecraft.setScreen(null);
            }
        }));
    }

    private void ventPressure() {
        if (this.ventCooldown > 0) return;
        this.ventCooldown = 10;
        this.pressure = Math.max(0.0f, this.pressure - 38.0f);
        this.needleVel -= 2.2f;
        if (this.minecraft != null && this.minecraft.player != null) {
            this.minecraft.player.playSound(SoundEvents.FIRE_EXTINGUISH, 0.55f, 1.5f);
        }
    }

    @Override
    public void tick() {
        super.tick();
        this.ticksActive++;
        this.prevNeedlePos = this.needlePos;
        this.prevSweetCenter = this.sweetCenter;
        if (this.ventCooldown > 0) {
            this.ventCooldown--;
        }

        // Drifting resonance zone
        float driftSpeed = this.currentHeat == HeatLevel.LAVA ? 0.055f : (this.currentHeat == HeatLevel.SOUL_FIRE ? 0.032f : 0.042f);
        float driftAmp = this.thermalResonance ? 14.0f : 18.0f;
        this.sweetCenter = 50.0f + Mth.sin(this.ticksActive * driftSpeed) * driftAmp;
        this.sweetMin = this.sweetCenter - this.sweetWidth / 2.0f;
        this.sweetMax = this.sweetCenter + this.sweetWidth / 2.0f;

        // 1. Mana channeling physics
        boolean channeling = this.isHoldingChannel;
        PlayerMasteryData mastery = this.minecraft != null && this.minecraft.player != null ?
                PlayerMasteryProvider.get(this.minecraft.player) : null;

        int manaInterval = this.currentHeat == HeatLevel.SOUL_FIRE ? 12 : 8;
        if (channeling) {
            if (mastery != null && mastery.getMana() > 0.5f) {
                this.needleVel += 1.38f;
                if (this.ticksActive % manaInterval == 0) {
                    mastery.consumeMana(1.0f);
                    if (this.minecraft != null && this.minecraft.player != null) {
                        this.minecraft.player.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 0.35f, 1.4f);
                    }
                }
            } else {
                channeling = false;
            }
        }

        // Pressure buildup (faster on Lava and while channeling)
        float pressureRate = this.currentHeat == HeatLevel.LAVA ? 0.38f : (this.currentHeat == HeatLevel.SOUL_FIRE ? 0.22f : 0.25f);
        if (channeling) {
            pressureRate += 0.16f;
        }
        this.pressure = Math.min(100.0f, this.pressure + pressureRate);
        if (this.pressure > 75.0f) {
            this.stability -= 0.45f;
            if (this.ticksActive % 12 == 0 && this.minecraft != null && this.minecraft.player != null) {
                this.minecraft.player.playSound(SoundEvents.LAVA_AMBIENT, 0.3f, 1.7f);
            }
        }
        if (this.pressure >= 100.0f) {
            this.pressure = 68.0f;
            this.stability -= (this.isExplosiveRisk ? 35.0f : 24.0f);
            this.needleVel += (Math.random() < 0.5 ? -5.0f : 5.0f);
            if (this.minecraft != null && this.minecraft.player != null) {
                this.minecraft.player.playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.55f, 1.5f);
            }
        }

        // Cooling pull (stronger on Campfire when mismatch)
        float coolingPull = (this.currentHeat == HeatLevel.CAMPFIRE && !this.thermalResonance) ? 0.75f : 0.62f;
        this.needleVel -= coolingPull;

        // Thermal wave oscillations (stronger on Lava, gentler on Soul Fire)
        float waveAmp = this.currentHeat == HeatLevel.LAVA ? 0.85f : (this.currentHeat == HeatLevel.SOUL_FIRE ? 0.40f : 0.55f);
        if (this.thermalResonance) {
            waveAmp *= 0.80f;
        }
        float wave = Mth.sin(this.ticksActive * 0.13f) * waveAmp + Mth.cos(this.ticksActive * 0.25f) * (waveAmp * 0.55f);
        this.needleVel += wave;

        // Apply velocity with damping
        this.needleVel *= 0.88f;
        this.needlePos = Mth.clamp(this.needlePos + this.needleVel, 0.0f, 100.0f);

        // 2. Sweet spot evaluation
        boolean inSweetSpot = this.needlePos >= this.sweetMin && this.needlePos <= this.sweetMax;

        if (inSweetSpot) {
            float speedMult = this.thermalResonance ? 1.25f
                    : (this.heatMatches == 0 && this.currentHeat == HeatLevel.CAMPFIRE ? 0.75f
                    : (this.currentHeat == HeatLevel.LAVA ? 1.12f : 1.0f));
            this.progress += 0.32f * speedMult;

            if (this.thermalResonance && this.pressure < 60.0f && this.stability < 100.0f) {
                this.stability = Math.min(100.0f, this.stability + 0.02f);
            }
            if (this.ticksActive % 12 == 0 && this.minecraft != null && this.minecraft.player != null) {
                this.minecraft.player.playSound(SoundEvents.BREWING_STAND_BREW, 0.35f, 1.2f);
            }
        } else {
            float penalty = (this.needlePos < this.sweetMin ? 0.40f : 0.58f);
            if (this.heatMatches == 0) {
                penalty *= 1.45f;
            } else if (!this.thermalResonance) {
                penalty *= 1.15f;
            }
            this.stability -= penalty;

            if (this.ticksActive % 10 == 0 && this.minecraft != null && this.minecraft.player != null) {
                this.minecraft.player.playSound(SoundEvents.FIRE_EXTINGUISH, 0.25f, 1.6f);
            }
        }

        // 3. Surge Flare spawns (more frequent on Lava)
        int flareInterval = this.currentHeat == HeatLevel.LAVA ? 46 : 62;
        if (!this.flareActive && this.ticksActive % flareInterval == 0 && Math.random() < 0.78) {
            this.flareActive = true;
            this.flareMaxTicks = this.currentHeat == HeatLevel.LAVA ? 22 : 26;
            this.flareTicksRemaining = this.flareMaxTicks;
            int left = (this.width - GUI_WIDTH) / 2;
            int top = (this.height - GUI_HEIGHT) / 2;
            this.flareX = left + 44 + (int) (Math.random() * (GUI_WIDTH - 88));
            this.flareY = top + 68 + (int) (Math.random() * 38);

            if (this.minecraft != null && this.minecraft.player != null) {
                this.minecraft.player.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.7f, 1.8f);
            }
        }

        if (this.flareActive) {
            this.flareTicksRemaining--;
            if (this.flareTicksRemaining <= 0) {
                this.flareActive = false;
                this.stability -= this.isExplosiveRisk ? 18.0f : 13.0f;
                this.needleVel += (Math.random() < 0.5 ? -4.2f : 4.2f);
                if (this.minecraft != null && this.minecraft.player != null) {
                    this.minecraft.player.playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.45f, 1.8f);
                }
            }
        }

        // 4. Win / Loss conditions
        if (this.stability <= 0.0f) {
            onFail(this.isExplosiveRisk);
            if (this.minecraft != null) {
                this.minecraft.setScreen(null);
            }
            return;
        }

        if (this.progress >= 100.0f) {
            onSuccess();
            if (this.minecraft != null) {
                this.minecraft.setScreen(null);
            }
        }
    }

    private void onSuccess() {
        float quality = Mth.clamp(this.stability / 100.0f, 0.0f, 1.0f);
        NetworkManager.sendToServer(new CompleteBrewingPacket(this.pos, quality));
    }

    private void onFail(boolean exploded) {
        NetworkManager.sendToServer(new FailBrewingPacket(this.pos, exploded));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            if (this.flareActive) {
                double dist = Math.hypot(mouseX - this.flareX, mouseY - this.flareY);
                if (dist <= 18.0) {
                    dispelFlare();
                    return true;
                }
            }
            this.isHoldingChannel = true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void dispelFlare() {
        this.flareActive = false;
        this.stability = Math.min(100.0f, this.stability + 6.0f);
        this.progress = Math.min(100.0f, this.progress + 2.5f);
        if (this.minecraft != null && this.minecraft.player != null) {
            this.minecraft.player.playSound(SoundEvents.ARROW_HIT_PLAYER, 0.8f, 1.5f);
        }
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            this.isHoldingChannel = false;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 32) { // Space
            this.isHoldingChannel = true;
            return true;
        }
        if (keyCode == 70 && this.flareActive) { // F
            dispelFlare();
            return true;
        }
        if (keyCode == 82) { // R - Vent Steam Pressure
            ventPressure();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 32) {
            this.isHoldingChannel = false;
            return true;
        }
        return super.keyReleased(keyCode, scanCode, modifiers);
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        renderCrucibleFrame(guiGraphics, partialTick);
    }

    private void renderCrucibleFrame(GuiGraphics guiGraphics, float partialTick) {
        int left = (this.width - GUI_WIDTH) / 2;
        int top = (this.height - GUI_HEIGHT) / 2;

        // Outer shadow & dark obsidian/iron border
        guiGraphics.fill(left - 6, top - 6, left + GUI_WIDTH + 6, top + GUI_HEIGHT + 6, 0xCC090706);
        guiGraphics.fill(left - 3, top - 3, left + GUI_WIDTH + 3, top + GUI_HEIGHT + 3, 0xFF2D231B);
        guiGraphics.fillGradient(left, top, left + GUI_WIDTH, top + GUI_HEIGHT, 0xFF1F1915, 0xFF14100D);

        // Ornate bronze inner frame + corner rivets
        guiGraphics.renderOutline(left + 5, top + 5, GUI_WIDTH - 10, GUI_HEIGHT - 10, 0xFF7D5E38);
        guiGraphics.renderOutline(left + 7, top + 7, GUI_WIDTH - 14, GUI_HEIGHT - 14, 0x44C89B54);

        int[] rx = {left + 7, left + GUI_WIDTH - 11};
        int[] ry = {top + 7, top + GUI_HEIGHT - 11};
        for (int x : rx) {
            for (int y : ry) {
                guiGraphics.fill(x, y, x + 4, y + 4, 0xFFC89B54);
            }
        }

        // Fluid reservoir chamber
        int potX = left + 16;
        int potY = top + 56;
        int potW = GUI_WIDTH - 32;
        int potH = 52;

        guiGraphics.fill(potX - 1, potY - 1, potX + potW + 1, potY + potH + 1, 0xFF4A3828);
        guiGraphics.fill(potX, potY, potX + potW, potY + potH, 0xFF0A0807);

        // Animated liquid surface with sine wave
        float animTime = this.ticksActive + partialTick;
        int baseTop = potY + 10;
        int darkFluid = darkenColor(this.fluidColor, 0.45f);

        for (int x = potX + 1; x < potX + potW - 1; x += 2) {
            float wave = Mth.sin(animTime * 0.14f + (x - potX) * 0.08f) * 2.0f;
            int surfaceY = (int) (baseTop + wave);
            guiGraphics.fillGradient(x, surfaceY, Math.min(x + 2, potX + potW - 1), potY + potH - 1,
                    0xDD000000 | this.fluidColor, 0xEE000000 | darkFluid);
            // Bright meniscus highlight
            guiGraphics.fill(x, surfaceY, Math.min(x + 2, potX + potW - 1), surfaceY + 1, 0x66FFFFFF);
        }

        // Animated heat flames under the reservoir
        int flameY = potY + potH + 1;
        int flameColor = this.currentHeat.getColor();
        for (int fx = potX + 4; fx < potX + potW - 4; fx += 8) {
            float flicker = 0.5f + 0.5f * Mth.sin(animTime * 0.35f + fx * 0.4f);
            int fh = 2 + (int) (flicker * 3);
            guiGraphics.fill(fx, flameY, fx + 5, flameY + fh, (0xAA << 24) | (flameColor & 0x00FFFFFF));
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        int left = (this.width - GUI_WIDTH) / 2;
        int top = (this.height - GUI_HEIGHT) / 2;
        float animTime = this.ticksActive + partialTick;

        // Title
        Component title = Component.translatable("gui.mushokucraft.crucible.title").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);
        guiGraphics.drawCenteredString(this.font, title, left + GUI_WIDTH / 2, top + 11, 0xFFE5C46D);

        // Ingredients row at top (up to 3 slots)
        int slotSize = 24;
        int slotGap = 10;
        int totalW = this.plants.size() * slotSize + Math.max(0, this.plants.size() - 1) * slotGap;
        int iconStartX = left + (GUI_WIDTH - totalW) / 2;
        int hoveredIndex = -1;

        for (int i = 0; i < this.plants.size(); i++) {
            AlchemyPlant p = this.plants.get(i);
            PlantAlchemyProperties props = this.plantProps.get(i);
            int ix = iconStartX + i * (slotSize + slotGap);
            int iy = top + 25;

            boolean heatKnown = ClientAlchemyState.isTraitDiscovered(p.getId(), PlantTrait.HEAT);
            boolean matches = props.getOptimalHeat() == this.currentHeat;
            int borderCol = !heatKnown ? 0xFF7E6548 : (matches ? 0xFF2ECC71 : 0xFFE67E22);

            guiGraphics.fill(ix, iy, ix + slotSize, iy + slotSize, 0xFF241D17);
            guiGraphics.renderOutline(ix, iy, slotSize, slotSize, borderCol);
            guiGraphics.renderItem(p.createItemStack(), ix + 4, iy + 4);

            // Corner match indicator
            if (heatKnown) {
                String badge = matches ? "✓" : "!";
                int badgeCol = matches ? 0xFF55FF55 : 0xFFFFAA00;
                guiGraphics.drawString(this.font, badge, ix + slotSize - 6, iy + 1, badgeCol, true);
            }

            if (mouseX >= ix && mouseX <= ix + slotSize && mouseY >= iy && mouseY <= iy + slotSize) {
                hoveredIndex = i;
            }
        }

        // Fluid bubbles & thermal status badge
        int potX = left + 16;
        int potY = top + 56;
        int potW = GUI_WIDTH - 32;
        int bubbleCount = this.currentHeat == HeatLevel.LAVA ? 10 : 6;
        float bubbleSpeed = this.currentHeat == HeatLevel.LAVA ? 3.2f : 1.8f;

        for (int b = 0; b < bubbleCount; b++) {
            int bx = potX + 10 + ((b * 41 + (int) (animTime * 1.5f)) % (potW - 20));
            int by = potY + 46 - ((b * 17 + (int) (animTime * bubbleSpeed)) % 34);
            int size = (b % 3 == 0) ? 3 : 2;
            guiGraphics.fill(bx, by, bx + size, by + size, 0x99FFFFFF);
        }

        // Thermal badge inside chamber
        if (this.isExplosiveRisk) {
            Component warn = Component.translatable("gui.mushokucraft.crucible.explosive_warn");
            guiGraphics.drawString(this.font, warn, potX + 5, potY + 3, 0xFFFF5555, true);
        } else if (this.thermalResonance) {
            Component res = Component.translatable("gui.mushokucraft.crucible.thermal_resonance");
            guiGraphics.drawString(this.font, res, potX + 5, potY + 3, 0xFF55FF88, true);
        } else if (this.heatMatches == 0) {
            Component mis = Component.translatable("gui.mushokucraft.crucible.thermal_mismatch");
            guiGraphics.drawString(this.font, mis, potX + 5, potY + 3, 0xFFFFAA44, true);
        }

        // Resonance Needle Gauge
        int gaugeX = left + 18;
        int gaugeY = top + 120;
        int gaugeW = GUI_WIDTH - 36;
        int gaugeH = 16;

        guiGraphics.fill(gaugeX, gaugeY, gaugeX + gaugeW, gaugeY + gaugeH, 0xFF0E0E0E);
        guiGraphics.renderOutline(gaugeX, gaugeY, gaugeW, gaugeH, 0xFF6E553A);

        float interpCenter = Mth.lerp(partialTick, this.prevSweetCenter, this.sweetCenter);
        float interpMin = interpCenter - this.sweetWidth / 2.0f;
        float interpMax = interpCenter + this.sweetWidth / 2.0f;
        int sweetStart = gaugeX + (int) (gaugeW * (interpMin / 100.0f));
        int sweetEnd = gaugeX + (int) (gaugeW * (interpMax / 100.0f));

        // Cold, Sweet, Hot zones
        guiGraphics.fill(gaugeX + 1, gaugeY + 1, sweetStart, gaugeY + gaugeH - 1, 0x991A3B5C);
        float interpNeedle = Mth.lerp(partialTick, this.prevNeedlePos, this.needlePos);
        boolean inSweet = interpNeedle >= interpMin && interpNeedle <= interpMax;
        int sweetColor = inSweet ? 0xDD2ECC71 : 0x99238A4F;
        guiGraphics.fill(sweetStart, gaugeY + 1, sweetEnd, gaugeY + gaugeH - 1, sweetColor);
        guiGraphics.fill(sweetEnd, gaugeY + 1, gaugeX + gaugeW - 1, gaugeY + gaugeH - 1, 0x998C1D1D);

        // Zone labels
        guiGraphics.drawString(this.font, Component.translatable("gui.mushokucraft.crucible.cold"), gaugeX + 4, gaugeY + 4, 0xFF88BBEE, false);
        guiGraphics.drawCenteredString(this.font, Component.translatable("gui.mushokucraft.crucible.sweet_spot"), (sweetStart + sweetEnd) / 2, gaugeY + 4, 0xFFFFFFFF);
        Component hotComp = Component.translatable("gui.mushokucraft.crucible.hot");
        guiGraphics.drawString(this.font, hotComp, gaugeX + gaugeW - this.font.width(hotComp) - 4, gaugeY + 4, 0xFFFF8888, false);

        // Smooth Needle
        int needlePx = gaugeX + (int) (gaugeW * (interpNeedle / 100.0f));
        guiGraphics.fill(needlePx - 2, gaugeY - 3, needlePx + 2, gaugeY + gaugeH + 3, 0xFFFFFFFF);
        guiGraphics.fill(needlePx - 1, gaugeY - 2, needlePx + 1, gaugeY + gaugeH + 2, 0xFFFFD700);

        // Bottom Bars: Stability, Progress, Pressure, Mana
        int barW = GUI_WIDTH - 36;
        int barY1 = top + 142;
        int barY2 = top + 162;
        int barY3 = top + 182;
        int barY4 = top + 202;

        // 1. Stability Bar + Masterpiece Marker
        guiGraphics.drawString(this.font, Component.translatable("gui.mushokucraft.crucible.stability", (int) this.stability), gaugeX, barY1, 0xFFE0B882, false);
        int stabFill = (int) (barW * (this.stability / 100.0f));
        int stabColor = this.stability >= this.masterpieceThreshold ? 0xFF2ECC71 : (this.stability > 30 ? 0xFFF39C12 : 0xFFE74C3C);
        guiGraphics.fill(gaugeX, barY1 + 10, gaugeX + barW, barY1 + 14, 0xFF1A1A1A);
        guiGraphics.fill(gaugeX, barY1 + 10, gaugeX + stabFill, barY1 + 14, stabColor);
        int mpTickX = gaugeX + (int) (barW * (this.masterpieceThreshold / 100.0f));
        guiGraphics.fill(mpTickX, barY1 + 9, mpTickX + 2, barY1 + 15, 0xFFFFD700);

        // 2. Progress Bar
        guiGraphics.drawString(this.font, Component.translatable("gui.mushokucraft.crucible.progress", (int) this.progress), gaugeX, barY2, 0xFF77DDAA, false);
        int progFill = (int) (barW * (this.progress / 100.0f));
        guiGraphics.fill(gaugeX, barY2 + 10, gaugeX + barW, barY2 + 14, 0xFF1A1A1A);
        guiGraphics.fillGradient(gaugeX, barY2 + 10, gaugeX + progFill, barY2 + 14, 0xFF3498DB, 0xFF1ABC9C);

        // 3. Pressure Bar (Danger > 75%)
        boolean highPressure = this.pressure > 75.0f;
        int pressTextCol = highPressure ? ((this.ticksActive % 8 < 4) ? 0xFFFF4444 : 0xFFFFAA44) : 0xFFDDDDAA;
        guiGraphics.drawString(this.font, Component.translatable("gui.mushokucraft.crucible.pressure", (int) this.pressure), gaugeX, barY3, pressTextCol, false);
        int pressFill = (int) (barW * (this.pressure / 100.0f));
        int pressCol = highPressure ? 0xFFE74C3C : (this.pressure > 50.0f ? 0xFFE67E22 : 0xFF95A5A6);
        guiGraphics.fill(gaugeX, barY3 + 10, gaugeX + barW, barY3 + 14, 0xFF1A1A1A);
        guiGraphics.fill(gaugeX, barY3 + 10, gaugeX + pressFill, barY3 + 14, pressCol);
        int dangerTickX = gaugeX + (int) (barW * 0.75f);
        guiGraphics.fill(dangerTickX, barY3 + 9, dangerTickX + 2, barY3 + 15, 0xFFFF3333);

        // 4. Player Mana Bar
        PlayerMasteryData mastery = this.minecraft != null && this.minecraft.player != null
                ? PlayerMasteryProvider.get(this.minecraft.player) : null;
        float curMana = mastery != null ? mastery.getMana() : 0f;
        float maxMana = mastery != null ? mastery.getMaxMana() : 100f;
        guiGraphics.drawString(this.font, Component.translatable("gui.mushokucraft.crucible.mana_bar", (int) curMana, (int) maxMana), gaugeX, barY4, 0xFF55CCFF, false);
        int manaFill = maxMana > 0 ? (int) (barW * Mth.clamp(curMana / maxMana, 0f, 1f)) : 0;
        guiGraphics.fill(gaugeX, barY4 + 10, gaugeX + barW, barY4 + 14, 0xFF1A1A1A);
        guiGraphics.fill(gaugeX, barY4 + 10, gaugeX + manaFill, barY4 + 14, 0xFF00BFFF);

        // Footer: Channeling Prompt (between Vent button and Close button)
        if (this.isHoldingChannel) {
            Component infusing = Component.translatable("gui.mushokucraft.crucible.infusing_mana");
            guiGraphics.drawCenteredString(this.font, infusing, left + GUI_WIDTH / 2 + 12, top + GUI_HEIGHT - 20, 0xFF00E5FF);
        } else {
            Component prompt = Component.translatable("gui.mushokucraft.crucible.channel_prompt");
            guiGraphics.drawCenteredString(this.font, prompt, left + GUI_WIDTH / 2 + 12, top + GUI_HEIGHT - 20, 0xFF999999);
        }

        // Render Surge Flare
        if (this.flareActive) {
            float pulse = Mth.sin(animTime * 0.55f) * 3.0f;
            int r = (int) (13 + pulse);
            guiGraphics.fill(this.flareX - r - 2, this.flareY - r - 2, this.flareX + r + 2, this.flareY + r + 2, 0x55FF6600);
            guiGraphics.fill(this.flareX - r, this.flareY - r, this.flareX + r, this.flareY + r, 0xDDFF3311);
            guiGraphics.renderOutline(this.flareX - r, this.flareY - r, r * 2, r * 2, 0xFFFFD700);
            guiGraphics.drawCenteredString(this.font, "!", this.flareX, this.flareY - 4, 0xFFFFFFFF);
            // Countdown bar under flare
            float ratio = (float) this.flareTicksRemaining / Math.max(1, this.flareMaxTicks);
            guiGraphics.fill(this.flareX - 10, this.flareY + r + 2, this.flareX - 10 + (int) (20 * ratio), this.flareY + r + 4, 0xFFFFD700);
        }

        // Ingredient slot tooltip
        if (hoveredIndex >= 0) {
            AlchemyPlant p = this.plants.get(hoveredIndex);
            PlantAlchemyProperties props = this.plantProps.get(hoveredIndex);
            List<Component> tip = new ArrayList<>();
            tip.add(p.getDisplayName().copy().withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
            if (ClientAlchemyState.isTraitDiscovered(p.getId(), PlantTrait.HEAT)) {
                boolean match = props.getOptimalHeat() == this.currentHeat;
                tip.add(Component.literal("• ").append(props.getOptimalHeat().getDisplayName())
                        .withStyle(match ? ChatFormatting.GREEN : ChatFormatting.RED));
            } else {
                tip.add(Component.translatable("gui.mushokucraft.herbarium.step_heat_unknown").withStyle(ChatFormatting.GRAY));
            }
            if (ClientAlchemyState.isTraitDiscovered(p.getId(), PlantTrait.SAFETY) && props.isExplosive()) {
                tip.add(Component.translatable("gui.mushokucraft.herbarium.step_explosive").withStyle(ChatFormatting.RED));
            }
            guiGraphics.renderComponentTooltip(this.font, tip, mouseX, mouseY);
        }
    }

    private static int darkenColor(int rgb, float factor) {
        int r = (int) (((rgb >> 16) & 0xFF) * factor);
        int g = (int) (((rgb >> 8) & 0xFF) * factor);
        int b = (int) ((rgb & 0xFF) * factor);
        return (r << 16) | (g << 8) | b;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
