package com.mushokucraft.client;

import com.mushokucraft.client.gui.IncantationOverlay;
import com.mushokucraft.client.gui.MasteryOverlay;
import com.mushokucraft.client.gui.QTEOverlay;
import com.mushokucraft.client.hud.ManaHudManager;
import com.mushokucraft.client.render.MagicBookItemRenderer;
import com.mushokucraft.client.render.entity.AirStrikeRenderer;
import com.mushokucraft.client.render.entity.ArcaneToadRenderer;
import com.mushokucraft.client.render.entity.DeadArcaneToadRenderer;
import com.mushokucraft.client.render.entity.DeadEntRenderer;
import com.mushokucraft.client.render.entity.DeadRedDragonRenderer;
import com.mushokucraft.client.render.entity.DeadSabertoothWolfRenderer;
import com.mushokucraft.client.render.entity.EntRenderer;
import com.mushokucraft.client.render.entity.MagicProjectileRenderer;
import com.mushokucraft.client.render.entity.RedDragonRenderer;
import com.mushokucraft.client.render.entity.SabertoothWolfRenderer;
import com.mushokucraft.client.render.model.FireballModel;
import com.mushokucraft.client.render.model.IcicleBreakTargetModel;
import com.mushokucraft.client.render.model.IcicleModel;
import com.mushokucraft.client.render.model.MagicProjectileModel;
import com.mushokucraft.client.render.model.RockBulletModel;
import com.mushokucraft.client.render.model.WaterballModel;
import com.mushokucraft.init.ModEntities;
import com.mushokucraft.init.ModItems;
import dev.architectury.event.events.client.ClientGuiEvent;
import dev.architectury.registry.client.level.entity.EntityModelLayerRegistry;
import dev.architectury.registry.client.level.entity.EntityRendererRegistry;
import dev.kosmx.playerAnim.api.layered.ModifierLayer;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationFactory;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.resources.ResourceLocation;

public class ModClientSetup {

