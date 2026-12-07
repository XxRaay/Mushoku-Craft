package com.mushokucraft.event;

import com.mushokucraft.magic.ServerChargeManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import dev.architectury.event.events.common.InteractionEvent;
import dev.architectury.event.EventResult;

import java.util.function.BooleanSupplier;

public class PlayerInteractionBlocker {
    private static volatile BooleanSupplier clientBusySupplier = () -> false;

    public static void setClientBusySupplier(BooleanSupplier supplier) {
        clientBusySupplier = supplier != null ? supplier : () -> false;
    }

    private static boolean isBusy(Player player) {
        if (player.level().isClientSide) {
            return clientBusySupplier.getAsBoolean();
        }
        if (player instanceof ServerPlayer sp) {
            return ServerChargeManager.isCharging(sp) || com.mushokucraft.magic.ServerCastManager.hasActiveCast(sp.getUUID());
        }
        return false;
    }

    public static void register() {
        InteractionEvent.LEFT_CLICK_BLOCK.register((player, hand, pos, direction) -> {
            if (isBusy(player)) {
                return EventResult.interruptFalse();
            }
            return EventResult.pass();
        });

        InteractionEvent.RIGHT_CLICK_BLOCK.register((player, hand, pos, direction) -> {
            if (isBusy(player)) {
                return EventResult.interruptFalse();
            }
            return EventResult.pass();
        });

        InteractionEvent.RIGHT_CLICK_ITEM.register((player, hand) -> {
            if (isBusy(player)) {
                return dev.architectury.event.CompoundEventResult.interruptFalse(null);
            }
            return dev.architectury.event.CompoundEventResult.pass();
        });

        InteractionEvent.INTERACT_ENTITY.register((player, entity, hand) -> {
            if (isBusy(player)) {
                return EventResult.interruptFalse();
            }
            return EventResult.pass();
        });
        
        dev.architectury.event.events.common.PlayerEvent.ATTACK_ENTITY.register((player, level, entity, hand, result) -> {
            if (isBusy(player)) {
                return EventResult.interruptFalse();
            }
            return EventResult.pass();
        });
    }
}


