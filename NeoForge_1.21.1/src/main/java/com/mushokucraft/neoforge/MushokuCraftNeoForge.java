package com.mushokucraft.neoforge;

import com.mushokucraft.MushokuCraftCommon;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import com.mushokucraft.neoforge.loot.NeoForgeLootModifiers;

@Mod(MushokuCraftCommon.MOD_ID)
public class MushokuCraftNeoForge {
    public MushokuCraftNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        MushokuCraftCommon.init();
        
        NeoForgeLootModifiers.register(modEventBus);
        
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::registerCapabilities);
        
        if (FMLEnvironment.dist == Dist.CLIENT) {
            NeoForgeClientInit.init(modContainer);
        }
    }

    private void commonSetup(net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            com.mushokucraft.neoforge.curios.CuriosIntegration.init();
            com.mushokucraft.init.ModProfessions.registerPoiStates();
            com.mushokucraft.init.ModProfessions.registerTrades();
        });
    }

    private void registerCapabilities(net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent event) {
        com.mushokucraft.neoforge.curios.CuriosIntegration.init();
    }
}
