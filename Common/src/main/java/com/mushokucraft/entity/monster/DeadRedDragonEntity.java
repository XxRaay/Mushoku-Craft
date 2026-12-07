package com.mushokucraft.entity.monster;

import com.mushokucraft.MushokuCraftCommon;
import com.mushokucraft.config.MushokuConfig;
import com.mushokucraft.entity.AbstractCarcassEntity;
import com.mushokucraft.init.ModItems;
import com.mushokucraft.item.AncientManuscriptItem;
import com.mushokucraft.magic.circle.MagicCircleRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootTable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class DeadRedDragonEntity extends AbstractCarcassEntity implements GeoEntity {
    private static final RawAnimation CORPSE_ANIM = RawAnimation.begin().thenLoop("corpse");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public static final ResourceKey<LootTable> CARCASS_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(MushokuCraftCommon.MOD_ID, "entities/dead_red_dragon_carcass")
    );

    public DeadRedDragonEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    public void tick() {
        super.tick();
        // Red Dragon can die mid-air; settle the carcass onto the ground
        if (!this.onGround()) {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0D, -0.08D, 0.0D));
        }
        this.move(MoverType.SELF, this.getDeltaMovement());
        this.setDeltaMovement(this.getDeltaMovement().multiply(0.92D, 0.98D, 0.92D));
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "dead", 0, event -> event.setAndContinue(CORPSE_ANIM)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    @Override
    protected ResourceKey<LootTable> getCarcassLootTable() {
        return CARCASS_LOOT;
    }

    @Override
    protected void dropCarcassLoot(Player player) {
        super.dropCarcassLoot(player);
        if (this.random.nextFloat() < 0.45f) {
            var allIds = MagicCircleRegistry.getAllIdsSorted();
            if (!allIds.isEmpty()) {
                ResourceLocation randomCircle = allIds.get(this.random.nextInt(allIds.size()));
                this.spawnAtLocation(AncientManuscriptItem.createForType(randomCircle));
            }
        }
        if (this.random.nextFloat() < MushokuConfig.RED_DRAGON_CORE_DROP_CHANCE.get()) {
            this.spawnAtLocation(ModItems.RED_DRAGON_CORE.get().getDefaultInstance());
            this.level().playSound(null, this.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 0.9f, 1.1f);
        }
    }
}
