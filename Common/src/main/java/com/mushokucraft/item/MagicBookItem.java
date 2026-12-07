package com.mushokucraft.item;

import com.mushokucraft.client.render.MagicBookClientHelper;
import dev.architectury.platform.Platform;
import dev.architectury.utils.Env;
import dev.architectury.utils.EnvExecutor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.SingletonGeoAnimatable;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.util.GeckoLibUtil;

public class MagicBookItem
extends Item
implements GeoItem,
IMagicBook {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache((GeoAnimatable)this);
    public static final RawAnimation CAST_ANIM = RawAnimation.begin().thenLoop("cast");
    public static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");
    protected final String elementPrefix;
    protected final java.util.List<String> spellIds;
    protected final String assetName;

    public MagicBookItem(Item.Properties properties, String elementPrefix, java.util.List<String> spellIds) {
        this(properties, elementPrefix, spellIds, elementPrefix + "_magic_book");
    }

    public MagicBookItem(Item.Properties properties, String elementPrefix, java.util.List<String> spellIds, String assetName) {
        super(properties);
        this.elementPrefix = elementPrefix;
        this.spellIds = spellIds;
        this.assetName = assetName;
        SingletonGeoAnimatable.registerSyncedAnimatable(this);
    }

    public java.util.List<String> getSpellIds() {
        return this.spellIds;
    }

    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) {
            this.openLearningScreen();
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
    }

    @Override
    public void openLearningScreen() {
        EnvExecutor.runInEnv(Env.CLIENT, () -> () -> com.mushokucraft.client.gui.ClientScreenOpener.openMagicBookScreen(this.elementPrefix, this.spellIds));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>((GeoAnimatable)this, "controller", 4, state -> {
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
        }).triggerableAnim("cast", CAST_ANIM).triggerableAnim("idle", IDLE_ANIM));
    }

    @Environment(EnvType.CLIENT)
    private static boolean isClientActivelyCasting(ItemStack stack) {
        return MagicBookClientHelper.isActivelyCasting(stack);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    @Override
    public void triggerCastAnimation(Player player, ItemStack stack) {
        long id = GeoItem.getId((ItemStack)stack);
        this.triggerAnim((Entity)player, id, "controller", "cast");
    }

    @Override
    public void createGeoRenderer(java.util.function.Consumer<software.bernie.geckolib.animatable.client.GeoRenderProvider> consumer) {
        consumer.accept(new software.bernie.geckolib.animatable.client.GeoRenderProvider() {
            private com.mushokucraft.client.render.MagicBookItemRenderer renderer;

            @Override
            public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getGeoItemRenderer() {
                if (this.renderer == null) {
                    this.renderer = new com.mushokucraft.client.render.MagicBookItemRenderer(
                        assetName,
                        assetName,
                        assetName
                    );
                }
                return this.renderer;
            }
        });
    }
}


