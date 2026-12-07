package com.mushokucraft.armor;

import com.mushokucraft.client.render.MushokuArmorRenderer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.SingletonGeoAnimatable;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;
import java.util.function.Consumer;

public class MushokuArmorItem extends ArmorItem implements GeoItem {

    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final ArmorSetType setType;
    private ItemAttributeModifiers cachedModifiers;

    public MushokuArmorItem(ArmorSetType setType, ArmorItem.Type slotType) {
        super(setType.getMaterialHolder(), slotType, buildProperties(setType, slotType));
        this.setType = setType;
        SingletonGeoAnimatable.registerSyncedAnimatable(this);
    }

    private static Properties buildProperties(ArmorSetType setType, ArmorItem.Type slotType) {
        Properties props = new Properties()
                .rarity(setType.getRarity())
                .durability(slotType.getDurability(setType.getDurabilityMultiplier()));
        if (setType.isFireResistant()) {
            props.fireResistant();
        }
        return props;
    }

    public ArmorSetType getSetType() {
        return setType;
    }

    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers() {
        if (cachedModifiers == null) {
            ItemAttributeModifiers modifiers = super.getDefaultAttributeModifiers();
            EquipmentSlotGroup slotGroup = EquipmentSlotGroup.bySlot(this.type.getSlot());
            String baseId = "armor_" + setType.getId() + "_" + this.type.getName();

            if (setType.getAttackDamagePerPiece() > 0f) {
                modifiers = modifiers.withModifierAdded(
                        Attributes.ATTACK_DAMAGE,
                        new AttributeModifier(
                                ResourceLocation.fromNamespaceAndPath("mushokucraft", baseId + "_atk"),
                                setType.getAttackDamagePerPiece(),
                                AttributeModifier.Operation.ADD_VALUE),
                        slotGroup
                );
            }
            if (setType.getAttackSpeedPerPiece() > 0f) {
                modifiers = modifiers.withModifierAdded(
                        Attributes.ATTACK_SPEED,
                        new AttributeModifier(
                                ResourceLocation.fromNamespaceAndPath("mushokucraft", baseId + "_as"),
                                setType.getAttackSpeedPerPiece(),
                                AttributeModifier.Operation.ADD_MULTIPLIED_BASE),
                        slotGroup
                );
            }
            if (setType.getMoveSpeedPerPiece() > 0f) {
                modifiers = modifiers.withModifierAdded(
                        Attributes.MOVEMENT_SPEED,
                        new AttributeModifier(
                                ResourceLocation.fromNamespaceAndPath("mushokucraft", baseId + "_ms"),
                                setType.getMoveSpeedPerPiece(),
                                AttributeModifier.Operation.ADD_MULTIPLIED_BASE),
                        slotGroup
                );
            }
            cachedModifiers = modifiers;
        }
        return cachedModifiers;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "idle_controller", 5,
                state -> state.setAndContinue(IDLE_ANIM)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(new GeoRenderProvider() {
            private MushokuArmorRenderer renderer;

            @Override
            public <T extends LivingEntity> HumanoidModel<?> getGeoArmorRenderer(
                    @Nullable T livingEntity,
                    ItemStack itemStack,
                    @Nullable EquipmentSlot equipmentSlot,
                    @Nullable HumanoidModel<T> original) {
                if (this.renderer == null) {
                    this.renderer = new MushokuArmorRenderer(setType.getId());
                }
                return this.renderer;
            }
        });
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);

        tooltip.add(Component.translatable("tooltip.mushokucraft.armor.archetype." + setType.getArchetype().getId())
                .withStyle(setType.getBadgeColor(), ChatFormatting.BOLD));
        tooltip.add(Component.translatable("tooltip.mushokucraft.armor.set." + setType.getId())
                .withStyle(ChatFormatting.GRAY));

        if (setType.getMaxManaPerPiece() > 0f
                || setType.getManaRegenPerPiece() > 0f
                || setType.getSchoolDamagePerPiece() > 0f
                || setType.getAllSchoolDamagePerPiece() > 0f
                || setType.getManaDiscountPerPiece() > 0f
                || setType.getCastReductionPerPiece() > 0f
                || setType.getToukiDiscountPerPiece() > 0f) {
            tooltip.add(Component.empty());
        }

        if (setType.getPrimarySchool() != null && setType.getSchoolDamagePerPiece() > 0f) {
            Component schoolName = Component.translatable("tooltip.mushokucraft.accessory.school_name." + setType.getPrimarySchool().getId());
            tooltip.add(Component.translatable("tooltip.mushokucraft.accessory.mod.school_damage",
                    String.format("+%.0f%%", setType.getSchoolDamagePerPiece() * 100f), schoolName)
                    .withStyle(ChatFormatting.BLUE));
        }
        if (setType.getAllSchoolDamagePerPiece() > 0f) {
            tooltip.add(Component.translatable("tooltip.mushokucraft.accessory.mod.all_school_damage",
                    String.format("+%.0f%%", setType.getAllSchoolDamagePerPiece() * 100f))
                    .withStyle(ChatFormatting.BLUE));
        }
        if (setType.getMaxManaPerPiece() > 0f) {
            tooltip.add(Component.translatable("tooltip.mushokucraft.accessory.mod.max_mana",
                    String.format("+%.0f", setType.getMaxManaPerPiece()))
                    .withStyle(ChatFormatting.BLUE));
        }
        if (setType.getManaRegenPerPiece() > 0f) {
            tooltip.add(Component.translatable("tooltip.mushokucraft.accessory.mod.mana_regen",
                    String.format("+%.1f", setType.getManaRegenPerPiece()))
                    .withStyle(ChatFormatting.BLUE));
        }
        if (setType.getManaDiscountPerPiece() > 0f) {
            tooltip.add(Component.translatable("tooltip.mushokucraft.accessory.mod.mana_discount",
                    String.format("-%.0f%%", setType.getManaDiscountPerPiece() * 100f))
                    .withStyle(ChatFormatting.BLUE));
        }
        if (setType.getCastReductionPerPiece() > 0f) {
            tooltip.add(Component.translatable("tooltip.mushokucraft.accessory.mod.cast_reduction",
                    String.format("-%.0f%%", setType.getCastReductionPerPiece() * 100f))
                    .withStyle(ChatFormatting.BLUE));
        }
        if (setType.getToukiDiscountPerPiece() > 0f) {
            tooltip.add(Component.translatable("tooltip.mushokucraft.accessory.mod.touki_discount",
                    String.format("-%.0f%%", setType.getToukiDiscountPerPiece() * 100f))
                    .withStyle(ChatFormatting.BLUE));
        }

        tooltip.add(Component.empty());
        tooltip.add(Component.translatable("tooltip.mushokucraft.armor.fullset." + setType.getId() + ".title")
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.mushokucraft.armor.fullset." + setType.getId() + ".desc")
                .withStyle(ChatFormatting.GRAY));
    }
}
