package com.mushokucraft.init;

import com.mushokucraft.effect.BleedingEffect;
import com.mushokucraft.effect.MagicPotencyEffect;
import com.mushokucraft.effect.ManaBoostEffect;
import com.mushokucraft.effect.ManaBurnoutEffect;
import com.mushokucraft.effect.ManaRecoveryEffect;
import com.mushokucraft.effect.ManaRegenerationEffect;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

public class ModEffects {
    public static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create("mushokucraft", Registries.MOB_EFFECT);

    public static final RegistrySupplier<MobEffect> BLEEDING = MOB_EFFECTS.register("bleeding",
            () -> new BleedingEffect(MobEffectCategory.HARMFUL, 0x8B0000));

    public static final RegistrySupplier<MobEffect> MANA_BOOST = MOB_EFFECTS.register("mana_boost",
            () -> new ManaBoostEffect(MobEffectCategory.BENEFICIAL, 0x00E5FF));

    public static final RegistrySupplier<MobEffect> MANA_REGENERATION = MOB_EFFECTS.register("mana_regeneration",
            () -> new ManaRegenerationEffect(MobEffectCategory.BENEFICIAL, 0x7C4DFF));

    public static final RegistrySupplier<MobEffect> MANA_RECOVERY = MOB_EFFECTS.register("mana_recovery",
            () -> new ManaRecoveryEffect(MobEffectCategory.BENEFICIAL, 0x00B0FF));

    public static final RegistrySupplier<MobEffect> MANA_BURNOUT = MOB_EFFECTS.register("mana_burnout",
            () -> new ManaBurnoutEffect(MobEffectCategory.HARMFUL, 0x3E2723));

    public static final RegistrySupplier<MobEffect> MAGIC_POTENCY = MOB_EFFECTS.register("magic_potency",
            () -> new MagicPotencyEffect(MobEffectCategory.BENEFICIAL, 0xFFD700));

    public static final RegistrySupplier<MobEffect> SHADOW_CAMOUFLAGE = MOB_EFFECTS.register("shadow_camouflage",
            () -> new com.mushokucraft.effect.ShadowCamouflageEffect(MobEffectCategory.BENEFICIAL, 0x7B2CBF));

    public static final RegistrySupplier<MobEffect> DIVINE_GRACE = MOB_EFFECTS.register("divine_grace",
            () -> new com.mushokucraft.effect.DivineGraceEffect(MobEffectCategory.BENEFICIAL, 0xFFE066));

    public static final RegistrySupplier<MobEffect> DEATH_CHEATING = MOB_EFFECTS.register("death_cheating",
            () -> new com.mushokucraft.effect.DeathCheatingEffect(MobEffectCategory.HARMFUL, 0x6B1D3A));

    public static net.minecraft.core.Holder<MobEffect> holder(RegistrySupplier<MobEffect> supplier) {
        return net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.wrapAsHolder(supplier.get());
    }

    public static void register() {
        MOB_EFFECTS.register();
        com.mushokucraft.effect.DivineGraceEffect.register();
    }
}


