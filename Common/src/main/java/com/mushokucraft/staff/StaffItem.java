package com.mushokucraft.staff;

import com.mushokucraft.accessory.AccessoryHelper;
import com.mushokucraft.config.MushokuConfig;
import com.mushokucraft.data.PlayerMasteryData;
import com.mushokucraft.data.PlayerMasteryProvider;
import com.mushokucraft.event.ModGameEvents;
import com.mushokucraft.init.ModEffects;
import com.mushokucraft.magic.MagicSchool;
import dev.architectury.platform.Platform;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.SingletonGeoAnimatable;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;
import java.util.function.Consumer;

public class StaffItem extends Item implements GeoItem {

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    public static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");
    public static final RawAnimation CAST_ANIM = RawAnimation.begin().thenLoop("cast");
    public static final RawAnimation PULSE_CAST_ANIM = RawAnimation.begin().thenPlay("cast").thenLoop("idle");

    private final String modelName;
    private final StaffTier tier;
    private final MagicSchool primarySchool;
    private final float primaryDamageBonus;
    private final float otherDamageBonus;
    private final float maxManaBonus;
    private final float manaRegenBonus;
    private final float manaCostDiscount;
    private final float castTimeReduction;
    private final boolean fizzleImmune;
    private final String passiveId;

    public StaffItem(Properties properties, Builder builder) {
        super(properties);
        this.modelName = builder.modelName;
        this.tier = builder.tier;
        this.primarySchool = builder.primarySchool;
        this.primaryDamageBonus = builder.primaryDamageBonus;
        this.otherDamageBonus = builder.otherDamageBonus;
        this.maxManaBonus = builder.maxManaBonus;
        this.manaRegenBonus = builder.manaRegenBonus;
        this.manaCostDiscount = builder.manaCostDiscount;
        this.castTimeReduction = builder.castTimeReduction;
        this.fizzleImmune = builder.fizzleImmune;
        this.passiveId = builder.passiveId;
        SingletonGeoAnimatable.registerSyncedAnimatable(this);
    }

    public String getModelName() {
        return modelName;
    }

    public StaffTier getTier() {
        return tier;
    }

    public MagicSchool getPrimarySchool() {
        return primarySchool;
    }

    public float getPrimaryDamageBonus() {
        return primaryDamageBonus;
    }

    public float getOtherDamageBonus() {
        return otherDamageBonus;
    }

    public float getDamageBonus(MagicSchool school) {
        if (school == null || school == MagicSchool.SWORD_ARTS) {
            return 0.0f;
        }
        if (primarySchool != null && school == primarySchool) {
            return primaryDamageBonus;
        }
        return otherDamageBonus;
    }

    public float getMaxManaBonus() {
        return maxManaBonus;
    }

    public float getManaRegenBonus() {
        return manaRegenBonus;
    }

    public float getManaCostDiscount() {
        return manaCostDiscount;
    }

    public float getCastTimeReduction() {
        return castTimeReduction;
    }

    public boolean isFizzleImmune() {
        return fizzleImmune;
    }

