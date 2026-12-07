package com.mushokucraft.fabric.client;

import com.mushokucraft.client.input.CombatInputHandler;
import com.mushokucraft.client.input.MenuInputHandler;
import com.mushokucraft.client.input.ModKeybindings;
import com.mushokucraft.client.input.QteInputHandler;
import com.mushokucraft.client.ModClientSetup;
import com.mushokucraft.event.ModClientEvents;
import com.mushokucraft.init.ModBlocks;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.RenderType;

public class MushokuCraftFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModClientEvents.register();
        ModClientSetup.register();
        net.minecraft.client.gui.screens.MenuScreens.register(com.mushokucraft.init.ModMenuTypes.MODULAR_ANVIL.get(), com.mushokucraft.client.gui.ModularAnvilScreen::new);
        
        CombatInputHandler.register();
        MenuInputHandler.register();
        QteInputHandler.register();
        ModKeybindings.register();

        net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry.ITEM.register(
                com.mushokucraft.client.render.ModItemColors::getModularWeaponColor,
                com.mushokucraft.init.ModItems.MODULAR_SWORD.get(),
                com.mushokucraft.init.ModItems.MODULAR_GREATSWORD.get(),
                com.mushokucraft.init.ModItems.MODULAR_SCYTHE.get(),
                com.mushokucraft.init.ModItems.MODULAR_DAGGER.get(),
                com.mushokucraft.init.ModItems.MODULAR_KATANA.get(),
                com.mushokucraft.init.ModItems.MODULAR_RAPIER.get()
        );

        net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry.ITEM.register(
                com.mushokucraft.client.render.ModItemColors::getElixirColor,
                com.mushokucraft.init.ModItems.CUSTOM_ELIXIR.get()
        );

        // Register magic circle block entity renderer on Fabric directly
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                com.mushokucraft.init.ModBlockEntities.MAGIC_CIRCLE_BE.get(),
                com.mushokucraft.client.render.block.MagicCircleBlockEntityRenderer::new
        );
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                com.mushokucraft.init.ModBlockEntities.DUNGEON_SPAWN_MARKER_BE.get(),
                com.mushokucraft.client.render.block.DungeonSpawnMarkerBlockEntityRenderer::new
        );

        // Register render types for special blocks
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.MAGIC_CIRCLE.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.AIR_CUSHION.get(), RenderType.translucent());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.BARRIER_WALL.get(), RenderType.translucent());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.DUNGEON_BARRIER_GATE.get(), RenderType.translucent());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.DUNGEON_FLOOR_PORTAL.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.DUNGEON_SPAWN_MARKER.get(), RenderType.translucent());
    }
}
