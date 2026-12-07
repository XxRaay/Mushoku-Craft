package com.mushokucraft.dungeon.gen;

import com.mushokucraft.dungeon.DungeonType;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class DungeonLayoutGenerator {
    public enum RoomType {
        UNUSED,
        ENTRANCE,
        CORRIDOR,
        PILLARED_HALL,
        TREASURE_ALCOVE,
        SPECIAL_CHAMBER,
        TELEPORT_ISLAND,
        SEAL_CHAMBER,
        FLOOR_EXIT
    }

    public static class Cell {
        public final int gx;
        public final int gz;
        public RoomType type = RoomType.UNUSED;
        public boolean openNorth = false;
        public boolean openSouth = false;
        public boolean openEast = false;
        public boolean openWest = false;
        public int distance = -1;
        public boolean hasMarker = false;
        public boolean hasChest = false;
        public int portalLinkPair = -1; // >= 0 for linked intra-floor teleport island

        public Cell(int gx, int gz) {
            this.gx = gx;
            this.gz = gz;
        }

        public int degree() {
            int d = 0;
            if (openNorth) d++;
            if (openSouth) d++;
            if (openEast) d++;
            if (openWest) d++;
            return d;
        }

        public boolean isOpen(Direction dir) {
            return switch (dir) {
                case NORTH -> openNorth;
                case SOUTH -> openSouth;
                case EAST -> openEast;
                case WEST -> openWest;
                default -> false;
            };
        }

        public void setOpen(Direction dir, boolean val) {
            switch (dir) {
                case NORTH -> openNorth = val;
                case SOUTH -> openSouth = val;
                case EAST -> openEast = val;
                case WEST -> openWest = val;
                default -> {}
            }
        }
    }

    public static class FloorPlan {
        public final int floorNumber; // 1, 2, 3
        public final int cols;
        public final int rows;
        public final int floorY;
        public final Cell[][] cells;
        public final int entranceX;
        public final int entranceZ;
        public final int exitX;
        public final int exitZ;
        public final int sealX;
        public final int sealZ;
        public int islandSourceX = -1;
        public int islandSourceZ = -1;
        public int islandDestX = -1;
        public int islandDestZ = -1;

        public FloorPlan(int floorNumber, int cols, int rows, int floorY, Cell[][] cells,
                         int entranceX, int entranceZ, int exitX, int exitZ, int sealX, int sealZ) {
            this.floorNumber = floorNumber;
            this.cols = cols;
            this.rows = rows;
            this.floorY = floorY;
            this.cells = cells;
            this.entranceX = entranceX;
            this.entranceZ = entranceZ;
            this.exitX = exitX;
            this.exitZ = exitZ;
            this.sealX = sealX;
            this.sealZ = sealZ;
        }
    }

    public static List<FloorPlan> generate3Floors(DungeonType type, long seed, int f1Y, int f2Y, int f3Y) {
        RandomSource rng = RandomSource.create(seed);
        List<FloorPlan> floors = new ArrayList<>(3);

        // Floor 1: 5x5 grid starting at (0, 0)
        FloorPlan f1 = generateFloor(type, 1, 5, 5, f1Y, 0, 0, false, rng.nextLong());
        floors.add(f1);

        // Floor 2: 6x6 grid starting right under Floor 1's exit cell!
        int f2StartX = Math.min(5, Math.max(0, f1.exitX));
        int f2StartZ = Math.min(5, Math.max(0, f1.exitZ));
        FloorPlan f2 = generateFloor(type, 2, 6, 6, f2Y, f2StartX, f2StartZ, false, rng.nextLong());
        floors.add(f2);

        // Floor 3: 5x5 grid starting aligned with Floor 2's exit (clamped into 5x5) and exiting at (2, 4) -> Boss Arena!
        int f3StartX = Math.min(4, Math.max(0, f2.exitX));
        int f3StartZ = Math.min(3, Math.max(0, f2.exitZ));
        FloorPlan f3 = generateFloor(type, 3, 5, 5, f3Y, f3StartX, f3StartZ, true, rng.nextLong());
        floors.add(f3);

        return floors;
    }

    private static FloorPlan generateFloor(DungeonType type, int floorNum, int cols, int rows, int floorY,
                                           int startX, int startZ, boolean forceSouthCenterExit, long seed) {
        RandomSource rng = RandomSource.create(seed);
        Cell[][] grid = new Cell[cols][rows];
        for (int x = 0; x < cols; x++) {
            for (int z = 0; z < rows; z++) {
                grid[x][z] = new Cell(x, z);
            }
        }

        int targetCells = (cols == 5) ? 16 : 24;
        if (forceSouthCenterExit) {
            targetCells = 15;
        }

        // 1. Randomized DFS tree starting from entrance
        List<Cell> visitedList = new ArrayList<>();
        List<Cell> stack = new ArrayList<>();
        Cell startCell = grid[startX][startZ];
        startCell.distance = 0;
        visitedList.add(startCell);
        stack.add(startCell);

        int forcedExitX = cols / 2;
        int forcedExitZ = rows - 1;

        while (!stack.isEmpty() && visitedList.size() < targetCells) {
            Cell cur = stack.get(stack.size() - 1);
            List<Direction> dirs = new ArrayList<>(List.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST));
            Collections.shuffle(dirs, new java.util.Random(rng.nextLong()));

            boolean moved = false;
            for (Direction d : dirs) {
                int nx = cur.gx + d.getStepX();
                int nz = cur.gz + d.getStepZ();
                if (nx < 0 || nx >= cols || nz < 0 || nz >= rows) continue;
                Cell neighbor = grid[nx][nz];
                if (neighbor.distance >= 0) continue;

                // Keep forced South-Center exit reserved as a leaf attached late on Floor 3
                if (forceSouthCenterExit && nx == forcedExitX && nz == forcedExitZ) continue;

                cur.setOpen(d, true);
                neighbor.setOpen(d.getOpposite(), true);
                neighbor.distance = cur.distance + 1;
                visitedList.add(neighbor);
                stack.add(neighbor);
                moved = true;
                break;
            }
            if (!moved) {
                stack.remove(stack.size() - 1);
            }
        }

        // Ensure Floor 3 connects forcedExit (cols/2, rows-1) as a single-degree leaf without connecting directly to startCell
        Cell exitCell;
        if (forceSouthCenterExit) {
            exitCell = grid[forcedExitX][forcedExitZ];
            if (exitCell.distance < 0) {
                connectLeafToForcedExit(grid, cols, rows, startCell, exitCell);
            }
            // Recompute BFS distances cleanly from startCell
            recomputeDistances(grid, cols, rows, startX, startZ);
        } else {
            recomputeDistances(grid, cols, rows, startX, startZ);
            // Pick farthest leaf (or farthest cell) as FLOOR_EXIT.
            // On Floor 2 (6x6), keep exit within 0..4 x 0..3 (and avoid (2,3) directly next to Floor 3 exit) so Floor 3 (5x5) aligns directly underneath!
            exitCell = visitedList.stream()
                    .filter(c -> c != startCell)
                    .filter(c -> floorNum != 2 || (c.gx <= 4 && c.gz <= 3 && !(c.gx == 2 && c.gz == 3)))
                    .filter(c -> c.degree() == 1)
                    .max(Comparator.comparingInt(c -> c.distance))
                    .orElse(null);

            if (exitCell == null && floorNum == 2) {
                // Carve a dedicated leaf in 0..4 x 0..3 (avoiding (2,3)) if all DFS leaves fell outside the aligned region
                outer:
                for (int pass = 0; pass < 2 && exitCell == null; pass++) {
                    for (int x = 4; x >= 0 && exitCell == null; x--) {
                        for (int z = 3; z >= 0 && exitCell == null; z--) {
                            Cell cand = grid[x][z];
                            if (cand.distance >= 0 || (pass == 0 && x == 2 && z == 3)) continue;
                            for (Direction d : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST}) {
                                int nx = x + d.getStepX();
                                int nz = z + d.getStepZ();
                                if (nx < 0 || nx >= cols || nz < 0 || nz >= rows) continue;
                                Cell nb = grid[nx][nz];
                                if (nb.distance >= 0 && nb != startCell) {
                                    nb.setOpen(d.getOpposite(), true);
                                    cand.setOpen(d, true);
                                    cand.distance = nb.distance + 1;
                                    visitedList.add(cand);
                                    exitCell = cand;
                                    break outer;
                                }
                            }
                        }
                    }
                }
            }

            if (exitCell == null) {
                exitCell = visitedList.stream()
                        .filter(c -> c != startCell)
                        .filter(c -> floorNum != 2 || (c.gx <= 4 && c.gz <= 3))
                        .max(Comparator.comparingInt((Cell c) -> c.degree() == 1 ? 100 : 0)
                                .thenComparingInt(c -> (floorNum == 2 && !(c.gx == 2 && c.gz == 3)) ? 50 : 0)
                                .thenComparingInt(c -> c.distance))
                        .orElse(visitedList.stream()
                                .filter(c -> c != startCell)
                                .max(Comparator.comparingInt(c -> c.distance))
                                .orElse(visitedList.get(visitedList.size() - 1)));
            }
        }

        // Collect all active visited cells
        List<Cell> activeCells = new ArrayList<>();
        for (int x = 0; x < cols; x++) {
            for (int z = 0; z < rows; z++) {
                if (grid[x][z].distance >= 0) {
                    activeCells.add(grid[x][z]);
                }
            }
        }

        // Pick SEAL_CHAMBER from a distant branch OTHER than exitCell and startCell
        // Since exitCell has degree 1 (or is isolated exit on Floor 3), removing exitCell leaves all other active cells reachable!
        final Cell finalExitCell = exitCell;
        Cell sealCell = activeCells.stream()
                .filter(c -> c != startCell && c != finalExitCell && !isBehindCell(grid, cols, rows, startCell, c, finalExitCell))
                .max(Comparator.comparingInt((Cell c) -> c.degree() == 1 ? 40 : 0)
                        .thenComparingInt(c -> c.distance))
                .orElseGet(() -> activeCells.stream()
                        .filter(c -> c != startCell && c != finalExitCell)
                        .max(Comparator.comparingInt(c -> c.distance))
                        .orElse(activeCells.get(Math.min(1, activeCells.size() - 1))));

        // Add 15% controlled loops between interior non-exit, non-seal cells for rich labyrinth navigation
        for (Cell c : activeCells) {
            if (c == exitCell || c == sealCell || c == startCell) continue;
            for (Direction d : new Direction[]{Direction.EAST, Direction.SOUTH}) {
                if (c.isOpen(d)) continue;
                int nx = c.gx + d.getStepX();
                int nz = c.gz + d.getStepZ();
                if (nx < 0 || nx >= cols || nz < 0 || nz >= rows) continue;
                Cell nb = grid[nx][nz];
                if (nb.distance < 0 || nb == exitCell || nb == sealCell || nb == startCell) continue;
                if (rng.nextFloat() < 0.18f) {
                    c.setOpen(d, true);
                    nb.setOpen(d.getOpposite(), true);
                }
            }
        }

        // Assign room types
        startCell.type = RoomType.ENTRANCE;
        exitCell.type = RoomType.FLOOR_EXIT;
        sealCell.type = RoomType.SEAL_CHAMBER;
        sealCell.hasMarker = true;

        int treasureBudget = (floorNum == 2) ? 3 : 2;
        int markerBudget = (floorNum == 1) ? 3 : (floorNum == 2 ? 4 : 3);
        int specialBudget = 1;

        List<Cell> candidates = new ArrayList<>();
        for (Cell c : activeCells) {
            if (c == startCell || c == exitCell || c == sealCell) continue;
            candidates.add(c);
        }
        Collections.shuffle(candidates, new java.util.Random(rng.nextLong()));

        // Treasure alcoves (prefer dead-ends)
        candidates.sort(Comparator.comparingInt((Cell c) -> c.degree() == 1 ? 0 : 1).thenComparingInt(c -> -c.distance));
        for (Cell c : candidates) {
            if (treasureBudget <= 0) break;
            if (c.type == RoomType.UNUSED) {
                c.type = RoomType.TREASURE_ALCOVE;
                c.hasChest = true;
                if (markerBudget > 0 && rng.nextFloat() < 0.5f) {
                    c.hasMarker = true;
                    markerBudget--;
                }
                treasureBudget--;
            }
        }

        // Special themed chambers
        Collections.shuffle(candidates, new java.util.Random(rng.nextLong()));
        for (Cell c : candidates) {
            if (specialBudget <= 0) break;
            if (c.type == RoomType.UNUSED) {
                c.type = RoomType.SPECIAL_CHAMBER;
                c.hasMarker = true;
                markerBudget = Math.max(0, markerBudget - 1);
                specialBudget--;
            }
        }

        // Pillared combat halls & Corridors
        for (Cell c : candidates) {
            if (c.type != RoomType.UNUSED) continue;
            if (c.degree() >= 3 || (markerBudget > 0 && c.distance >= 2 && rng.nextFloat() < 0.45f)) {
                c.type = RoomType.PILLARED_HALL;
                if (markerBudget > 0) {
                    c.hasMarker = true;
                    markerBudget--;
                }
            } else {
                c.type = RoomType.CORRIDOR;
                if (markerBudget > 0 && c.distance >= 2 && rng.nextFloat() < 0.25f) {
                    c.hasMarker = true;
                    markerBudget--;
                }
            }
        }

        FloorPlan plan = new FloorPlan(
                floorNum, cols, rows, floorY, grid,
                startCell.gx, startCell.gz,
                exitCell.gx, exitCell.gz,
                sealCell.gx, sealCell.gz
        );

        // For Teleportation Labyrinth Floors 1 & 2, allocate 1 isolated astral island pocket linked by intra-floor portal
        if (type == DungeonType.TELEPORTATION && floorNum <= 2) {
            Cell unusedCorner = findUnusedCell(grid, cols, rows);
            List<Cell> distantCandidates = activeCells.stream()
                    .filter(c -> c != startCell && c != finalExitCell && c != sealCell
                            && c.distance >= 2
                            && (c.type == RoomType.PILLARED_HALL || c.type == RoomType.CORRIDOR || c.type == RoomType.SPECIAL_CHAMBER))
                    .toList();
            List<Cell> fallbackCandidates = distantCandidates.isEmpty()
                    ? activeCells.stream()
                        .filter(c -> c != startCell && c != finalExitCell && c != sealCell
                                && (c.type == RoomType.PILLARED_HALL || c.type == RoomType.CORRIDOR || c.type == RoomType.SPECIAL_CHAMBER))
                        .toList()
                    : distantCandidates;
            Cell linkSource = !fallbackCandidates.isEmpty()
                    ? fallbackCandidates.get(rng.nextInt(fallbackCandidates.size()))
                    : activeCells.stream()
                        .filter(c -> c != startCell && c != finalExitCell && c != sealCell)
                        .findFirst()
                        .orElse(startCell);
            if (unusedCorner != null && linkSource != null) {
                unusedCorner.type = RoomType.TELEPORT_ISLAND;
                unusedCorner.distance = linkSource.distance + 1;
                unusedCorner.hasChest = true;
                unusedCorner.hasMarker = true;
                unusedCorner.portalLinkPair = 0;
                linkSource.portalLinkPair = 0;
                plan.islandSourceX = linkSource.gx;
                plan.islandSourceZ = linkSource.gz;
                plan.islandDestX = unusedCorner.gx;
                plan.islandDestZ = unusedCorner.gz;
            }
        }

        return plan;
    }

    private static Cell findUnusedCell(Cell[][] grid, int cols, int rows) {
        for (int x = cols - 1; x >= 0; x--) {
            for (int z = rows - 1; z >= 0; z--) {
                if (grid[x][z].type == RoomType.UNUSED && grid[x][z].distance < 0) {
                    return grid[x][z];
                }
            }
        }
        return null;
    }

    private static void connectLeafToForcedExit(Cell[][] grid, int cols, int rows, Cell startCell, Cell exitCell) {
        // Multi-source BFS from all visited cells != startCell through unvisited cells, avoiding startCell
        Cell[][] parent = new Cell[cols][rows];
        boolean[][] queued = new boolean[cols][rows];
        Queue<Cell> q = new LinkedList<>();

        List<Cell> visitedSources = new ArrayList<>();
        for (int x = 0; x < cols; x++) {
            for (int z = 0; z < rows; z++) {
                Cell c = grid[x][z];
                if (c.distance >= 0 && c != startCell && c != exitCell) {
                    visitedSources.add(c);
                }
            }
        }
        // Prefer furthest visited sources first so exit attaches deep in the maze, or shortest bridge through unvisited cells
        visitedSources.sort(Comparator.comparingInt((Cell c) -> Math.abs(c.gx - exitCell.gx) + Math.abs(c.gz - exitCell.gz))
                .thenComparingInt(c -> -c.distance));
        for (Cell src : visitedSources) {
            queued[src.gx][src.gz] = true;
            q.add(src);
        }

        boolean found = false;
        while (!q.isEmpty() && !found) {
            Cell cur = q.poll();
            for (Direction d : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST}) {
                int nx = cur.gx + d.getStepX();
                int nz = cur.gz + d.getStepZ();
                if (nx < 0 || nx >= cols || nz < 0 || nz >= rows) continue;
                if (queued[nx][nz]) continue;
                Cell nb = grid[nx][nz];
                if (nb == startCell) continue;
                if (nb.distance >= 0 && nb != exitCell) continue;
                queued[nx][nz] = true;
                parent[nx][nz] = cur;
                if (nb == exitCell) {
                    found = true;
                    break;
                }
                q.add(nb);
            }
        }

        if (found) {
            Cell step = exitCell;
            while (step != null && parent[step.gx][step.gz] != null) {
                Cell p = parent[step.gx][step.gz];
                openBetween(p, step);
                if (p.distance >= 0) break;
                step = p;
            }
            return;
        }

        Cell bestParent = findNearestVisited(grid, cols, rows, exitCell.gx, exitCell.gz);
        if (bestParent != null) {
            carveManhattanPath(grid, bestParent, exitCell);
        }
    }

    private static void openBetween(Cell a, Cell b) {
        int dx = b.gx - a.gx;
        int dz = b.gz - a.gz;
        for (Direction d : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST}) {
            if (d.getStepX() == dx && d.getStepZ() == dz) {
                a.setOpen(d, true);
                b.setOpen(d.getOpposite(), true);
                return;
            }
        }
    }

    private static Cell findNearestVisited(Cell[][] grid, int cols, int rows, int tx, int tz) {
        Cell best = null;
        int bestDist = Integer.MAX_VALUE;
        for (int x = 0; x < cols; x++) {
            for (int z = 0; z < rows; z++) {
                if (grid[x][z].distance >= 0 && !(x == tx && z == tz)) {
                    int d = Math.abs(x - tx) + Math.abs(z - tz);
                    if (d < bestDist) {
                        bestDist = d;
                        best = grid[x][z];
                    }
                }
            }
        }
        return best;
    }

    private static void carveManhattanPath(Cell[][] grid, Cell from, Cell to) {
        int x = from.gx;
        int z = from.gz;
        while (x != to.gx) {
            int nx = x + Integer.compare(to.gx, x);
            Direction d = nx > x ? Direction.EAST : Direction.WEST;
            grid[x][z].setOpen(d, true);
            grid[nx][z].setOpen(d.getOpposite(), true);
            x = nx;
        }
        while (z != to.gz) {
            int nz = z + Integer.compare(to.gz, z);
            Direction d = nz > z ? Direction.SOUTH : Direction.NORTH;
            grid[x][z].setOpen(d, true);
            grid[x][nz].setOpen(d.getOpposite(), true);
            z = nz;
        }
    }

    private static void recomputeDistances(Cell[][] grid, int cols, int rows, int sx, int sz) {
        for (int x = 0; x < cols; x++) {
            for (int z = 0; z < rows; z++) {
                grid[x][z].distance = -1;
            }
        }
        Queue<Cell> q = new LinkedList<>();
        grid[sx][sz].distance = 0;
        q.add(grid[sx][sz]);
        while (!q.isEmpty()) {
            Cell c = q.poll();
            for (Direction d : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST}) {
                if (!c.isOpen(d)) continue;
                int nx = c.gx + d.getStepX();
                int nz = c.gz + d.getStepZ();
                if (nx < 0 || nx >= cols || nz < 0 || nz >= rows) continue;
                Cell nb = grid[nx][nz];
                if (nb.distance < 0) {
                    nb.distance = c.distance + 1;
                    q.add(nb);
                }
            }
        }
    }

    /**
     * Checks if target cannot be reached from start without passing through forbidden cell.
     */
    private static boolean isBehindCell(Cell[][] grid, int cols, int rows, Cell start, Cell target, Cell forbidden) {
        boolean[][] seen = new boolean[cols][rows];
        Queue<Cell> q = new LinkedList<>();
        seen[start.gx][start.gz] = true;
        q.add(start);
        while (!q.isEmpty()) {
            Cell c = q.poll();
            if (c == target) return false;
            for (Direction d : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST}) {
                if (!c.isOpen(d)) continue;
                int nx = c.gx + d.getStepX();
                int nz = c.gz + d.getStepZ();
                if (nx < 0 || nx >= cols || nz < 0 || nz >= rows) continue;
                if (seen[nx][nz]) continue;
                Cell nb = grid[nx][nz];
                if (nb == forbidden) continue;
                seen[nx][nz] = true;
                q.add(nb);
            }
        }
        return true;
    }
}