    public String getPassiveId() {
        return passiveId;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }

        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            triggerActiveResonance(serverPlayer, stack);
            player.getCooldowns().addCooldown(this, MushokuConfig.STAFF_ACTIVE_COOLDOWN_TICKS.get());
        } else if (level.isClientSide) {
            long id = GeoItem.getId(stack);
            this.triggerAnim(player, id, "controller", "pulse");
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private void triggerActiveResonance(ServerPlayer player, ItemStack stack) {
        PlayerMasteryData data = PlayerMasteryProvider.get(player);
        if (data != null) {
            float effectiveMax = data.getMaxMana() + AccessoryHelper.getMaxManaBonus(player);
            data.regenMana(tier.getActiveManaRestore(), effectiveMax);
            ModGameEvents.syncMana(player, data);
        }

        int potencyDuration = switch (tier) {
            case APPRENTICE -> 80;
            case ADEPT -> 120;
            case ARCHMAGE, UNIQUE -> 140;
            case MYTHIC -> 180;
        };
        player.addEffect(new MobEffectInstance(ModEffects.holder(ModEffects.MAGIC_POTENCY), potencyDuration, tier.getActivePotencyAmplifier(), false, true, true));

        if ("aqua_heartia".equals(passiveId)) {
            player.clearFire();
            player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 200, 0, false, true, true));
        } else if ("sylphie_breeze".equals(passiveId)) {
            Vec3 look = player.getLookAngle();
            player.push(look.x * 0.65, 0.35, look.z * 0.65);
            player.hurtMarked = true;
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 100, 0, false, true, true));
        } else if ("laplace_legacy".equals(passiveId)) {
            AABB area = player.getBoundingBox().inflate(6.0);
            for (Monster m : player.level().getEntitiesOfClass(Monster.class, area)) {
                Vec3 push = m.position().subtract(player.position()).normalize().scale(0.8);
                m.push(push.x, 0.3, push.z);
                m.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 1));
            }
        } else if ("celestial_resonance".equals(passiveId)) {
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 1, false, true, true));
            AABB area = player.getBoundingBox().inflate(7.0);
            for (Monster m : player.level().getEntitiesOfClass(Monster.class, area)) {
                Vec3 push = m.position().subtract(player.position()).normalize().scale(1.1);
                m.push(push.x, 0.45, push.z);
            }
        }

        if (player.level() instanceof ServerLevel serverLevel) {
            ParticleOptions particle = getStaffParticle();
            serverLevel.sendParticles(particle, player.getX(), player.getY() + 1.0, player.getZ(), 24, 0.6, 0.6, 0.6, 0.08);
            serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                    tier == StaffTier.MYTHIC ? SoundEvents.BEACON_ACTIVATE : SoundEvents.AMETHYST_BLOCK_CHIME,
                    SoundSource.PLAYERS, 0.9f, 1.1f);
        }
    }

    public ParticleOptions getStaffParticle() {
        if ("laplace_legacy".equals(passiveId)) {
            return ParticleTypes.SOUL_FIRE_FLAME;
        }
        if ("celestial_resonance".equals(passiveId)) {
            return ParticleTypes.END_ROD;
        }
        if (primarySchool == null) {
            return ParticleTypes.ENCHANT;
        }
        return switch (primarySchool) {
            case WATER -> ParticleTypes.SPLASH;
            case FIRE -> ParticleTypes.FLAME;
            case EARTH -> ParticleTypes.COMPOSTER;
            case WIND -> ParticleTypes.CLOUD;
            default -> ParticleTypes.ENCHANT;
        };
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 4, state -> {
            ItemDisplayContext perspective = state.getData(DataTickets.ITEM_RENDER_PERSPECTIVE);
            if (perspective == ItemDisplayContext.GUI
                    || perspective == ItemDisplayContext.FIXED
                    || perspective == ItemDisplayContext.GROUND
                    || perspective == ItemDisplayContext.NONE) {
                return PlayState.STOP;
            }
            if (Platform.getEnv() == EnvType.CLIENT && isClientActivelyCasting(state.getData(DataTickets.ITEMSTACK))) {
                return state.setAndContinue(CAST_ANIM);
            }
            return state.setAndContinue(IDLE_ANIM);
        }).triggerableAnim("cast", CAST_ANIM)
          .triggerableAnim("pulse", PULSE_CAST_ANIM)
          .triggerableAnim("idle", IDLE_ANIM));
    }

    @Environment(EnvType.CLIENT)
    private static boolean isClientActivelyCasting(ItemStack stack) {
        return com.mushokucraft.client.render.StaffClientHelper.isActivelyCasting(stack);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    public void triggerCastAnimation(Player player, ItemStack stack) {
        long id = GeoItem.getId(stack);
        this.triggerAnim((Entity) player, id, "controller", "cast");
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(new GeoRenderProvider() {
            private com.mushokucraft.client.render.StaffItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getGeoItemRenderer() {
                if (this.renderer == null) {
                    this.renderer = new com.mushokucraft.client.render.StaffItemRenderer(modelName);
                }
                return this.renderer;
            }
        });
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);

        tooltip.add(Component.translatable("tooltip.mushokucraft.staff.tier." + tier.getId())
                .withStyle(tier.getColor(), ChatFormatting.BOLD));

        if (primarySchool != null) {
            Component schoolName = Component.translatable("tooltip.mushokucraft.accessory.school_name." + primarySchool.getId());
            tooltip.add(Component.translatable("tooltip.mushokucraft.staff.primary_school", schoolName)
                    .withStyle(ChatFormatting.GRAY));
        }

        tooltip.add(Component.empty());

        if (primarySchool != null && primaryDamageBonus > 0) {
            Component schoolName = Component.translatable("tooltip.mushokucraft.accessory.school_name." + primarySchool.getId());
            tooltip.add(Component.translatable("tooltip.mushokucraft.accessory.mod.school_damage",
                    String.format("+%.0f%%", primaryDamageBonus * 100), schoolName).withStyle(ChatFormatting.BLUE));
        }
        if (otherDamageBonus > 0) {
            String key = primarySchool != null
                    ? "tooltip.mushokucraft.staff.mod.other_school_damage"
                    : "tooltip.mushokucraft.accessory.mod.all_school_damage";
            tooltip.add(Component.translatable(key, String.format("+%.0f%%", otherDamageBonus * 100))
                    .withStyle(ChatFormatting.BLUE));
        }
        if (maxManaBonus > 0) {
            tooltip.add(Component.translatable("tooltip.mushokucraft.accessory.mod.max_mana",
                    String.format("+%.0f", maxManaBonus)).withStyle(ChatFormatting.BLUE));
        }
        if (manaRegenBonus > 0) {
            tooltip.add(Component.translatable("tooltip.mushokucraft.accessory.mod.mana_regen",
                    String.format("+%.1f", manaRegenBonus)).withStyle(ChatFormatting.BLUE));
        }
        if (manaCostDiscount > 0) {
            tooltip.add(Component.translatable("tooltip.mushokucraft.accessory.mod.mana_discount",
                    String.format("-%.0f%%", manaCostDiscount * 100)).withStyle(ChatFormatting.BLUE));
        }
        if (castTimeReduction > 0) {
            tooltip.add(Component.translatable("tooltip.mushokucraft.accessory.mod.cast_reduction",
                    String.format("-%.0f%%", castTimeReduction * 100)).withStyle(ChatFormatting.BLUE));
        }
        if (fizzleImmune) {
            tooltip.add(Component.translatable("tooltip.mushokucraft.accessory.mod.fizzle_immunity")
                    .withStyle(ChatFormatting.BLUE));
        }

        if (passiveId != null && !passiveId.isEmpty()) {
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("tooltip.mushokucraft.staff.passive." + passiveId + ".title")
                    .withStyle(ChatFormatting.GOLD));
            tooltip.add(Component.translatable("tooltip.mushokucraft.staff.passive." + passiveId + ".desc")
                    .withStyle(ChatFormatting.GRAY));
        }

        tooltip.add(Component.empty());
        tooltip.add(Component.translatable("tooltip.mushokucraft.staff.active_hint",
                String.format("%.0f", tier.getActiveManaRestore())).withStyle(ChatFormatting.DARK_AQUA));
        tooltip.add(Component.translatable("item.mushokucraft." + modelName + ".lore")
                .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
    }

    public static class Builder {
        private final String modelName;
        private final StaffTier tier;
        private MagicSchool primarySchool = null;
        private float primaryDamageBonus = 0.0f;
        private float otherDamageBonus = 0.0f;
        private float maxManaBonus = 0.0f;
        private float manaRegenBonus = 0.0f;
        private float manaCostDiscount = 0.0f;
        private float castTimeReduction = 0.0f;
        private boolean fizzleImmune = false;
        private String passiveId = null;

        public Builder(String modelName, StaffTier tier) {
            this.modelName = modelName;
            this.tier = tier;
        }

        public Builder schoolDamage(MagicSchool primarySchool, float primaryBonus, float otherBonus) {
            this.primarySchool = primarySchool;
            this.primaryDamageBonus = primaryBonus;
            this.otherDamageBonus = otherBonus;
            return this;
        }

        public Builder allSchoolDamage(float bonus) {
            this.primarySchool = null;
            this.primaryDamageBonus = bonus;
            this.otherDamageBonus = bonus;
            return this;
        }

        public Builder maxMana(float maxManaBonus) {
            this.maxManaBonus = maxManaBonus;
            return this;
        }

        public Builder manaRegen(float manaRegenBonus) {
            this.manaRegenBonus = manaRegenBonus;
            return this;
        }

        public Builder manaDiscount(float manaCostDiscount) {
            this.manaCostDiscount = manaCostDiscount;
            return this;
        }

        public Builder castReduction(float castTimeReduction) {
            this.castTimeReduction = castTimeReduction;
            return this;
        }

        public Builder fizzleImmune() {
            this.fizzleImmune = true;
            return this;
        }

        public Builder passive(String passiveId) {
            this.passiveId = passiveId;
            return this;
        }
    }
}
