package com.mushokucraft.network;

import dev.architectury.networking.NetworkManager;
import dev.architectury.utils.Env;
import dev.architectury.utils.EnvExecutor;
import net.minecraft.server.level.ServerPlayer;

public class ModNetworking {

    public static void register() {
        // Register client receivers on client environment only
        EnvExecutor.runInEnv(Env.CLIENT, () -> () -> com.mushokucraft.client.network.ClientNetworking.register());
        // Register S2C payload codecs on dedicated server so ServerPlayNetworking / NeoForge can send them
        EnvExecutor.runInEnv(Env.SERVER, () -> ModNetworking::registerS2CPayloadTypes);

        // Server receivers (C2S)
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, CastSpellPacket.TYPE, CastSpellPacket.STREAM_CODEC, (packet, context) -> {
            if (context.getPlayer() instanceof ServerPlayer sp) {
                context.queue(() -> packet.handle(sp));
            }
        });
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, StartChargePacket.TYPE, StartChargePacket.STREAM_CODEC, (packet, context) -> {
            if (context.getPlayer() instanceof ServerPlayer sp) {
                context.queue(() -> packet.handle(sp));
            }
        });
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, ReleaseChargePacket.TYPE, ReleaseChargePacket.STREAM_CODEC, (packet, context) -> {
            if (context.getPlayer() instanceof ServerPlayer sp) {
                context.queue(() -> packet.handle(sp));
            }
        });
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, StartLearnSpellPacket.TYPE, StartLearnSpellPacket.STREAM_CODEC, (packet, context) -> {
            if (context.getPlayer() instanceof ServerPlayer sp) {
                context.queue(() -> packet.handle(sp));
            }
        });
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, QteResultPacket.TYPE, QteResultPacket.STREAM_CODEC, (packet, context) -> {
            if (context.getPlayer() instanceof ServerPlayer sp) {
                context.queue(() -> packet.handle(sp));
            }
        });
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, ChangeStancePacket.TYPE, ChangeStancePacket.STREAM_CODEC, (packet, context) -> {
            if (context.getPlayer() instanceof ServerPlayer sp) {
                context.queue(() -> packet.handle(sp));
            }
        });
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, TriggerParryPacket.TYPE, TriggerParryPacket.STREAM_CODEC, (packet, context) -> {
            if (context.getPlayer() instanceof ServerPlayer sp) {
                context.queue(() -> packet.handle(sp));
            }
        });
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, ToggleToukiPacket.TYPE, ToggleToukiPacket.STREAM_CODEC, (packet, context) -> {
            if (context.getPlayer() instanceof ServerPlayer sp) {
                context.queue(() -> packet.handle(sp));
            }
        });
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, ToggleAirCushionPacket.TYPE, ToggleAirCushionPacket.STREAM_CODEC, (packet, context) -> {
            if (context.getPlayer() instanceof ServerPlayer sp) {
                context.queue(() -> packet.handleServer(sp));
            }
        });
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, InscribeCanvasPacket.TYPE, InscribeCanvasPacket.STREAM_CODEC, (packet, context) -> {
            if (context.getPlayer() instanceof ServerPlayer sp) {
                context.queue(() -> packet.handle(sp));
            }
        });
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, ConsumeCanvasInkPacket.TYPE, ConsumeCanvasInkPacket.STREAM_CODEC, (packet, context) -> {
            if (context.getPlayer() instanceof ServerPlayer sp) {
                context.queue(() -> packet.handle(sp));
            }
        });
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, SaveCanvasDraftPacket.TYPE, SaveCanvasDraftPacket.STREAM_CODEC, (packet, context) -> {
            if (context.getPlayer() instanceof ServerPlayer sp) {
                context.queue(() -> packet.handle(sp));
            }
        });
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, StartForgingPacket.TYPE, StartForgingPacket.STREAM_CODEC, (packet, context) -> {
            if (context.getPlayer() instanceof ServerPlayer sp) {
                context.queue(() -> packet.handle(sp));
            }
        });
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, ForgeWeaponPacket.TYPE, ForgeWeaponPacket.STREAM_CODEC, (packet, context) -> {
            if (context.getPlayer() instanceof ServerPlayer sp) {
                context.queue(() -> packet.handle(sp));
            }
        });
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, CancelCastPacket.TYPE, CancelCastPacket.STREAM_CODEC, (packet, context) -> {
            if (context.getPlayer() instanceof ServerPlayer sp) {
                context.queue(() -> packet.handle(sp));
            }
        });
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, CompleteBrewingPacket.TYPE, CompleteBrewingPacket.STREAM_CODEC, (packet, context) -> {
            if (context.getPlayer() instanceof ServerPlayer sp) {
                context.queue(() -> packet.handleServer(sp));
            }
        });
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, FailBrewingPacket.TYPE, FailBrewingPacket.STREAM_CODEC, (packet, context) -> {
            if (context.getPlayer() instanceof ServerPlayer sp) {
                context.queue(() -> packet.handleServer(sp));
            }
        });
    }

    private static void registerS2CPayloadTypes() {
        NetworkManager.registerS2CPayloadType(SyncManaPacket.TYPE, SyncManaPacket.STREAM_CODEC);
        NetworkManager.registerS2CPayloadType(CastStartedPacket.TYPE, CastStartedPacket.STREAM_CODEC);
        NetworkManager.registerS2CPayloadType(LearnSpellSyncPacket.TYPE, LearnSpellSyncPacket.STREAM_CODEC);
        NetworkManager.registerS2CPayloadType(QteTriggerPacket.TYPE, QteTriggerPacket.STREAM_CODEC);
        NetworkManager.registerS2CPayloadType(LearnSpellResultPacket.TYPE, LearnSpellResultPacket.STREAM_CODEC);
        NetworkManager.registerS2CPayloadType(SyncToukiPacket.TYPE, SyncToukiPacket.STREAM_CODEC);
        NetworkManager.registerS2CPayloadType(SyncAirCushionPacket.TYPE, SyncAirCushionPacket.STREAM_CODEC);
        NetworkManager.registerS2CPayloadType(SyncFullMasteryPacket.TYPE, SyncFullMasteryPacket.STREAM_CODEC);
        NetworkManager.registerS2CPayloadType(MasteryGainedPacket.TYPE, MasteryGainedPacket.STREAM_CODEC);
        NetworkManager.registerS2CPayloadType(SyncMagicCirclesPacket.TYPE, SyncMagicCirclesPacket.STREAM_CODEC);
        NetworkManager.registerS2CPayloadType(CastEndedPacket.TYPE, CastEndedPacket.STREAM_CODEC);
        NetworkManager.registerS2CPayloadType(DiscoverPlantPacket.TYPE, DiscoverPlantPacket.STREAM_CODEC);
        NetworkManager.registerS2CPayloadType(SyncCauldronStatePacket.TYPE, SyncCauldronStatePacket.STREAM_CODEC);
        NetworkManager.registerS2CPayloadType(StartBrewingPacket.TYPE, StartBrewingPacket.STREAM_CODEC);
        NetworkManager.registerS2CPayloadType(SyncWaterGodDomePacket.TYPE, SyncWaterGodDomePacket.STREAM_CODEC);
        NetworkManager.registerS2CPayloadType(SyncRemoteCastPacket.TYPE, SyncRemoteCastPacket.STREAM_CODEC);
    }
}
