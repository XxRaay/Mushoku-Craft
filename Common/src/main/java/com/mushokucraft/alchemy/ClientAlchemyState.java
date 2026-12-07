package com.mushokucraft.alchemy;

import com.mushokucraft.alchemy.plant.AlchemyPlant;
import com.mushokucraft.alchemy.plant.PlantAlchemyProperties;
import com.mushokucraft.alchemy.plant.PlantTrait;
import com.mushokucraft.alchemy.plant.WorldSeedAlchemyGenerator;
import com.mushokucraft.data.PlayerMasteryData;
import com.mushokucraft.data.PlayerMasteryProvider;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

public class ClientAlchemyState {
    private static long clientSeed = 0L;

    public static void setClientSeed(long seed) {
        clientSeed = seed;
    }

    public static long getClientSeed() {
        if (clientSeed == 0L && Minecraft.getInstance().level != null) {
            // Fallback to client magic circle state seed if available
            clientSeed = com.mushokucraft.magic.circle.ClientMagicCircleState.getClientSeed();
        }
        return clientSeed;
    }

    public static boolean isDiscovered(ResourceLocation plantId) {
        if (Minecraft.getInstance().player == null) return false;
        PlayerMasteryData data = PlayerMasteryProvider.get(Minecraft.getInstance().player);
        if (data == null) return false;
        return data.isPlantDiscovered(plantId);
    }

    public static boolean isTraitDiscovered(ResourceLocation plantId, PlantTrait trait) {
        if (Minecraft.getInstance().player == null) return false;
        PlayerMasteryData data = PlayerMasteryProvider.get(Minecraft.getInstance().player);
        if (data == null) return false;
        return data.isTraitDiscovered(plantId, trait);
    }

    public static PlantAlchemyProperties getProperties(AlchemyPlant plant) {
        return WorldSeedAlchemyGenerator.getProperties(getClientSeed(), plant);
    }
}
