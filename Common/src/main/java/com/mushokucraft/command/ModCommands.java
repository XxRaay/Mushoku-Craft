package com.mushokucraft.command;

import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mushokucraft.combat.SwordCombatHandler;
import dev.architectury.event.events.common.CommandRegistrationEvent;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import java.util.Collection;
import java.util.UUID;

public class ModCommands {
    public static void register() {
        CommandRegistrationEvent.EVENT.register((dispatcher, registry, selection) -> {
            dispatcher.register(Commands.literal("mushoku")
                    .requires(source -> source.hasPermission(2))
                    // Mana
                    .then(Commands.literal("mana")
                            .then(Commands.literal("set")
                                    .then(Commands.argument("targets", EntityArgument.players())
                                            .then(Commands.argument("amount", FloatArgumentType.floatArg(0.0f))
                                                    .executes(ctx -> setMana(ctx, "set")))))
                            .then(Commands.literal("setmax")
                                    .then(Commands.argument("targets", EntityArgument.players())
                                            .then(Commands.argument("amount", FloatArgumentType.floatArg(0.0f))
                                                    .executes(ctx -> setMana(ctx, "setmax")))))
                            .then(Commands.literal("setregen")
                                    .then(Commands.argument("targets", EntityArgument.players())
                                            .then(Commands.argument("amount", FloatArgumentType.floatArg(0.0f))
                                                    .executes(ctx -> setMana(ctx, "setregen"))))))
                    // Mastery
                    .then(Commands.literal("mastery")
                            .then(Commands.literal("spell")
                                    .then(Commands.argument("targets", EntityArgument.players())
                                            .then(Commands.argument("spell", ResourceLocationArgument.id())
                                                    .then(Commands.argument("amount", FloatArgumentType.floatArg(0.0f, 1.0f))
                                                            .executes(ctx -> setMastery(ctx, "spell"))))))
                            .then(Commands.literal("school")
                                    .then(Commands.argument("targets", EntityArgument.players())
                                            .then(Commands.argument("school", StringArgumentType.word())
                                                    .then(Commands.argument("amount", FloatArgumentType.floatArg(0.0f, 1.0f))
                                                            .executes(ctx -> setMastery(ctx, "school"))))))
                            .then(Commands.literal("stance")
                                    .then(Commands.argument("targets", EntityArgument.players())
                                            .then(Commands.argument("stance", StringArgumentType.word())
                                                    .then(Commands.argument("amount", FloatArgumentType.floatArg(0.0f, 1.0f))
                                                            .executes(ctx -> setMastery(ctx, "stance")))))))
                    // Structure: /mushoku structure <name> [pos]
                    .then(Commands.literal("structure")
                            .then(createStructureNode("mage_house"))
                            .then(createStructureNode("mage_house_plains"))
                            .then(createStructureNode("mage_house_taiga"))
                            .then(createStructureNode("mage_house_savanna"))
                            .then(createStructureNode("mage_house_snowy"))
                            .then(createStructureNode("mage_house_desert"))
                            .then(Commands.argument("name", StringArgumentType.string())
                                    .executes(ctx -> spawnStructure(ctx, StringArgumentType.getString(ctx, "name"), false))
                                    .then(Commands.argument("pos", BlockPosArgument.blockPos())
                                            .executes(ctx -> spawnStructure(ctx, StringArgumentType.getString(ctx, "name"), true)))))
                    // Structure alias: /mushoku spawn_structure <name> [pos]
                    .then(Commands.literal("spawn_structure")
                            .then(createStructureNode("mage_house"))
                            .then(createStructureNode("mage_house_plains"))
                            .then(createStructureNode("mage_house_taiga"))
                            .then(createStructureNode("mage_house_savanna"))
                            .then(createStructureNode("mage_house_snowy"))
                            .then(createStructureNode("mage_house_desert"))
                            .then(Commands.argument("name", StringArgumentType.string())
                                    .executes(ctx -> spawnStructure(ctx, StringArgumentType.getString(ctx, "name"), false))
                                    .then(Commands.argument("pos", BlockPosArgument.blockPos())
                                            .executes(ctx -> spawnStructure(ctx, StringArgumentType.getString(ctx, "name"), true)))))
                    // Debug
                    .then(Commands.literal("debug").executes(ctx -> {
                        Entity entity = ctx.getSource().getEntity();
                        if (entity instanceof ServerPlayer player) {
                            UUID uuid = player.getUUID();
                            if (SwordCombatHandler.DEBUG_PLAYERS.contains(uuid)) {
                                SwordCombatHandler.DEBUG_PLAYERS.remove(uuid);
                                ctx.getSource().sendSuccess(() -> Component.literal("Touki debug panel §cDISABLED"), false);
                            } else {
                                SwordCombatHandler.DEBUG_PLAYERS.add(uuid);
                                ctx.getSource().sendSuccess(() -> Component.literal("Touki debug panel §aENABLED"), false);
                            }
                        }
                        return 1;
                    }))
                    // Dungeons: /mushoku dungeon <enter teleport|spawn_barrier|spawn_ruins|reset_markers|status>
                    .then(Commands.literal("dungeon")
                            .then(Commands.literal("enter")
                                    .then(Commands.literal("teleport")
                                            .executes(ctx -> {
                                                ServerPlayer player = ctx.getSource().getPlayerOrException();
                                                boolean ok = com.mushokucraft.dungeon.DungeonManager.enterNewTeleportLabyrinth(player);
                                                if (!ok) {
                                                    ctx.getSource().sendFailure(Component.translatable("message.mushokucraft.dungeon_enter_failed"));
                                                    return 0;
                                                }
                                                ctx.getSource().sendSuccess(() -> Component.translatable("message.mushokucraft.dungeon_entered_teleport"), false);
                                                return 1;
                                            })))
                            .then(Commands.literal("spawn_barrier")
                                    .executes(ctx -> spawnDungeonStructure(ctx, "barrier", false))
                                    .then(Commands.argument("pos", BlockPosArgument.blockPos())
                                            .executes(ctx -> spawnDungeonStructure(ctx, "barrier", true))))
                            .then(Commands.literal("spawn_ruins")
                                    .executes(ctx -> spawnDungeonStructure(ctx, "ruins", false))
                                    .then(Commands.argument("pos", BlockPosArgument.blockPos())
                                            .executes(ctx -> spawnDungeonStructure(ctx, "ruins", true))))
                            .then(Commands.literal("reset_markers")
                                    .executes(ctx -> {
                                        ServerPlayer player = ctx.getSource().getPlayerOrException();
                                        int count = com.mushokucraft.dungeon.DungeonManager.resetMarkersNearby(
                                                player.serverLevel(), player.blockPosition(), 96.0);
                                        ctx.getSource().sendSuccess(() -> Component.translatable("message.mushokucraft.dungeon_markers_reset", count), false);
                                        return count;
                                    }))
                            .then(Commands.literal("status")
                                    .executes(ctx -> {
                                        ServerPlayer player = ctx.getSource().getPlayerOrException();
                                        boolean protectedPos = com.mushokucraft.dungeon.DungeonProtectionHandler.isProtectedDungeonPos(
                                                player.serverLevel(), player.blockPosition());
                                        String dim = player.serverLevel().dimension().location().toString();
                                        ctx.getSource().sendSuccess(() -> Component.translatable(
                                                "message.mushokucraft.dungeon_status_info",
                                                dim,
                                                protectedPos ? "PROTECTED" : "UNPROTECTED"), false);
                                        return 1;
                                    })))
            );

            // Standalone shortcut: /spawn_mage_house [pos]
            dispatcher.register(Commands.literal("spawn_mage_house")
                    .requires(source -> source.hasPermission(2))
                    .executes(ctx -> spawnStructure(ctx, "mage_house", false))
                    .then(Commands.argument("pos", BlockPosArgument.blockPos())
                            .executes(ctx -> spawnStructure(ctx, "mage_house", true)))
            );
        });
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> createStructureNode(String name) {
        return Commands.literal(name)
                .executes(ctx -> spawnStructure(ctx, name, false))
                .then(Commands.argument("pos", BlockPosArgument.blockPos())
                        .executes(ctx -> spawnStructure(ctx, name, true)));
    }

    private static int spawnStructure(CommandContext<CommandSourceStack> ctx, String name, boolean hasPos) {
        CommandSourceStack source = ctx.getSource();
        BlockPos pos;
        if (hasPos) {
            try {
                pos = BlockPosArgument.getLoadedBlockPos(ctx, "pos");
            } catch (Exception e) {
                pos = BlockPos.containing(source.getPosition());
            }
        } else {
            pos = BlockPos.containing(source.getPosition());
        }
        return AdminCommandService.spawnStructure(source, pos, name);
    }

    private static int spawnDungeonStructure(CommandContext<CommandSourceStack> ctx, String type, boolean hasPos) {
        CommandSourceStack source = ctx.getSource();
        BlockPos pos;
        if (hasPos) {
            try {
                pos = BlockPosArgument.getLoadedBlockPos(ctx, "pos");
            } catch (Exception e) {
                pos = BlockPos.containing(source.getPosition());
            }
        } else {
            pos = BlockPos.containing(source.getPosition());
        }
        net.minecraft.server.level.ServerLevel level = source.getLevel();
        BlockPos result = "barrier".equals(type)
                ? com.mushokucraft.dungeon.DungeonManager.spawnBarrierLabyrinthAt(level, pos)
                : com.mushokucraft.dungeon.DungeonManager.spawnTeleportRuinsAt(level, pos);
        if (result == null) {
            source.sendFailure(Component.translatable("message.mushokucraft.dungeon_spawn_failed"));
            return 0;
        }
        String key = "barrier".equals(type)
                ? "message.mushokucraft.dungeon_spawned_barrier"
                : "message.mushokucraft.dungeon_spawned_ruins";
        source.sendSuccess(() -> Component.translatable(key, result.getX(), result.getY(), result.getZ()), false);
        return 1;
    }

    private static int setMana(CommandContext<CommandSourceStack> ctx, String type) throws CommandSyntaxException {
        Collection<ServerPlayer> players = EntityArgument.getPlayers(ctx, "targets");
        float amount = FloatArgumentType.getFloat(ctx, "amount");
        return AdminCommandService.setMana(ctx.getSource(), players, amount, type);
    }

    private static int setMastery(CommandContext<CommandSourceStack> ctx, String type) throws CommandSyntaxException {
        Collection<ServerPlayer> players = EntityArgument.getPlayers(ctx, "targets");
        float amount = FloatArgumentType.getFloat(ctx, "amount");
        if (type.equals("spell")) {
            ResourceLocation spell = ResourceLocationArgument.getId(ctx, "spell");
            return AdminCommandService.setSpellMastery(ctx.getSource(), players, spell, amount);
        }
        if (type.equals("school")) {
            String schoolStr = StringArgumentType.getString(ctx, "school").toUpperCase();
            return AdminCommandService.setSchoolMastery(ctx.getSource(), players, schoolStr, amount);
        }
        if (type.equals("stance")) {
            String stanceStr = StringArgumentType.getString(ctx, "stance").toUpperCase();
            return AdminCommandService.setStanceMastery(ctx.getSource(), players, stanceStr, amount);
        }
        return 0;
    }
}