    public static void register() {
        com.mushokucraft.client.network.ClientNetworking.register();
        PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(
                ResourceLocation.fromNamespaceAndPath("mushokucraft", "animation"),
                42,
                player -> new ModifierLayer<>()
        );
        com.mushokucraft.init.ModBlockEntities.MAGIC_CIRCLE_BE.listen(type -> {
            dev.architectury.registry.client.rendering.BlockEntityRendererRegistry.register(
                    type,
                    com.mushokucraft.client.render.block.MagicCircleBlockEntityRenderer::new
            );
        });
        com.mushokucraft.init.ModBlockEntities.DUNGEON_SPAWN_MARKER_BE.listen(type -> {
            dev.architectury.registry.client.rendering.BlockEntityRendererRegistry.register(
                    type,
                    com.mushokucraft.client.render.block.DungeonSpawnMarkerBlockEntityRenderer::new
            );
        });

        ClientGuiEvent.RENDER_HUD.register((graphics, tickDelta) -> {
            ManaHudManager.render(graphics, tickDelta);
            IncantationOverlay.render(graphics, tickDelta);
            MasteryOverlay.render(graphics, tickDelta);
            QTEOverlay.render(graphics, tickDelta);
            com.mushokucraft.client.gui.WaterGodDomeOverlay.render(graphics, tickDelta);
        });

        EntityRendererRegistry.register(ModEntities.WATERBALL, com.mushokucraft.client.render.entity.WaterballRenderer::new);
        EntityRendererRegistry.register(ModEntities.FIREBALL, com.mushokucraft.client.render.entity.FireballRenderer::new);
        EntityRendererRegistry.register(ModEntities.ROCK_BULLET, com.mushokucraft.client.render.entity.RockBulletRenderer::new);
        EntityRendererRegistry.register(ModEntities.AIR_STRIKE, AirStrikeRenderer::new);
        EntityRendererRegistry.register(ModEntities.WATER_SLICE, com.mushokucraft.client.render.entity.WaterSliceRenderer::new);
        EntityRendererRegistry.register(ModEntities.ICICLE_BREAK_TARGET, com.mushokucraft.client.render.entity.IcicleBreakTargetRenderer::new);
        EntityRendererRegistry.register(ModEntities.ICICLE_ENTITY, com.mushokucraft.client.render.entity.IcicleRenderer::new);
        EntityRendererRegistry.register(ModEntities.THROWN_SWORD, ThrownItemRenderer::new);
        EntityRendererRegistry.register(ModEntities.SABERTOOTH_WOLF, SabertoothWolfRenderer::new);
        EntityRendererRegistry.register(ModEntities.DEAD_SABERTOOTH_WOLF, DeadSabertoothWolfRenderer::new);
        EntityRendererRegistry.register(ModEntities.ARCANE_TOAD, ArcaneToadRenderer::new);
        EntityRendererRegistry.register(ModEntities.DEAD_ARCANE_TOAD, DeadArcaneToadRenderer::new);
        EntityRendererRegistry.register(ModEntities.ENT, EntRenderer::new);
        EntityRendererRegistry.register(ModEntities.DEAD_ENT, DeadEntRenderer::new);
        EntityRendererRegistry.register(ModEntities.RED_DRAGON, RedDragonRenderer::new);
        EntityRendererRegistry.register(ModEntities.DEAD_RED_DRAGON, DeadRedDragonRenderer::new);
        EntityRendererRegistry.register(ModEntities.CUMULONIMBUS_STORM, com.mushokucraft.client.render.entity.CumulonimbusRenderer::new);
        EntityRendererRegistry.register(ModEntities.FLAME_PILLAR, com.mushokucraft.client.render.entity.FlamePillarRenderer::new);
        EntityRendererRegistry.register(ModEntities.EXODUS_FLAME, com.mushokucraft.client.render.entity.ExodusFlameRenderer::new);
        EntityRendererRegistry.register(ModEntities.FLASHOVER, com.mushokucraft.client.render.entity.FlashoverRenderer::new);
        EntityRendererRegistry.register(ModEntities.EARTH_LANCE, com.mushokucraft.client.render.entity.EarthLanceRenderer::new);
        EntityRendererRegistry.register(ModEntities.STONE_PILLAR, com.mushokucraft.client.render.entity.StonePillarRenderer::new);
        EntityRendererRegistry.register(ModEntities.SANDSTORM, com.mushokucraft.client.render.entity.SandstormRenderer::new);
        EntityRendererRegistry.register(ModEntities.TORNADO, com.mushokucraft.client.render.entity.TornadoRenderer::new);
        EntityRendererRegistry.register(ModEntities.TYPHOON, com.mushokucraft.client.render.entity.TyphoonRenderer::new);
        EntityRendererRegistry.register(ModEntities.NORTH_GOD_CLONE, com.mushokucraft.client.render.entity.NorthGodCloneRenderer::new);
        EntityRendererRegistry.register(ModEntities.NORTH_GOD_SMOKE_BOMB, ThrownItemRenderer::new);
        EntityRendererRegistry.register(ModEntities.NORTH_GOD_SMOKE_CLOUD, net.minecraft.client.renderer.entity.NoopRenderer::new);
        EntityRendererRegistry.register(ModEntities.WATER_GOD_DOME, com.mushokucraft.client.render.entity.WaterGodDomeRenderer::new);
        EntityRendererRegistry.register(ModEntities.AEGIS_WARD, com.mushokucraft.client.render.entity.AegisWardRenderer::new);
        EntityRendererRegistry.register(ModEntities.RUNIC_BULWARK, com.mushokucraft.client.render.entity.RunicBulwarkRenderer::new);
        EntityRendererRegistry.register(ModEntities.DISTURB_MAGIC, com.mushokucraft.client.render.entity.DisturbMagicRenderer::new);
        EntityRendererRegistry.register(ModEntities.SANCTUARY_DOME, com.mushokucraft.client.render.entity.SanctuaryDomeRenderer::new);
        EntityRendererRegistry.register(ModEntities.ABSOLUTE_BASTION, com.mushokucraft.client.render.entity.AbsoluteBastionRenderer::new);
        EntityRendererRegistry.register(ModEntities.HEALING_ORB, com.mushokucraft.client.render.entity.HealingOrbRenderer::new);
        EntityRendererRegistry.register(ModEntities.EX_HEALING, com.mushokucraft.client.render.entity.ExHealingRenderer::new);
        EntityRendererRegistry.register(ModEntities.HIGH_HEALING, com.mushokucraft.client.render.entity.HighHealingRenderer::new);
        EntityRendererRegistry.register(ModEntities.SAINT_HEALING, com.mushokucraft.client.render.entity.SaintHealingRenderer::new);
        EntityRendererRegistry.register(ModEntities.LIGHTNING_KING, net.minecraft.client.renderer.entity.NoopRenderer::new);
        EntityRendererRegistry.register(ModEntities.SOLAR_PROMINENCE, net.minecraft.client.renderer.entity.NoopRenderer::new);
        EntityRendererRegistry.register(ModEntities.TECTONIC_CATACLYSM, net.minecraft.client.renderer.entity.NoopRenderer::new);
        EntityRendererRegistry.register(ModEntities.TEMPEST_VORTEX, net.minecraft.client.renderer.entity.NoopRenderer::new);
        EntityRendererRegistry.register(ModEntities.DIVINE_REVIVAL, net.minecraft.client.renderer.entity.NoopRenderer::new);

        // Dungeon Mobs, Bosses, Carcasses & Auxiliary Entities
        EntityRendererRegistry.register(ModEntities.RIFT_STALKER, com.mushokucraft.client.render.entity.RiftStalkerRenderer::new);
        EntityRendererRegistry.register(ModEntities.WARP_SENTINEL, com.mushokucraft.client.render.entity.WarpSentinelRenderer::new);
        EntityRendererRegistry.register(ModEntities.MANATITE_HYDRA, com.mushokucraft.client.render.entity.ManatiteHydraRenderer::new);
        EntityRendererRegistry.register(ModEntities.LIVING_AEGIS, com.mushokucraft.client.render.entity.LivingAegisRenderer::new);
        EntityRendererRegistry.register(ModEntities.SEAL_WEAVER, com.mushokucraft.client.render.entity.SealWeaverRenderer::new);
        EntityRendererRegistry.register(ModEntities.BASTION_ARCHON, com.mushokucraft.client.render.entity.BastionArchonRenderer::new);
        EntityRendererRegistry.register(ModEntities.DEAD_RIFT_STALKER, com.mushokucraft.client.render.entity.DeadRiftStalkerRenderer::new);
        EntityRendererRegistry.register(ModEntities.DEAD_WARP_SENTINEL, com.mushokucraft.client.render.entity.DeadWarpSentinelRenderer::new);
        EntityRendererRegistry.register(ModEntities.DEAD_MANATITE_HYDRA, com.mushokucraft.client.render.entity.DeadManatiteHydraRenderer::new);
        EntityRendererRegistry.register(ModEntities.DEAD_LIVING_AEGIS, com.mushokucraft.client.render.entity.DeadLivingAegisRenderer::new);
        EntityRendererRegistry.register(ModEntities.DEAD_SEAL_WEAVER, com.mushokucraft.client.render.entity.DeadSealWeaverRenderer::new);
        EntityRendererRegistry.register(ModEntities.DEAD_BASTION_ARCHON, com.mushokucraft.client.render.entity.DeadBastionArchonRenderer::new);
        EntityRendererRegistry.register(ModEntities.SPATIAL_RIFT, com.mushokucraft.client.render.entity.SpatialRiftRenderer::new);
        EntityRendererRegistry.register(ModEntities.BARRIER_PYLON, com.mushokucraft.client.render.entity.BarrierPylonRenderer::new);
        EntityRendererRegistry.register(ModEntities.BARRIER_SNARE, com.mushokucraft.client.render.entity.BarrierSnareRenderer::new);

        EntityModelLayerRegistry.register(WaterballModel.LAYER_LOCATION, WaterballModel::createBodyLayer);
        EntityModelLayerRegistry.register(com.mushokucraft.client.render.model.WaterSliceModel.LAYER_LOCATION, com.mushokucraft.client.render.model.WaterSliceModel::createBodyLayer);
        EntityModelLayerRegistry.register(FireballModel.LAYER_LOCATION, FireballModel::createBodyLayer);
        EntityModelLayerRegistry.register(RockBulletModel.LAYER_LOCATION, RockBulletModel::createBodyLayer);
        EntityModelLayerRegistry.register(MagicProjectileModel.LAYER_LOCATION, MagicProjectileModel::createBodyLayer);
        EntityModelLayerRegistry.register(IcicleModel.LAYER_LOCATION, IcicleModel::createBodyLayer);
        EntityModelLayerRegistry.register(IcicleBreakTargetModel.LAYER_LOCATION, IcicleBreakTargetModel::createBodyLayer);
        EntityModelLayerRegistry.register(com.mushokucraft.client.render.model.FlamePillarModel.LAYER_LOCATION, com.mushokucraft.client.render.model.FlamePillarModel::createBodyLayer);
        EntityModelLayerRegistry.register(com.mushokucraft.client.render.model.ExodusFlameModel.LAYER_LOCATION, com.mushokucraft.client.render.model.ExodusFlameModel::createBodyLayer);
        EntityModelLayerRegistry.register(com.mushokucraft.client.render.model.FlashoverModel.LAYER_LOCATION, com.mushokucraft.client.render.model.FlashoverModel::createBodyLayer);
        EntityModelLayerRegistry.register(com.mushokucraft.client.render.model.EarthLanceModel.LAYER_LOCATION, com.mushokucraft.client.render.model.EarthLanceModel::createBodyLayer);
        EntityModelLayerRegistry.register(com.mushokucraft.client.render.model.StonePillarModel.LAYER_LOCATION, com.mushokucraft.client.render.model.StonePillarModel::createBodyLayer);
        EntityModelLayerRegistry.register(com.mushokucraft.client.render.model.SandstormModel.LAYER_LOCATION, com.mushokucraft.client.render.model.SandstormModel::createBodyLayer);
        EntityModelLayerRegistry.register(com.mushokucraft.client.render.model.CumulonimbusModel.LAYER_LOCATION, com.mushokucraft.client.render.model.CumulonimbusModel::createBodyLayer);
        EntityModelLayerRegistry.register(com.mushokucraft.client.render.model.AirStrikeModel.LAYER_LOCATION, com.mushokucraft.client.render.model.AirStrikeModel::createBodyLayer);
        EntityModelLayerRegistry.register(com.mushokucraft.client.render.model.TornadoModel.LAYER_LOCATION, com.mushokucraft.client.render.model.TornadoModel::createBodyLayer);
        EntityModelLayerRegistry.register(com.mushokucraft.client.render.model.TyphoonModel.LAYER_LOCATION, com.mushokucraft.client.render.model.TyphoonModel::createBodyLayer);
        EntityModelLayerRegistry.register(com.mushokucraft.client.render.model.RunicBulwarkModel.LAYER_LOCATION, com.mushokucraft.client.render.model.RunicBulwarkModel::createBodyLayer);

        dev.architectury.event.events.client.ClientLifecycleEvent.CLIENT_SETUP.register(minecraft -> {
            registerModularWeaponProperties();
            registerItemColors();
        });
    }

