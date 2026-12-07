package com.mushokucraft.item;

import com.mushokucraft.data.PlayerMasteryData;
import com.mushokucraft.data.PlayerMasteryProvider;
import com.mushokucraft.event.ModGameEvents;
import com.mushokucraft.init.ModItems;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

public class CustomElixirItem extends Item {

    public CustomElixirItem(Properties properties) {
        super(properties.stacksTo(16).rarity(Rarity.RARE));
    }

    public static ItemStack create(String customName, int color, float instantMana, float manaRegen, int manaRegenDuration, List<MobEffectInstance> effects) {
        return create(customName, color, instantMana, manaRegen, manaRegenDuration, effects, false, false, false);
    }

    public static ItemStack create(String customName, int color, float instantMana, float manaRegen, int manaRegenDuration, List<MobEffectInstance> effects, boolean masterpiece) {
        return create(customName, color, instantMana, manaRegen, manaRegenDuration, effects, masterpiece, false, false);
    }

    public static ItemStack create(String customName, int color, float instantMana, float manaRegen, int manaRegenDuration,
                                   List<MobEffectInstance> effects, boolean masterpiece, boolean thermalResonance, boolean soulPurified) {
        ItemStack stack = new ItemStack(ModItems.CUSTOM_ELIXIR.get());
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            if (customName != null && !customName.isEmpty()) {
                tag.putString("CustomName", customName);
            }
            tag.putBoolean("Masterpiece", masterpiece);
            if (thermalResonance) tag.putBoolean("ThermalResonance", true);
            if (soulPurified) tag.putBoolean("SoulPurified", true);
            tag.putInt("Color", 0xFF000000 | (color & 0x00FFFFFF));
            if (instantMana > 0) tag.putFloat("InstantMana", instantMana);
            if (manaRegen > 0) {
                tag.putFloat("ManaRegen", manaRegen);
                tag.putInt("ManaRegenDuration", manaRegenDuration);
            }
            ListTag effectsTag = new ListTag();
            for (MobEffectInstance inst : effects) {
                CompoundTag effTag = new CompoundTag();
                effTag.putString("Id", BuiltInRegistries.MOB_EFFECT.getKey(inst.getEffect().value()).toString());
                effTag.putInt("Duration", inst.getDuration());
                effTag.putInt("Amplifier", inst.getAmplifier());
                effectsTag.add(effTag);
            }
            tag.put("Effects", effectsTag);
        });
        return stack;
    }

    public static ItemStack create(List<com.mushokucraft.alchemy.plant.PlantAlchemyProperties> propsList, List<Component> plantNames, boolean masterpiece) {
        return create(propsList, plantNames, com.mushokucraft.alchemy.plant.HeatLevel.CAMPFIRE, masterpiece ? 0.85f : 0.50f);
    }

    public static ItemStack create(List<com.mushokucraft.alchemy.plant.PlantAlchemyProperties> propsList, List<Component> plantNames,
                                   com.mushokucraft.alchemy.plant.HeatLevel heat, float qualityScore) {
        if (propsList.isEmpty()) {
            return create(null, 0x3388FF, 20.0f, 0, 0, java.util.Collections.emptyList(), false, false, false);
        }

        int rSum = 0, gSum = 0, bSum = 0;
        float totalInstantMana = 0.0f;
        float totalManaRegen = 0.0f;
        int maxRegenDuration = 0;

        float durationMultiplier = 1.0f;
        int amplifierBonus = 0;
        int heatMatches = 0;
        boolean soulFireWant = false;

        for (com.mushokucraft.alchemy.plant.PlantAlchemyProperties p : propsList) {
            int col = p.getLiquidColor();
            rSum += (col >> 16) & 0xFF;
            gSum += (col >> 8) & 0xFF;
            bSum += col & 0xFF;

            totalInstantMana += p.getManaRestoration();
            totalManaRegen += p.getManaRegenBonus();
            if (p.getManaRegenBonus() > 0) {
                maxRegenDuration = Math.max(maxRegenDuration, 30 * 20);
            }

            durationMultiplier *= p.getDurationMultiplier();
            amplifierBonus += p.getAmplifierModifier();

            if (p.getOptimalHeat() == heat) {
                heatMatches++;
            }
            if (p.getOptimalHeat() == com.mushokucraft.alchemy.plant.HeatLevel.SOUL_FIRE) {
                soulFireWant = true;
            }
        }

        int count = propsList.size();
        int blendedColor = ((rSum / count) << 16) | ((gSum / count) << 8) | (bSum / count);

        boolean thermalResonance = heatMatches == count;
        boolean soulPurified = heat == com.mushokucraft.alchemy.plant.HeatLevel.SOUL_FIRE && soulFireWant;
        float masterpieceThreshold = thermalResonance ? 0.80f : (heatMatches > 0 ? 0.85f : 0.92f);
        boolean masterpiece = qualityScore >= masterpieceThreshold;

        // Heat potency scaling
        float heatPotency = 1.0f;
        if (thermalResonance) {
            heatPotency = 1.25f;
            totalInstantMana *= 1.20f;
            totalManaRegen *= 1.20f;
        } else if (heatMatches == 0) {
            if (heat == com.mushokucraft.alchemy.plant.HeatLevel.CAMPFIRE) {
                heatPotency = 0.80f;
                totalInstantMana *= 0.85f;
            } else if (heat == com.mushokucraft.alchemy.plant.HeatLevel.LAVA) {
                heatPotency = 0.90f;
            } else if (heat == com.mushokucraft.alchemy.plant.HeatLevel.SOUL_FIRE) {
                heatPotency = 0.95f;
            }
        }

        durationMultiplier = Math.min(1.85f, durationMultiplier * heatPotency);
        if (masterpiece) {
            durationMultiplier = Math.min(2.1f, durationMultiplier * 1.15f);
            totalInstantMana *= 1.15f;
        }
        if (maxRegenDuration > 0) {
            maxRegenDuration = Math.min(45 * 20, Math.round(maxRegenDuration * heatPotency * (masterpiece ? 1.15f : 1.0f)));
        }

        // Merge identical effects with diminishing returns & duration caps
        java.util.Map<Holder<MobEffect>, int[]> mergedPrimary = new java.util.LinkedHashMap<>();
        java.util.Map<Holder<MobEffect>, int[]> mergedSide = new java.util.LinkedHashMap<>();

        for (com.mushokucraft.alchemy.plant.PlantAlchemyProperties p : propsList) {
            if (p.getPrimaryEffect() != null) {
                Holder<MobEffect> eff = p.getPrimaryEffect();
                boolean instant = eff.value().isInstantenous();
                int dur = instant ? 1 : Math.max(20, Math.round(p.getPrimaryDurationTicks() * durationMultiplier));
                int amp = Math.max(0, p.getPrimaryAmplifier() + amplifierBonus);

                int[] acc = mergedPrimary.computeIfAbsent(eff, k -> new int[]{0, 0, 0}); // [durationOrLevels, maxAmp, count]
                if (instant) {
                    acc[0] += (amp + 1);
                } else {
                    float scale = acc[2] == 0 ? 1.0f : (acc[2] == 1 ? 0.55f : 0.35f);
                    acc[0] += Math.round(dur * scale);
                    acc[1] = Math.max(acc[1], amp);
                }
                acc[2]++;
            }

            // Masterpiece reduces side effects by 60% instead of erasing them on multi-flower / high-potency brews
            if (p.getSideEffect() != null && (!masterpiece || count >= 2 || amplifierBonus > 0)) {
                Holder<MobEffect> side = p.getSideEffect();
                boolean instant = side.value().isInstantenous();
                float sideScale = (soulPurified ? 0.5f : 1.0f) * (masterpiece ? 0.40f : 1.0f);
                int dur = instant ? 1 : Math.max(60, Math.round(p.getSideDurationTicks() * sideScale));
                int amp = Math.max(0, p.getSideAmplifier());

                int[] acc = mergedSide.computeIfAbsent(side, k -> new int[]{0, 0, 0});
                if (instant) {
                    acc[0] += (amp + 1);
                } else {
                    float scale = acc[2] == 0 ? 1.0f : 0.5f;
                    acc[0] += Math.round(dur * scale);
                    acc[1] = Math.max(acc[1], amp);
                }
                acc[2]++;
            }
        }

        List<MobEffectInstance> effects = new java.util.ArrayList<>();
        for (var entry : mergedPrimary.entrySet()) {
            Holder<MobEffect> eff = entry.getKey();
            int[] acc = entry.getValue();
            if (eff.value().isInstantenous()) {
                int finalAmp = Math.min(9, Math.max(0, acc[0] - 1));
                effects.add(new MobEffectInstance(eff, 1, finalAmp));
            } else {
                // Synergy bonus: 3 identical primary effects grant +1 amplifier
                int finalAmp = acc[2] >= 3 ? Math.min(3, acc[1] + 1) : Math.min(3, acc[1]);
                // Cap max duration to 45s (900 ticks) for strong buffs / 60s (1200 ticks) otherwise
                int maxTicks = isStrongBuff(eff) ? 45 * 20 : 60 * 20;
                int finalDur = Math.min(maxTicks, acc[0]);
                effects.add(new MobEffectInstance(eff, finalDur, finalAmp));
            }
        }
        for (var entry : mergedSide.entrySet()) {
            Holder<MobEffect> eff = entry.getKey();
            int[] acc = entry.getValue();
            if (eff.value().isInstantenous()) {
                int finalAmp = Math.min(5, Math.max(0, acc[0] - 1));
                effects.add(new MobEffectInstance(eff, 1, finalAmp));
            } else {
                int finalAmp = acc[2] >= 3 ? Math.min(2, acc[1] + 1) : acc[1];
                int finalDur = Math.min(30 * 20, acc[0]);
                effects.add(new MobEffectInstance(eff, finalDur, finalAmp));
            }
        }

        return create(null, blendedColor, totalInstantMana, totalManaRegen, maxRegenDuration, effects, masterpiece, thermalResonance, soulPurified);
    }

    private static boolean isStrongBuff(Holder<MobEffect> eff) {
        MobEffect val = eff.value();
        return val == com.mushokucraft.init.ModEffects.MANA_BOOST.get()
                || val == com.mushokucraft.init.ModEffects.MANA_REGENERATION.get()
                || val == com.mushokucraft.init.ModEffects.MAGIC_POTENCY.get()
                || val == net.minecraft.world.effect.MobEffects.DAMAGE_BOOST.value()
                || val == net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE.value()
                || val == net.minecraft.world.effect.MobEffects.REGENERATION.value();
    }

    public static int getColor(ItemStack stack) {
        CustomData customData = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        CompoundTag tag = customData.copyTag();
        if (tag.contains("Color")) {
            return 0xFF000000 | (tag.getInt("Color") & 0x00FFFFFF);
        }
        return 0xFF3388FF;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        CustomData customData = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        CompoundTag tag = customData.copyTag();
        return tag.getBoolean("Masterpiece");
    }

    @Override
    public Component getName(ItemStack stack) {
        CustomData customData = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        CompoundTag tag = customData.copyTag();
        if (tag.contains("CustomName")) {
            String raw = tag.getString("CustomName");
            if (!raw.isEmpty()
                    && !"Алхимический Эликсир".equals(raw)
                    && !"§bРезонансный Эликсир".equals(raw)
                    && !"§6Шедевральный Эликсир".equals(raw)) {
                return Component.literal(raw);
            }
        }
        if (tag.getBoolean("Masterpiece")) {
            return Component.translatable("item.mushokucraft.custom_elixir.masterpiece").withStyle(ChatFormatting.GOLD);
        }
        if (tag.getBoolean("ThermalResonance")) {
            return Component.translatable("item.mushokucraft.custom_elixir.thermal_resonance").withStyle(ChatFormatting.AQUA);
        }
        if (tag.contains("InstantMana") && !tag.contains("CustomName")) {
            return Component.translatable("item.mushokucraft.mana_elixir");
        }
        return Component.translatable("item.mushokucraft.custom_elixir");
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 32;
    }

    @Override
    public SoundEvent getDrinkingSound() {
        return SoundEvents.GENERIC_DRINK;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return ItemUtils.startUsingInstantly(level, player, hand);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide()) {
            CustomData customData = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
            CompoundTag tag = customData.copyTag();

            // Apply mob effects
            if (tag.contains("Effects", Tag.TAG_LIST)) {
                ListTag list = tag.getList("Effects", Tag.TAG_COMPOUND);
                for (int i = 0; i < list.size(); i++) {
                    CompoundTag effTag = list.getCompound(i);
                    ResourceLocation id = ResourceLocation.tryParse(effTag.getString("Id"));
                    if (id != null) {
                        MobEffect effect = BuiltInRegistries.MOB_EFFECT.get(id);
                        if (effect != null) {
                            int duration = effTag.getInt("Duration");
                            int amplifier = effTag.getInt("Amplifier");
                            Holder<MobEffect> holder = BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect);
                            entity.addEffect(new MobEffectInstance(holder, duration, amplifier));
                        }
                    }
                }
            }

            // Apply mana restoration
            if (entity instanceof Player player) {
                PlayerMasteryData data = PlayerMasteryProvider.get(player);
                if (data != null) {
                    float effectiveMax = data.getMaxMana() + com.mushokucraft.accessory.AccessoryHelper.getMaxManaBonus(player);
                    if (tag.contains("InstantMana")) {
                        float instant = tag.getFloat("InstantMana");
                        data.setMana(Math.min(effectiveMax, data.getMana() + instant));
                    }
                    if (tag.contains("ManaRegen")) {
                        float regen = tag.getFloat("ManaRegen");
                        int duration = tag.getInt("ManaRegenDuration");
                        if (duration > 0 && regen > 0) {
                            int amp = Math.max(0, Math.round(regen / 2.0f) - 1);
                            player.addEffect(new MobEffectInstance(
                                    BuiltInRegistries.MOB_EFFECT.wrapAsHolder(com.mushokucraft.init.ModEffects.MANA_REGENERATION.get()),
                                    duration, amp
                            ));
                        }
                    }
                    if (player instanceof ServerPlayer sp) {
                        ModGameEvents.syncMana(sp, data);
                    }
                }
            }
        }

        if (entity instanceof Player player && !player.getAbilities().instabuild) {
            stack.shrink(1);
            ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);
            if (stack.isEmpty()) {
                return bottle;
            }
            if (!player.getInventory().add(bottle)) {
                player.drop(bottle, false);
            }
        }

        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        CustomData customData = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        CompoundTag tag = customData.copyTag();

        if (tag.getBoolean("Masterpiece")) {
            tooltipComponents.add(Component.translatable("tooltip.mushokucraft.elixir.masterpiece").withStyle(ChatFormatting.GOLD));
        }
        if (tag.getBoolean("ThermalResonance")) {
            tooltipComponents.add(Component.translatable("tooltip.mushokucraft.elixir.thermal_resonance").withStyle(ChatFormatting.YELLOW));
        }
        if (tag.getBoolean("SoulPurified")) {
            tooltipComponents.add(Component.translatable("tooltip.mushokucraft.elixir.soul_purified").withStyle(ChatFormatting.DARK_AQUA));
        }

        if (tag.contains("InstantMana")) {
            float instant = tag.getFloat("InstantMana");
            tooltipComponents.add(Component.translatable("tooltip.mushokucraft.elixir.instant_mana", (int)instant).withStyle(ChatFormatting.AQUA));
        }

        if (tag.contains("ManaRegen")) {
            float regen = tag.getFloat("ManaRegen");
            int dur = tag.getInt("ManaRegenDuration") / 20;
            tooltipComponents.add(Component.translatable("tooltip.mushokucraft.elixir.mana_regen", String.format(java.util.Locale.ROOT, "%.1f", regen), dur).withStyle(ChatFormatting.LIGHT_PURPLE));
        }

        if (tag.contains("Effects", Tag.TAG_LIST)) {
            ListTag list = tag.getList("Effects", Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) {
                CompoundTag effTag = list.getCompound(i);
                ResourceLocation id = ResourceLocation.tryParse(effTag.getString("Id"));
                if (id != null) {
                    MobEffect effect = BuiltInRegistries.MOB_EFFECT.get(id);
                    if (effect != null) {
                        int durationTicks = effTag.getInt("Duration");
                        int durationSeconds = durationTicks / 20;
                        int amplifier = effTag.getInt("Amplifier");
                        ChatFormatting color = effect.isBeneficial() ? ChatFormatting.GREEN : ChatFormatting.RED;
                        Component name = Component.translatable(effect.getDescriptionId());
                        String ampStr = amplifier > 0 ? " " + toRoman(amplifier + 1) : "";
                        if (effect.isInstantenous()) {
                            tooltipComponents.add(Component.literal("• ").withStyle(color)
                                    .append(name).append(ampStr).append(" (")
                                    .append(Component.translatable("tooltip.mushokucraft.elixir.instant_duration"))
                                    .append(")").withStyle(color));
                        } else {
                            String timeStr = String.format("%d:%02d", durationSeconds / 60, durationSeconds % 60);
                            tooltipComponents.add(Component.literal("• ").withStyle(color)
                                    .append(name).append(ampStr).append(" (" + timeStr + ")").withStyle(color));
                        }
                    }
                }
            }
        }
    }

    private static String toRoman(int num) {
        return switch (num) {
            case 1 -> "I";
            case 2 -> "II";
            case 3 -> "III";
            case 4 -> "IV";
            case 5 -> "V";
            case 6 -> "VI";
            case 7 -> "VII";
            case 8 -> "VIII";
            case 9 -> "IX";
            case 10 -> "X";
            default -> String.valueOf(num);
        };
    }
}
