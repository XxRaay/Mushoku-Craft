package com.mushokucraft.dungeon.gen;

import com.mushokucraft.block.dungeon.DungeonBarrierGateBlock;
import com.mushokucraft.block.dungeon.DungeonFloorPortalBlock;
import com.mushokucraft.block.dungeon.DungeonPillarBlock;
import com.mushokucraft.block.dungeon.DungeonSealPedestalBlock;
import com.mushokucraft.block.dungeon.DungeonVariant;
import com.mushokucraft.config.MushokuConfig;
import com.mushokucraft.dungeon.DungeonManager;
import com.mushokucraft.dungeon.DungeonType;
import com.mushokucraft.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.StainedGlassPaneBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class DungeonRoomBuilder {
    public static final int STRIDE = 11; // 9x9 interior + 2-block thick shared walls
    private static final int ROOM_HEIGHT = 7;

    // 24-step smooth spiral staircase ring around central 3x3 pillar (dx/dz in 1..9)
    private static final int[][] SPIRAL_SLICES = {
            {3, 3, 1, 3}, {4, 4, 1, 3}, {5, 5, 1, 3}, {6, 6, 1, 3}, {7, 7, 1, 3},
            {8, 9, 1, 2}, {7, 9, 3, 3},
            {7, 9, 4, 4}, {7, 9, 5, 5}, {7, 9, 6, 6}, {7, 9, 7, 7},
            {8, 9, 8, 9}, {7, 7, 7, 9},
            {6, 6, 7, 9}, {5, 5, 7, 9}, {4, 4, 7, 9}, {3, 3, 7, 9},
            {1, 2, 8, 9}, {1, 3, 7, 7},
            {1, 3, 6, 6}, {1, 3, 5, 5}, {1, 3, 4, 4}, {1, 3, 3, 3},
            {1, 2, 1, 2}
    };

    private static class Palette {
        final BlockState stone;
        final BlockState bricks;
        final BlockState floorTile;
        final BlockState mossy;
        final BlockState pillarY;
        final BlockState pillarX;
        final BlockState pillarZ;
        final BlockState lamp;
        final BlockState glass;
        final BlockState accent;
        final BlockState stairs;
        final BlockState gateClosed;
        final BlockState sealDormant;
        final BlockState portalDormant;
        final BlockState portalActive;
        final BlockState marker;
        final DungeonVariant variant;

        Palette(DungeonType type) {
            if (type == DungeonType.TELEPORTATION) {
                this.variant = DungeonVariant.TELEPORT;
                this.stone = ModBlocks.TELEPORT_LABYRINTH_STONE.get().defaultBlockState();
                this.bricks = ModBlocks.TELEPORT_LABYRINTH_BRICKS.get().defaultBlockState();
                this.floorTile = ModBlocks.TELEPORT_LABYRINTH_FLOOR_TILE.get().defaultBlockState();
                this.mossy = Blocks.CRYING_OBSIDIAN.defaultBlockState();
                this.pillarY = ModBlocks.TELEPORT_LABYRINTH_PILLAR.get().defaultBlockState().setValue(DungeonPillarBlock.AXIS, Direction.Axis.Y);
                this.pillarX = ModBlocks.TELEPORT_LABYRINTH_PILLAR.get().defaultBlockState().setValue(DungeonPillarBlock.AXIS, Direction.Axis.X);
                this.pillarZ = ModBlocks.TELEPORT_LABYRINTH_PILLAR.get().defaultBlockState().setValue(DungeonPillarBlock.AXIS, Direction.Axis.Z);
                this.lamp = ModBlocks.TELEPORT_LABYRINTH_RUNIC_LAMP.get().defaultBlockState();
                this.glass = Blocks.PURPLE_STAINED_GLASS.defaultBlockState();
                this.accent = Blocks.AMETHYST_BLOCK.defaultBlockState();
                this.stairs = Blocks.PURPUR_STAIRS.defaultBlockState();
            } else {
                this.variant = DungeonVariant.BARRIER;
                this.stone = ModBlocks.BARRIER_LABYRINTH_STONE.get().defaultBlockState();
                this.bricks = ModBlocks.BARRIER_LABYRINTH_BRICKS.get().defaultBlockState();
                this.floorTile = ModBlocks.BARRIER_LABYRINTH_BRICKS.get().defaultBlockState();
                this.mossy = ModBlocks.BARRIER_LABYRINTH_MOSSY_BRICKS.get().defaultBlockState();
                this.pillarY = ModBlocks.BARRIER_LABYRINTH_PILLAR.get().defaultBlockState().setValue(DungeonPillarBlock.AXIS, Direction.Axis.Y);
                this.pillarX = ModBlocks.BARRIER_LABYRINTH_PILLAR.get().defaultBlockState().setValue(DungeonPillarBlock.AXIS, Direction.Axis.X);
                this.pillarZ = ModBlocks.BARRIER_LABYRINTH_PILLAR.get().defaultBlockState().setValue(DungeonPillarBlock.AXIS, Direction.Axis.Z);
                this.lamp = ModBlocks.BARRIER_LABYRINTH_RUNIC_LAMP.get().defaultBlockState();
                this.glass = Blocks.CYAN_STAINED_GLASS.defaultBlockState();
                this.accent = Blocks.OXIDIZED_COPPER.defaultBlockState();
                this.stairs = Blocks.DEEPSLATE_BRICK_STAIRS.defaultBlockState();
            }
            this.gateClosed = ModBlocks.DUNGEON_BARRIER_GATE.get().defaultBlockState()
                    .setValue(DungeonBarrierGateBlock.VARIANT, this.variant)
                    .setValue(DungeonBarrierGateBlock.OPEN, false);
            this.sealDormant = ModBlocks.DUNGEON_SEAL_PEDESTAL.get().defaultBlockState()
                    .setValue(DungeonSealPedestalBlock.VARIANT, this.variant)
                    .setValue(DungeonSealPedestalBlock.ACTIVATED, false);
            this.portalDormant = ModBlocks.DUNGEON_FLOOR_PORTAL.get().defaultBlockState()
                    .setValue(DungeonFloorPortalBlock.VARIANT, this.variant)
                    .setValue(DungeonFloorPortalBlock.ACTIVE, false);
            this.portalActive = ModBlocks.DUNGEON_FLOOR_PORTAL.get().defaultBlockState()
                    .setValue(DungeonFloorPortalBlock.VARIANT, this.variant)
                    .setValue(DungeonFloorPortalBlock.ACTIVE, true);
            this.marker = ModBlocks.DUNGEON_SPAWN_MARKER.get().defaultBlockState();
        }
    }

    public static CompiledDungeon build(DungeonType type, int originX, int originZ, int surfaceY, int minWorldY,
                                        long seed, @Nullable BlockPos surfaceReturnPos) {
        return build(type, originX, originZ, surfaceY, minWorldY, seed, surfaceReturnPos, Level.OVERWORLD.location());
    }

    public static CompiledDungeon build(DungeonType type, int originX, int originZ, int surfaceY, int minWorldY,
                                        long seed, @Nullable BlockPos surfaceReturnPos, ResourceLocation originDim) {
        CompiledDungeon out = new CompiledDungeon();
        Palette pal = new Palette(type);
        RandomSource rng = RandomSource.create(seed);

        int f3Y;
        int f2Y;
        int f1Y;
        if (type == DungeonType.TELEPORTATION) {
            f3Y = 50;
            f2Y = 90;
            f1Y = 130;
        } else {
            f3Y = Math.max(minWorldY + 6, Math.min(surfaceY - 68, 20));
            f2Y = f3Y + 17;
            f1Y = f2Y + 13;
        }

        List<DungeonLayoutGenerator.FloorPlan> floors = DungeonLayoutGenerator.generate3Floors(type, seed, f1Y, f2Y, f3Y);
        DungeonLayoutGenerator.FloorPlan f1 = floors.get(0);
        DungeonLayoutGenerator.FloorPlan f2 = floors.get(1);
        DungeonLayoutGenerator.FloorPlan f3 = floors.get(2);

        String themeKey = type == DungeonType.TELEPORTATION ? "teleport" : "barrier";
        ResourceLocation dimLoc = type == DungeonType.TELEPORTATION
                ? DungeonManager.TELEPORT_DIM_ID
                : originDim;

        // Build each floor's maze rooms, corridors, doorways, seals, markers, and chests
        List<BlockPos> f1Gates = new ArrayList<>();
        List<BlockPos> f1Portals = new ArrayList<>();
        buildFloorGeometry(out, pal, type, themeKey, dimLoc, f1, floors, originX, originZ, rng, f1Gates, f1Portals, surfaceReturnPos, originDim);

        List<BlockPos> f2Gates = new ArrayList<>();
        List<BlockPos> f2Portals = new ArrayList<>();
        buildFloorGeometry(out, pal, type, themeKey, dimLoc, f2, floors, originX, originZ, rng, f2Gates, f2Portals, surfaceReturnPos, originDim);

        List<BlockPos> f3Gates = new ArrayList<>();
        List<BlockPos> f3Portals = new ArrayList<>();
        buildFloorGeometry(out, pal, type, themeKey, dimLoc, f3, floors, originX, originZ, rng, f3Gates, f3Portals, surfaceReturnPos, originDim);

        // Build Boss Arena & Treasure Vault south of Floor 3's exit cell (cols/2, rows-1)
        int arenaCenterX = originX + f3.exitX * STRIDE + 5;
        int arenaMinZ = originZ + f3.rows * STRIDE + 1;
        buildBossArenaAndVault(out, pal, type, themeKey, f3, originX, originZ, arenaCenterX, arenaMinZ, f3Gates, surfaceReturnPos, originDim);

        // For Barrier Labyrinth: build natural surface cave grotto + spiral shaft into Floor 1 Entrance
        int minBoundY = f3Y - 3;
        int maxBoundY = f1Y + ROOM_HEIGHT + 3;
        int maxBoundX = originX + Math.max(f2.cols * STRIDE + 1, (f3.exitX * STRIDE + 5) + 15);
        int minBoundX = Math.min(originX - 2, arenaCenterX - 15);
        int minBoundZ = originZ - 2;
        int maxBoundZ = arenaMinZ + 28 + 13;

        BoundingBox undergroundBox = new BoundingBox(minBoundX, minBoundY, minBoundZ, maxBoundX, maxBoundY, maxBoundZ);
        out.addProtectionBox(undergroundBox);

        if (type == DungeonType.BARRIER) {
            int shaftX = originX + f1.entranceX * STRIDE;
            int shaftZ = originZ + f1.entranceZ * STRIDE;
            buildBarrierSurfaceCaveAndShaft(out, pal, shaftX, shaftZ, f1Y, surfaceY, rng);
            buildBarrierStairwell(out, pal, originX + f1.exitX * STRIDE, originZ + f1.exitZ * STRIDE, f1Y, f2Y,
                    getSpiralOffsetForCell(f1.cells[f1.exitX][f1.exitZ]), false);
            buildBarrierStairwell(out, pal, originX + f2.exitX * STRIDE, originZ + f2.exitZ * STRIDE, f2Y, f3Y,
                    getSpiralOffsetForCell(f2.cells[f2.exitX][f2.exitZ]), false);

            BoundingBox entranceShaftBox = new BoundingBox(shaftX - 3, f1Y, shaftZ - 2, shaftX + 13, surfaceY + 8, shaftZ + 15);
            out.addProtectionBox(entranceShaftBox);

            minBoundX = Math.min(minBoundX, entranceShaftBox.minX());
            maxBoundX = Math.max(maxBoundX, entranceShaftBox.maxX());
            minBoundZ = Math.min(minBoundZ, entranceShaftBox.minZ());
            maxBoundZ = Math.max(maxBoundZ, entranceShaftBox.maxZ());
            maxBoundY = Math.max(maxBoundY, entranceShaftBox.maxY());
            out.setEntrySpawnPos(new BlockPos(shaftX + 5, surfaceY, shaftZ + 11));
        } else {
            int entX = originX + f1.entranceX * STRIDE + 5;
            int entZ = originZ + f1.entranceZ * STRIDE + 5;
            out.setEntrySpawnPos(new BlockPos(entX, f1Y + 1, entZ));
        }

        out.setTotalBounds(new BoundingBox(minBoundX, minBoundY, minBoundZ, maxBoundX, maxBoundY, maxBoundZ));
        return out;
    }

    private static void buildFloorGeometry(CompiledDungeon out, Palette pal, DungeonType type, String themeKey,
                                           ResourceLocation dimLoc, DungeonLayoutGenerator.FloorPlan fp,
                                           List<DungeonLayoutGenerator.FloorPlan> allFloors,
                                           int originX, int originZ, RandomSource rng,
                                           List<BlockPos> exitGatesOut, List<BlockPos> exitPortalsOut,
                                           @Nullable BlockPos surfaceReturnPos, ResourceLocation originDim) {
        int fy = fp.floorY;

        // 1. Carve and build every active cell in the grid
        for (int gx = 0; gx < fp.cols; gx++) {
            for (int gz = 0; gz < fp.rows; gz++) {
                DungeonLayoutGenerator.Cell cell = fp.cells[gx][gz];
                if (cell.type == DungeonLayoutGenerator.RoomType.UNUSED) continue;

                int x0 = originX + gx * STRIDE;
                int z0 = originZ + gz * STRIDE;
                boolean isBarrierStairCell = type == DungeonType.BARRIER
                        && (cell.type == DungeonLayoutGenerator.RoomType.ENTRANCE
                        || (cell.type == DungeonLayoutGenerator.RoomType.FLOOR_EXIT && fp.floorNumber < 3));
                boolean buildCornerPilasters = !isBarrierStairCell;
                buildCellShell(out, pal, type, x0, fy, z0, cell, rng, buildCornerPilasters);
            }
        }
        // Pass 2: wall sconces and room interiors after all shells finish so adjacent shells never overwrite East/South walls
        for (int gx = 0; gx < fp.cols; gx++) {
            for (int gz = 0; gz < fp.rows; gz++) {
                DungeonLayoutGenerator.Cell cell = fp.cells[gx][gz];
                if (cell.type == DungeonLayoutGenerator.RoomType.UNUSED) continue;

                int x0 = originX + gx * STRIDE;
                int z0 = originZ + gz * STRIDE;
                decorateCellWallNiches(out, pal, x0, fy, z0, cell);
                decorateCellInterior(out, pal, type, themeKey, dimLoc, fp, allFloors, x0, fy, z0, cell, rng, exitPortalsOut, surfaceReturnPos, originDim);
            }
        }

        // 2. Carve doorways between connected cells (plus sealed gate at FLOOR_EXIT on all 3 floors!)
        for (int gx = 0; gx < fp.cols; gx++) {
            for (int gz = 0; gz < fp.rows; gz++) {
                DungeonLayoutGenerator.Cell cell = fp.cells[gx][gz];
                if (cell.type == DungeonLayoutGenerator.RoomType.UNUSED) continue;
                int x0 = originX + gx * STRIDE;
                int z0 = originZ + gz * STRIDE;

                if (cell.openEast && gx + 1 < fp.cols) {
                    DungeonLayoutGenerator.Cell east = fp.cells[gx + 1][gz];
                    boolean sealDoor = (cell.type == DungeonLayoutGenerator.RoomType.FLOOR_EXIT
                            || east.type == DungeonLayoutGenerator.RoomType.FLOOR_EXIT);
                    buildDoorwayEW(out, pal, x0 + 10, fy, z0, sealDoor, exitGatesOut);
                }
                if (cell.openSouth && gz + 1 < fp.rows) {
                    DungeonLayoutGenerator.Cell south = fp.cells[gx][gz + 1];
                    boolean sealDoor = (cell.type == DungeonLayoutGenerator.RoomType.FLOOR_EXIT
                            || south.type == DungeonLayoutGenerator.RoomType.FLOOR_EXIT);
                    buildDoorwayNS(out, pal, x0, fy, z0 + 10, sealDoor, exitGatesOut);
                }
            }
        }

        // 3. Configure Seal Pedestal inside SEAL_CHAMBER (linking all FLOOR_EXIT gates & portals)
        BlockPos sealPos = new BlockPos(originX + fp.sealX * STRIDE + 5, fy + 2, originZ + fp.sealZ * STRIDE + 5);
        out.setDetail(sealPos.below(), pal.bricks);
        out.setDetail(sealPos, pal.sealDormant);
        out.addSeal(new CompiledDungeon.SealSpec(sealPos, "floor_seal", fp.floorNumber, null, exitGatesOut, exitPortalsOut));
    }

    private static void buildCellShell(CompiledDungeon out, Palette pal, DungeonType type,
                                       int x0, int fy, int z0, DungeonLayoutGenerator.Cell cell, RandomSource rng,
                                       boolean buildCornerPilasters) {
        // Outer solid unbreakable shell: x in [x0-1 .. x0+11], z in [z0-1 .. z0+11], y in [fy-2 .. fy+ROOM_HEIGHT+2]
        // Note: shared wall bands [x0+10..x0+11] and [z0+10..z0+11] get safely filled before doorways carve them!
        for (int dx = -1; dx <= STRIDE; dx++) {
            for (int dz = -1; dz <= STRIDE; dz++) {
                boolean isOuterRim = (dx <= 0 || dx >= STRIDE - 1 || dz <= 0 || dz >= STRIDE - 1);
                for (int dy = -2; dy <= ROOM_HEIGHT + 2; dy++) {
                    BlockPos p = new BlockPos(x0 + dx, fy + dy, z0 + dz);
                    if (dy <= 0) {
                        if (dy == 0 && !isOuterRim) {
                            out.setBase(p, pickFloorBlock(pal, type, dx, dz, rng));
                        } else {
                            out.setBase(p, pal.stone);
                        }
                    } else if (dy >= ROOM_HEIGHT) {
                        // Vaulted coffered ceiling in central 5x5 (dx,dz in 3..7) reaches ROOM_HEIGHT+1
                        boolean inCoffer = (dx >= 3 && dx <= 7 && dz >= 3 && dz <= 7);
                        if (dy == ROOM_HEIGHT && inCoffer) {
                            out.setBase(p, Blocks.AIR.defaultBlockState());
                        } else if (dy == ROOM_HEIGHT && !isOuterRim) {
                            out.setBase(p, pal.bricks);
                        } else {
                            out.setBase(p, pal.stone);
                        }
                    } else if (isOuterRim) {
                        out.setBase(p, (dy == 1 || dy == ROOM_HEIGHT - 1) ? pal.bricks : (type == DungeonType.BARRIER && rng.nextFloat() < 0.22f ? pal.mossy : pal.stone));
                    } else {
                        out.setBase(p, Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }

        // Corner pilasters & vaulted ceiling border beams inside 9x9 interior
        if (buildCornerPilasters) {
            int[] corners = {1, 9};
            for (int cx : corners) {
                for (int cz : corners) {
                    for (int dy = 1; dy < ROOM_HEIGHT; dy++) {
                        BlockPos p = new BlockPos(x0 + cx, fy + dy, z0 + cz);
                        out.setBase(p, (dy == 3) ? pal.lamp : pal.pillarY);
                    }
                }
            }
        }
        // Subtle glowing ceiling coffer frame + central chandelier
        for (int d = 3; d <= 7; d++) {
            out.setBase(new BlockPos(x0 + d, fy + ROOM_HEIGHT + 1, z0 + 3), pal.lamp);
            out.setBase(new BlockPos(x0 + d, fy + ROOM_HEIGHT + 1, z0 + 7), pal.lamp);
            out.setBase(new BlockPos(x0 + 3, fy + ROOM_HEIGHT + 1, z0 + d), pal.lamp);
            out.setBase(new BlockPos(x0 + 7, fy + ROOM_HEIGHT + 1, z0 + d), pal.lamp);
        }
        if (cell.type != DungeonLayoutGenerator.RoomType.ENTRANCE && cell.type != DungeonLayoutGenerator.RoomType.FLOOR_EXIT) {
            out.setDetail(new BlockPos(x0 + 5, fy + ROOM_HEIGHT, z0 + 5), Blocks.CHAIN.defaultBlockState());
            out.setDetail(new BlockPos(x0 + 5, fy + ROOM_HEIGHT - 1, z0 + 5), Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
        }

    }

    private static void decorateCellWallNiches(CompiledDungeon out, Palette pal,
                                               int x0, int fy, int z0, DungeonLayoutGenerator.Cell cell) {
        // Recessed wall sconces/niches along closed inner walls (dx=1/9 or dz=1/9)
        if (!cell.openNorth) {
            decorateWallNiche(out, pal, x0 + 5, fy, z0, Direction.SOUTH);
        }
        if (!cell.openSouth) {
            decorateWallNiche(out, pal, x0 + 5, fy, z0 + 10, Direction.NORTH);
        }
        if (!cell.openWest) {
            decorateWallNiche(out, pal, x0, fy, z0 + 5, Direction.EAST);
        }
        if (!cell.openEast) {
            decorateWallNiche(out, pal, x0 + 10, fy, z0 + 5, Direction.WEST);
        }
    }

    private static BlockState pickFloorBlock(Palette pal, DungeonType type, int dx, int dz, RandomSource rng) {
        boolean border = (dx == 2 || dx == 8 || dz == 2 || dz == 8);
        boolean centerCross = (dx == 5 || dz == 5);
        if (border) return pal.bricks;
        if (centerCross) return pal.floorTile;
        if (type == DungeonType.BARRIER && rng.nextFloat() < 0.14f) return pal.mossy;
        return pal.floorTile;
    }

    private static void decorateWallNiche(CompiledDungeon out, Palette pal, int wx, int fy, int wz, Direction intoRoom) {
        // Flush glowing sconce column on inner wall face — keeps the 2-block wall 100% solid and corridors/stairwells unobstructed
        out.setBase(new BlockPos(wx, fy + 2, wz), pal.bricks);
        out.setBase(new BlockPos(wx, fy + 3, wz), pal.lamp);
        out.setBase(new BlockPos(wx, fy + 4, wz), pal.bricks);
    }

    private static void buildDoorwayEW(CompiledDungeon out, Palette pal, int wallX, int fy, int z0, boolean sealed, List<BlockPos> gatesOut) {
        for (int wx = wallX; wx <= wallX + 1; wx++) {
            for (int dz = 4; dz <= 6; dz++) {
                for (int dy = 1; dy <= 4; dy++) {
                    BlockPos p = new BlockPos(wx, fy + dy, z0 + dz);
                    if (dy == 4 && (dz == 4 || dz == 6)) {
                        out.setBase(p, pal.bricks); // Arch corbel
                    } else if (sealed && wx == wallX) {
                        out.setBase(p, Blocks.AIR.defaultBlockState());
                        out.setDetail(p, pal.gateClosed);
                        gatesOut.add(p.immutable());
                    } else {
                        out.setBase(p, Blocks.AIR.defaultBlockState());
                    }
                }
                out.setBase(new BlockPos(wx, fy, z0 + dz), pal.floorTile);
            }
            // Door jamb pillars
            for (int dy = 1; dy <= 4; dy++) {
                out.setBase(new BlockPos(wx, fy + dy, z0 + 3), dy == 3 ? pal.lamp : pal.pillarY);
                out.setBase(new BlockPos(wx, fy + dy, z0 + 7), dy == 3 ? pal.lamp : pal.pillarY);
            }
        }
    }

    private static void buildDoorwayNS(CompiledDungeon out, Palette pal, int x0, int fy, int wallZ, boolean sealed, List<BlockPos> gatesOut) {
        for (int wz = wallZ; wz <= wallZ + 1; wz++) {
            for (int dx = 4; dx <= 6; dx++) {
                for (int dy = 1; dy <= 4; dy++) {
                    BlockPos p = new BlockPos(x0 + dx, fy + dy, wz);
                    if (dy == 4 && (dx == 4 || dx == 6)) {
                        out.setBase(p, pal.bricks);
                    } else if (sealed && wz == wallZ) {
                        out.setBase(p, Blocks.AIR.defaultBlockState());
                        out.setDetail(p, pal.gateClosed);
                        gatesOut.add(p.immutable());
                    } else {
                        out.setBase(p, Blocks.AIR.defaultBlockState());
                    }
                }
                out.setBase(new BlockPos(x0 + dx, fy, wz), pal.floorTile);
            }
            for (int dy = 1; dy <= 4; dy++) {
                out.setBase(new BlockPos(x0 + 3, fy + dy, wz), dy == 3 ? pal.lamp : pal.pillarY);
                out.setBase(new BlockPos(x0 + 7, fy + dy, wz), dy == 3 ? pal.lamp : pal.pillarY);
            }
        }
    }

    private static void decorateCellInterior(CompiledDungeon out, Palette pal, DungeonType type, String themeKey,
                                           ResourceLocation dimLoc, DungeonLayoutGenerator.FloorPlan fp,
                                           List<DungeonLayoutGenerator.FloorPlan> allFloors,
                                           int x0, int fy, int z0, DungeonLayoutGenerator.Cell cell,
                                           RandomSource rng, List<BlockPos> exitPortalsOut,
                                           @Nullable BlockPos surfaceReturnPos, ResourceLocation originDim) {
        int cx = x0 + 5;
        int cz = z0 + 5;

        // Under-glass floor illumination accent around center
        if (cell.type == DungeonLayoutGenerator.RoomType.PILLARED_HALL || cell.type == DungeonLayoutGenerator.RoomType.SPECIAL_CHAMBER) {
            for (int[] off : new int[][]{{3, 3}, {7, 3}, {3, 7}, {7, 7}}) {
                for (int dy = 1; dy < ROOM_HEIGHT; dy++) {
                    out.setBase(new BlockPos(x0 + off[0], fy + dy, z0 + off[1]), dy == 3 ? pal.lamp : pal.pillarY);
                }
            }
            if (type == DungeonType.BARRIER && cell.type == DungeonLayoutGenerator.RoomType.SPECIAL_CHAMBER) {
                // Recessed glowing water channels around central bridge
                for (int d = 3; d <= 7; d++) {
                    if (d == 5) continue;
                    out.setBase(new BlockPos(x0 + d, fy - 1, z0 + 4), pal.lamp);
                    out.setBase(new BlockPos(x0 + d, fy, z0 + 4), Blocks.WATER.defaultBlockState());
                    out.setBase(new BlockPos(x0 + d, fy - 1, z0 + 6), pal.lamp);
                    out.setBase(new BlockPos(x0 + d, fy, z0 + 6), Blocks.WATER.defaultBlockState());
                }
            } else {
                // Glowing stained glass floor center inlay
                for (int dx = 4; dx <= 6; dx++) {
                    for (int dz = 4; dz <= 6; dz++) {
                        if (dx == 5 && dz == 5) continue;
                        out.setBase(new BlockPos(x0 + dx, fy - 1, z0 + dz), pal.lamp);
                        out.setBase(new BlockPos(x0 + dx, fy, z0 + dz), pal.glass);
                    }
                }
            }
        }

        // Room-specific features
        switch (cell.type) {
            case ENTRANCE -> {
                if (type == DungeonType.TELEPORTATION && fp.floorNumber == 1) {
                    // 3x3 Return Magic Circle linked back to surface ruins!
                    BlockPos rcPos = new BlockPos(cx, fy + 1, cz);
                    out.setReturnCirclePos(rcPos);
                    out.addReturnCircle(new CompiledDungeon.ReturnCircleSpec(
                            rcPos, surfaceReturnPos, surfaceReturnPos != null ? originDim : null));
                } else if (type == DungeonType.TELEPORTATION && fp.floorNumber > 1) {
                    // Optional return pad back to previous floor's exit landing
                    DungeonLayoutGenerator.FloorPlan prev = allFloors.get(fp.floorNumber - 2);
                    int prevExitCenterX = (cx - fp.entranceX * STRIDE) + prev.exitX * STRIDE;
                    int prevExitCenterZ = (cz - fp.entranceZ * STRIDE) + prev.exitZ * STRIDE;
                    BlockPos prevPad = new BlockPos(cx - 2, fy + 1, cz);
                    BlockPos prevSafeLanding = new BlockPos(prevExitCenterX + 2, prev.floorY + 1, prevExitCenterZ);
                    out.setDetail(prevPad, pal.portalActive);
                    out.addPortal(new CompiledDungeon.PortalSpec(prevPad, "prev_floor", prevSafeLanding, dimLoc, 1));
                }
            }
            case SEAL_CHAMBER -> {
                // Raised ritual dais in center (seal pedestal placed at end of buildFloorGeometry)
                for (int dx = 4; dx <= 6; dx++) {
                    for (int dz = 4; dz <= 6; dz++) {
                        out.setBase(new BlockPos(x0 + dx, fy + 1, z0 + dz), (dx == 5 && dz == 5) ? pal.bricks : pal.floorTile);
                    }
                }
                // Spawn marker offset 2 blocks toward room entry so guardians appear when entering chamber
                BlockPos markerPos = new BlockPos(cx, fy + 1, cz - 2);
                if (cell.openSouth && !cell.openNorth) markerPos = new BlockPos(cx, fy + 1, cz + 2);
                if (cell.openWest && !cell.openEast) markerPos = new BlockPos(cx - 2, fy + 1, cz);
                if (cell.openEast && !cell.openWest) markerPos = new BlockPos(cx + 2, fy + 1, cz);
                placeEncounterMarker(out, pal, themeKey, fp.floorNumber, markerPos, 3);
            }
            case FLOOR_EXIT -> {
                if (type == DungeonType.TELEPORTATION && fp.floorNumber < 3) {
                    DungeonLayoutGenerator.FloorPlan next = allFloors.get(fp.floorNumber);
                    int originBaseX = x0 - cell.gx * STRIDE;
                    int originBaseZ = z0 - cell.gz * STRIDE;
                    BlockPos nextLanding = new BlockPos(originBaseX + next.entranceX * STRIDE + 5, next.floorY + 1, originBaseZ + next.entranceZ * STRIDE + 5);
                    BlockPos padPos = new BlockPos(cx, fy + 1, cz);
                    out.setDetail(padPos, pal.portalDormant);
                    out.addPortal(new CompiledDungeon.PortalSpec(padPos, "next_floor", nextLanding, dimLoc, 0));
                    exitPortalsOut.add(padPos.immutable());
                } else if (fp.floorNumber == 3) {
                    // Vaulted Antechamber leading south into the Boss Arena! Carve south archway!
                    for (int wz = z0 + 10; wz <= z0 + 11; wz++) {
                        for (int dx = 4; dx <= 6; dx++) {
                            for (int dy = 1; dy <= 5; dy++) {
                                BlockPos p = new BlockPos(x0 + dx, fy + dy, wz);
                                if (dy == 5 && (dx == 4 || dx == 6)) {
                                    out.setBase(p, pal.bricks);
                                } else {
                                    out.setBase(p, Blocks.AIR.defaultBlockState());
                                }
                            }
                            out.setBase(new BlockPos(x0 + dx, fy, wz), pal.floorTile);
                        }
                        for (int dy = 1; dy <= 5; dy++) {
                            out.setBase(new BlockPos(x0 + 3, fy + dy, wz), dy == 3 ? pal.lamp : pal.pillarY);
                            out.setBase(new BlockPos(x0 + 7, fy + dy, wz), dy == 3 ? pal.lamp : pal.pillarY);
                        }
                    }
                    // Preparation chest on side alcove of antechamber
                    ResourceLocation lootId = ResourceLocation.fromNamespaceAndPath("mushokucraft", "chests/" + themeKey + "_floor_3");
                    BlockPos prepChest = new BlockPos(x0 + 2, fy + 1, cz);
                    out.addChest(new CompiledDungeon.ChestSpec(prepChest, Direction.EAST, lootId));
                }
            }
            case TREASURE_ALCOVE -> {
                BlockPos altar = new BlockPos(cx, fy + 1, cz);
                out.setBase(altar, pal.bricks);
                ResourceLocation lootId = ResourceLocation.fromNamespaceAndPath("mushokucraft", "chests/" + themeKey + "_floor_" + fp.floorNumber);
                out.addChest(new CompiledDungeon.ChestSpec(altar.above(), Direction.SOUTH, lootId));
                if (cell.hasMarker) {
                    placeEncounterMarker(out, pal, themeKey, fp.floorNumber, new BlockPos(cx, fy + 1, cz - 2), 2);
                }
            }
            case TELEPORT_ISLAND -> {
                // Disconnected astral island in Teleportation Labyrinth with stained-glass viewing windows, chest, guard & return pad
                for (int dx = 3; dx <= 7; dx++) {
                    out.setBase(new BlockPos(x0 + dx, fy + 2, z0), pal.glass);
                    out.setBase(new BlockPos(x0 + dx, fy + 3, z0), pal.glass);
                    out.setBase(new BlockPos(x0 + dx, fy + 2, z0 + 10), pal.glass);
                    out.setBase(new BlockPos(x0 + dx, fy + 3, z0 + 10), pal.glass);
                }
                ResourceLocation lootId = ResourceLocation.fromNamespaceAndPath("mushokucraft", "chests/" + themeKey + "_floor_" + (fp.floorNumber + 1));
                out.setBase(new BlockPos(cx + 2, fy + 1, cz), pal.bricks);
                out.addChest(new CompiledDungeon.ChestSpec(new BlockPos(cx + 2, fy + 2, cz), Direction.WEST, lootId));
                placeEncounterMarker(out, pal, themeKey, fp.floorNumber, new BlockPos(cx, fy + 1, cz), 3);

                // Paired return portal back to islandSource (offset 1 block from pad to avoid immediate re-trigger)
                int originBaseX = x0 - cell.gx * STRIDE;
                int originBaseZ = z0 - cell.gz * STRIDE;
                BlockPos srcPadTarget = new BlockPos(originBaseX + fp.islandSourceX * STRIDE + 5 + 1, fy + 1, originBaseZ + fp.islandSourceZ * STRIDE + 5);
                BlockPos islandPad = new BlockPos(cx - 2, fy + 1, cz);
                out.setDetail(islandPad, pal.portalActive);
                out.addPortal(new CompiledDungeon.PortalSpec(islandPad, "intra_floor", srcPadTarget, dimLoc, 2));
            }
            default -> {
                if (cell.hasMarker) {
                    int mobCount = MushokuConfig.DUNGEON_MARKER_MIN_MOBS.get()
                            + (fp.floorNumber >= 2 ? rng.nextInt(Math.max(1, MushokuConfig.DUNGEON_MARKER_MAX_MOBS.get() - MushokuConfig.DUNGEON_MARKER_MIN_MOBS.get() + 1)) : 0);
                    placeEncounterMarker(out, pal, themeKey, fp.floorNumber, new BlockPos(cx, fy + 1, cz), mobCount);
                }
            }
        }

        // Place intra-floor portal pad if this cell is the source to TELEPORT_ISLAND
        if (fp.islandSourceX == cell.gx && fp.islandSourceZ == cell.gz && fp.islandDestX >= 0
                && cell.type != DungeonLayoutGenerator.RoomType.TELEPORT_ISLAND) {
            int originBaseX = x0 - cell.gx * STRIDE;
            int originBaseZ = z0 - cell.gz * STRIDE;
            BlockPos destPad = new BlockPos(originBaseX + fp.islandDestX * STRIDE + 5 - 1, fy + 1, originBaseZ + fp.islandDestZ * STRIDE + 5);
            BlockPos srcPad = new BlockPos(cx + 2, fy + 1, cz);
            out.setDetail(srcPad, pal.portalActive);
            out.addPortal(new CompiledDungeon.PortalSpec(srcPad, "intra_floor", destPad, dimLoc, 2));
        }

        // Decorative corner accents (amethyst spikes in Teleport, chains/copper in Barrier)
        if (type == DungeonType.TELEPORTATION && (cell.type == DungeonLayoutGenerator.RoomType.PILLARED_HALL || cell.type == DungeonLayoutGenerator.RoomType.SPECIAL_CHAMBER)) {
            out.setBase(new BlockPos(x0 + 2, fy + 1, z0 + 2), pal.accent);
            out.setDetail(new BlockPos(x0 + 2, fy + 2, z0 + 2), Blocks.AMETHYST_CLUSTER.defaultBlockState());
            out.setBase(new BlockPos(x0 + 8, fy + 1, z0 + 8), pal.accent);
            out.setDetail(new BlockPos(x0 + 8, fy + 2, z0 + 8), Blocks.AMETHYST_CLUSTER.defaultBlockState());
        }
    }

    private static void placeEncounterMarker(CompiledDungeon out, Palette pal, String themeKey, int floorNum, BlockPos pos, int count) {
        out.setDetail(pos, pal.marker);
        String encounterId = themeKey + "_f" + floorNum;
        out.addMarker(new CompiledDungeon.MarkerSpec(pos, themeKey, encounterId, List.of(), count, false, null));
    }

    private static void buildBossArenaAndVault(CompiledDungeon out, Palette pal, DungeonType type, String themeKey,
                                               DungeonLayoutGenerator.FloorPlan f3, int originX, int originZ,
                                               int arenaCenterX, int arenaMinZ, List<BlockPos> f3Gates,
                                               @Nullable BlockPos surfaceReturnPos, ResourceLocation originDim) {
        int fy = f3.floorY;
        int arenaMaxZ = arenaMinZ + 26; // 27x27 total outer box -> interior radius 12
        int arenaCenterZ = arenaMinZ + 13;
        int domeHeight = 12;

        // 1. Build 27x27 Boss Arena with vaulted octagonal dome & 2-layer unbreakable ceiling/floor
        for (int dx = -13; dx <= 13; dx++) {
            for (int dz = -13; dz <= 13; dz++) {
                int wx = arenaCenterX + dx;
                int wz = arenaCenterZ + dz;
                double dist = Math.sqrt(dx * dx + dz * dz);
                boolean isShell = (Math.abs(dx) >= 12 || Math.abs(dz) >= 12 || dist >= 12.2);
                int ceilingHeight = (int) Math.max(7, Math.round(domeHeight - (dist * dist) / 38.0));

                for (int dy = -3; dy <= domeHeight + 3; dy++) {
                    BlockPos p = new BlockPos(wx, fy + dy, wz);
                    if (dy <= 0) {
                        if (dy == 0 && !isShell) {
                            boolean ring = Math.abs(dist - 8.5) < 0.7 || Math.abs(dx) == 0 || Math.abs(dz) == 0;
                            out.setBase(p, ring ? pal.bricks : pal.floorTile);
                        } else {
                            out.setBase(p, pal.stone);
                        }
                    } else if (dy >= ceilingHeight) {
                        if (dy == ceilingHeight && !isShell) {
                            out.setBase(p, (Math.abs(dx) <= 2 && Math.abs(dz) <= 2) ? pal.lamp : pal.bricks);
                        } else {
                            out.setBase(p, pal.stone);
                        }
                    } else if (isShell) {
                        out.setBase(p, (dy % 3 == 0) ? pal.bricks : pal.stone);
                    } else {
                        out.setBase(p, Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }

        // Carve north entry corridor connecting Floor 3 exit cell into Arena
        for (int wz = arenaMinZ; wz <= arenaMinZ + 3; wz++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = 1; dy <= 5; dy++) {
                    BlockPos p = new BlockPos(arenaCenterX + dx, fy + dy, wz);
                    if (dy == 5 && Math.abs(dx) == 1) {
                        out.setBase(p, pal.bricks);
                    } else {
                        out.setBase(p, Blocks.AIR.defaultBlockState());
                    }
                }
                out.setBase(new BlockPos(arenaCenterX + dx, fy, wz), pal.floorTile);
            }
        }

        // 2. 8 Towering Arena Pillars in an octagon + arched ribs + glowing runic bands
        int[][] octPillars = {
                {-6, -6}, {6, -6}, {-6, 6}, {6, 6},
                {-9, 0}, {9, 0}, {0, -9}, {0, 9}
        };
        for (int[] off : octPillars) {
            for (int dy = 1; dy <= 10; dy++) {
                BlockPos p = new BlockPos(arenaCenterX + off[0], fy + dy, arenaCenterZ + off[1]);
                out.setBase(p, (dy == 3 || dy == 7) ? pal.lamp : pal.pillarY);
            }
        }

        // Central raised ritual Boss Dais (5x5) + Central Boss Spawn Marker
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                boolean edge = Math.abs(dx) == 2 || Math.abs(dz) == 2;
                out.setBase(new BlockPos(arenaCenterX + dx, fy + 1, arenaCenterZ + dz), edge ? pal.bricks : pal.floorTile);
            }
        }
        BlockPos bossMarkerPos = new BlockPos(arenaCenterX, fy + 2, arenaCenterZ);
        out.setBossMarkerPos(bossMarkerPos);
        out.setDetail(bossMarkerPos, pal.marker);
        out.addMarker(new CompiledDungeon.MarkerSpec(
                bossMarkerPos,
                themeKey + "_boss",
                themeKey + "_boss",
                List.of(),
                1,
                true,
                bossMarkerPos
        ));

        // 3. Boss Treasure Vault (11x9) directly south of Arena, blocked by sealed 3x3 Barrier Gate!
        int vaultMinZ = arenaMaxZ;
        int vaultCenterZ = vaultMinZ + 5;
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = 0; dz <= 10; dz++) {
                int wx = arenaCenterX + dx;
                int wz = vaultMinZ + dz;
                boolean wall = (Math.abs(dx) >= 4 || dz == 0 || dz >= 9);
                for (int dy = -2; dy <= 7; dy++) {
                    BlockPos p = new BlockPos(wx, fy + dy, wz);
                    if (dy <= 0) {
                        out.setBase(p, (dy == 0 && !wall) ? pal.floorTile : pal.stone);
                    } else if (dy >= 6) {
                        out.setBase(p, (dy == 6 && !wall) ? pal.lamp : pal.stone);
                    } else if (wall) {
                        out.setBase(p, (dy == 2 && Math.abs(dx) <= 3) ? pal.bricks : pal.stone);
                    } else {
                        out.setBase(p, Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }

        // Vault doorway (z = vaultMinZ - 1 .. vaultMinZ + 1) sealed by 3x3 Barrier Gates
        List<BlockPos> vaultGates = new ArrayList<>();
        for (int wz = vaultMinZ - 1; wz <= vaultMinZ + 1; wz++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = 1; dy <= 4; dy++) {
                    BlockPos p = new BlockPos(arenaCenterX + dx, fy + dy, wz);
                    if (dy == 4) {
                        out.setBase(p, pal.bricks);
                    } else if (wz == vaultMinZ) {
                        out.setBase(p, Blocks.AIR.defaultBlockState());
                        out.setDetail(p, pal.gateClosed);
                        vaultGates.add(p.immutable());
                    } else {
                        out.setBase(p, Blocks.AIR.defaultBlockState());
                    }
                }
                out.setBase(new BlockPos(arenaCenterX + dx, fy, wz), pal.floorTile);
            }
        }

        // Boss Watch Seal Pedestal right next to Vault Doorway inside Arena (auto-opens when boss dies!)
        BlockPos watchSealPos = new BlockPos(arenaCenterX - 3, fy + 1, vaultMinZ - 2);
        out.setDetail(watchSealPos, pal.sealDormant);

        // Inside Vault: 2 Boss Chests + Surface Return Portal
        ResourceLocation bossLoot = ResourceLocation.fromNamespaceAndPath("mushokucraft", "chests/" + themeKey + "_boss_chest");
        out.setBase(new BlockPos(arenaCenterX - 2, fy + 1, vaultCenterZ + 1), pal.bricks);
        out.addChest(new CompiledDungeon.ChestSpec(new BlockPos(arenaCenterX - 2, fy + 2, vaultCenterZ + 1), Direction.NORTH, bossLoot));
        out.setBase(new BlockPos(arenaCenterX + 2, fy + 1, vaultCenterZ + 1), pal.bricks);
        out.addChest(new CompiledDungeon.ChestSpec(new BlockPos(arenaCenterX + 2, fy + 2, vaultCenterZ + 1), Direction.NORTH, bossLoot));

        BlockPos returnPortalPos = new BlockPos(arenaCenterX, fy + 1, vaultCenterZ + 2);
        out.setDetail(returnPortalPos, pal.portalDormant);
        out.addPortal(new CompiledDungeon.PortalSpec(
                returnPortalPos,
                "return_surface",
                surfaceReturnPos,
                originDim,
                3
        ));

        out.addSeal(new CompiledDungeon.SealSpec(
                watchSealPos,
                "boss_watch",
                3,
                bossMarkerPos,
                vaultGates,
                List.of(returnPortalPos)
        ));
    }

    private static int getSpiralOffsetForCell(DungeonLayoutGenerator.Cell cell) {
        // Align step 0 (top landing) flush with the room's entry doorway!
        if (cell.openNorth) return 2;
        if (cell.openEast) return 8;
        if (cell.openSouth) return 14;
        return 20;
    }

    private static Direction getSpiralAscentDirection(int sliceIndex) {
        if (sliceIndex <= 5) return Direction.WEST;
        if (sliceIndex <= 11) return Direction.NORTH;
        if (sliceIndex <= 17) return Direction.EAST;
        return Direction.SOUTH;
    }

    private static boolean isCornerSlice(int sliceIndex) {
        return sliceIndex == 5 || sliceIndex == 11 || sliceIndex == 17 || sliceIndex == 23;
    }

    /**
     * Builds an enclosed unbreakable spiral staircase connecting two vertically stacked Barrier Labyrinth floors.
     */
    private static void buildBarrierStairwell(CompiledDungeon out, Palette pal, int cellX0, int cellZ0, int topY, int bottomY, int startOffset, boolean isSurfaceTop) {
        int drop = topY - bottomY;
        if (drop <= 0) return;

        int wallMaxY = isSurfaceTop ? topY : (topY - 1);
        int coreMaxY = isSurfaceTop ? topY : (topY + ROOM_HEIGHT - 1);
        int loopMaxY = Math.max(wallMaxY, Math.max(coreMaxY, topY));

        // Encase shaft shell with 2-block-thick walls strictly between bottom room ceiling and top room floor so doorways on both floors stay open
        for (int y = bottomY + 1; y <= loopMaxY; y++) {
            for (int dx = -1; dx <= STRIDE; dx++) {
                for (int dz = -1; dz <= STRIDE; dz++) {
                    boolean isWall = (dx <= 0 || dx >= STRIDE - 1 || dz <= 0 || dz >= STRIDE - 1);
                    boolean isCore = (dx >= 4 && dx <= 6 && dz >= 4 && dz <= 6);
                    BlockPos p = new BlockPos(cellX0 + dx, y, cellZ0 + dz);
                    if (isWall) {
                        if (y >= bottomY + ROOM_HEIGHT && y <= wallMaxY) {
                            out.setBase(p, pal.stone);
                        }
                    } else if (isCore) {
                        if (y <= coreMaxY) {
                            if (isSurfaceTop && y == coreMaxY && dx == 5 && dz == 5) {
                                out.setBase(p, pal.lamp);
                            } else {
                                out.setBase(p, (y % 4 == 0 && (dx == 5 || dz == 5)) ? pal.lamp : pal.pillarY);
                            }
                        }
                    } else if (y <= topY) {
                        out.setBase(p, Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }

        // Top entry landing flush with the doorway (slice startOffset - 1)
        int landingIdx = (startOffset + SPIRAL_SLICES.length - 1) % SPIRAL_SLICES.length;
        int[] landingSlice = SPIRAL_SLICES[landingIdx];
        for (int dx = landingSlice[0]; dx <= landingSlice[1]; dx++) {
            for (int dz = landingSlice[2]; dz <= landingSlice[3]; dz++) {
                out.setBase(new BlockPos(cellX0 + dx, topY, cellZ0 + dz), pal.floorTile);
                for (int h = 1; h <= 4; h++) {
                    if (topY + h < topY + ROOM_HEIGHT) {
                        out.setBase(new BlockPos(cellX0 + dx, topY + h, cellZ0 + dz), Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }

        // Spiral steps descending from topY (step 0) down to bottomY + 1 (step drop - 1)
        for (int step = 0; step < drop; step++) {
            int sy = topY - step;
            int sliceIdx = (step + startOffset) % SPIRAL_SLICES.length;
            int[] slice = SPIRAL_SLICES[sliceIdx];
            BlockState stepState = isCornerSlice(sliceIdx)
                    ? pal.bricks
                    : pal.stairs.setValue(StairBlock.FACING, getSpiralAscentDirection(sliceIdx));

            for (int dx = slice[0]; dx <= slice[1]; dx++) {
                for (int dz = slice[2]; dz <= slice[3]; dz++) {
                    out.setBase(new BlockPos(cellX0 + dx, sy, cellZ0 + dz), stepState);
                    for (int h = 1; h <= 4; h++) {
                        if (sy + h < topY + ROOM_HEIGHT) {
                            out.setBase(new BlockPos(cellX0 + dx, sy + h, cellZ0 + dz), Blocks.AIR.defaultBlockState());
                        }
                    }
                }
            }
        }
    }

    /**
     * Builds the Overworld natural cave grotto mouth and deep spiral descent shaft down into Floor 1 of Barrier Labyrinth.
     */
    private static void buildBarrierSurfaceCaveAndShaft(CompiledDungeon out, Palette pal, int shaftX, int shaftZ,
                                                        int f1Y, int surfaceY, RandomSource rng) {
        // 1. Spiral shaft from surfaceY - 1 down to f1Y (cave mouth enters from South -> startOffset 14)
        buildBarrierStairwell(out, pal, shaftX, shaftZ, surfaceY - 1, f1Y, 14, true);

        // 2. Solid, grounded surface cave grotto above (shaftX+5, surfaceY, shaftZ+5) opening south (+Z)
        int cx = shaftX + 5;
        int cz = shaftZ + 5;
        for (int dx = -7; dx <= 7; dx++) {
            for (int dz = -7; dz <= 9; dz++) {
                double dist = Math.sqrt(dx * dx + Math.min(0, dz) * Math.min(0, dz));
                boolean inRect = (dz >= 1 && dz <= 7 && Math.abs(dx) <= 6);
                boolean inDome = (dz <= 0 && dist <= 7.0);
                boolean inApron = (dz >= 8 && Math.abs(dx) <= 4);
                if (!inRect && !inDome && !inApron) continue;

                boolean isInterior = (dz >= 1 && dz <= 7 && Math.abs(dx) <= 4) || (dz <= 0 && dist <= 4.3);
                boolean isShaftHole = (Math.abs(dx) <= 4 && dz >= -4 && dz <= 4);
                int caveRoof = surfaceY + 5 - (int) Math.round(Math.abs(dx) * 0.35);
                if (dz <= 0) {
                    caveRoof = Math.min(caveRoof, surfaceY + 5 - (int) Math.max(0, (dist - 2.0) * 0.45));
                }

                // Foundation & floor
                if (!isShaftHole) {
                    for (int dy = surfaceY - 3; dy <= surfaceY - 1; dy++) {
                        BlockPos p = new BlockPos(cx + dx, dy, cz + dz);
                        if (dy == surfaceY - 1 && isInterior) {
                            out.setBase(p, (rng.nextFloat() < 0.35f) ? pal.mossy : Blocks.MOSSY_COBBLESTONE.defaultBlockState());
                        } else {
                            out.setBase(p, (rng.nextFloat() < 0.35f) ? pal.mossy : pal.stone);
                        }
                    }
                    out.addColumnFill(new BlockPos(cx + dx, surfaceY - 4, cz + dz));
                }

                if (inApron) {
                    // Open entrance path in front of the cave mouth
                    for (int dy = surfaceY; dy <= caveRoof + 2; dy++) {
                        out.setBase(new BlockPos(cx + dx, dy, cz + dz), Blocks.AIR.defaultBlockState());
                    }
                    continue;
                }

                // Walls, interior air, and continuous vaulted roof (no floating gaps!)
                for (int dy = surfaceY; dy <= caveRoof + 2; dy++) {
                    BlockPos p = new BlockPos(cx + dx, dy, cz + dz);
                    if (dy < caveRoof) {
                        if (isInterior) {
                            out.setBase(p, Blocks.AIR.defaultBlockState());
                        } else {
                            boolean archBrick = (dz == 6 || dz == 7) && Math.abs(dx) == 5;
                            BlockState wallBlock = archBrick
                                    ? (rng.nextFloat() < 0.45f ? pal.mossy : pal.bricks)
                                    : (rng.nextFloat() < 0.35f ? Blocks.DEEPSLATE.defaultBlockState() : pal.stone);
                            out.setBase(p, wallBlock);
                        }
                    } else if (dy == caveRoof) {
                        if (dz == 7 && Math.abs(dx) <= 4) {
                            out.setBase(p, rng.nextFloat() < 0.4f ? pal.mossy : pal.bricks);
                        } else {
                            out.setBase(p, rng.nextFloat() < 0.4f ? pal.mossy : Blocks.DEEPSLATE.defaultBlockState());
                        }
                    } else if (dz <= 6 && (dz >= 1 ? Math.abs(dx) <= 5 : dist <= 6.2)) {
                        // Natural stone/moss cap seamlessly resting on the walls and vault
                        out.setBase(p, rng.nextFloat() < 0.35f ? Blocks.MOSS_BLOCK.defaultBlockState() : Blocks.STONE.defaultBlockState());
                    }
                }
            }
        }

        // Ruined gate pillars flanking the cave mouth (flush with the inner walls at dx = +-4)
        for (int side : new int[]{-4, 4}) {
            for (int h = 0; h <= 4; h++) {
                out.setBase(new BlockPos(cx + side, surfaceY + h, cz + 6), h == 2 ? pal.lamp : pal.pillarY);
            }
        }
        // Subtle ambient lantern hanging at the cave entrance
        out.setDetail(new BlockPos(cx, surfaceY + 4, cz + 6), Blocks.CHAIN.defaultBlockState());
        out.setDetail(new BlockPos(cx, surfaceY + 3, cz + 6), Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
    }
}
