package com.mushokucraft.entity.monster;

import com.mushokucraft.MushokuCraftCommon;
import com.mushokucraft.config.MushokuConfig;
import com.mushokucraft.entity.AbstractCarcassEntity;
import com.mushokucraft.init.ModItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootTable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class DeadArcaneToadEntity extends AbstractCarcassEntity implements GeoEntity {
    private static final RawAnimation CORPSE_ANIM = RawAnimation.begin().thenLoop("corpse");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public static final ResourceKey<LootTable> CARCASS_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(MushokuCraftCommon.MOD_ID, "entities/dead_arcane_toad_carcass")
    );

    public DeadArcaneToadEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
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
        if (this.random.nextFloat() < MushokuConfig.ARCANE_TOAD_CORE_DROP_CHANCE.get()) {
            this.spawnAtLocation(ModItems.ARCANE_TOAD_CORE.get().getDefaultInstance());
            this.level().playSound(null, this.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.8f, 1.4f);
        }
    }
}