    private static void registerItemColors() {
        dev.architectury.registry.client.rendering.ColorHandlerRegistry.registerItemColors(
                com.mushokucraft.client.render.ModItemColors::getElixirColor,
                ModItems.CUSTOM_ELIXIR.get()
        );
    }

    private static void registerModularWeaponProperties() {
        ResourceLocation hasCoreId = ResourceLocation.fromNamespaceAndPath("mushokucraft", "has_core");
        net.minecraft.client.renderer.item.ClampedItemPropertyFunction hasCoreFunc =
                (stack, level, entity, seed) -> com.mushokucraft.weapon.modular.ModularWeaponItem.getCore(stack) != null ? 1.0F : 0.0F;

        dev.architectury.registry.item.ItemPropertiesRegistry.register(ModItems.MODULAR_SWORD.get(), hasCoreId, hasCoreFunc);
        dev.architectury.registry.item.ItemPropertiesRegistry.register(ModItems.MODULAR_GREATSWORD.get(), hasCoreId, hasCoreFunc);
        dev.architectury.registry.item.ItemPropertiesRegistry.register(ModItems.MODULAR_SCYTHE.get(), hasCoreId, hasCoreFunc);
        dev.architectury.registry.item.ItemPropertiesRegistry.register(ModItems.MODULAR_DAGGER.get(), hasCoreId, hasCoreFunc);
        dev.architectury.registry.item.ItemPropertiesRegistry.register(ModItems.MODULAR_KATANA.get(), hasCoreId, hasCoreFunc);
        dev.architectury.registry.item.ItemPropertiesRegistry.register(ModItems.MODULAR_RAPIER.get(), hasCoreId, hasCoreFunc);
    }
}
