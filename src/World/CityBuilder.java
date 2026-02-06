package World;

import java.util.Random;

public class CityBuilder {

    private final World world;
    private final Random rand;

    public CityBuilder(World world) {
        this.world = world;
        this.rand = new Random();
    }

    public void build() {
        System.out.println("=== Building City ===");

        // Step 1: Fill base terrain
        fillBase();

        // Step 2: Build hierarchical road network
        buildRoadNetwork();

        // Step 3: Identify and fill city blocks with buildings
        buildCityBlocks();

        // Step 4: Add urban details
        addCityDetails();

        // Step 5: Seal edges
        sealEdges();

        System.out.println("=== City Complete ===");
    }

    private void fillBase() {
        for (int y = 0; y < world.getHeight(); y++) {
            for (int x = 0; x < world.getWidth(); x++) {
                world.setTile(y, x, TileType.GRASS);
            }
        }
    }

    // ==================== ROAD NETWORK ====================

    private void buildRoadNetwork() {
        int h = world.getHeight();
        int w = world.getWidth();

        // 1. Core.Main highways (3-lane, cross-shaped)
        buildHorizontalRoad(h / 2, 3);
        buildVerticalRoad(w / 2, 3);

        // 2. Arterial roads (2-lane)
        buildHorizontalRoad(h / 4, 2);
        buildHorizontalRoad(3 * h / 4, 2);
        buildVerticalRoad(w / 4, 2);
        buildVerticalRoad(3 * w / 4, 2);

        // 3. Zone-specific street grids
        buildZoneStreets();
    }

    private void buildHorizontalRoad(int y, int width) {
        for (int x = 0; x < world.getWidth(); x++) {
            for (int dy = -width / 2; dy <= width / 2; dy++) {
                if (world.isInside(y + dy, x)) {
                    world.setTile(y + dy, x, TileType.ROAD);
                }
            }
        }
    }

    private void buildVerticalRoad(int x, int width) {
        for (int y = 0; y < world.getHeight(); y++) {
            for (int dx = -width / 2; dx <= width / 2; dx++) {
                if (world.isInside(y, x + dx)) {
                    world.setTile(y, x + dx, TileType.ROAD);
                }
            }
        }
    }

    private void buildZoneStreets() {
        int h = world.getHeight();
        int w = world.getWidth();

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if (world.getTile(y, x).getTileType() == TileType.ROAD) continue;

                ZoneType zone = world.getZone(y, x);
                if (zone == null) continue;

                switch (zone) {
                    case DOWNTOWN -> {
                        // Dense grid: 8x8 blocks
                        if (y % 8 == 0 || x % 8 == 0) {
                            world.setTile(y, x, TileType.ROAD);
                        }
                    }
                    case RESIDENTIAL -> {
                        // Medium grid: 12x12 blocks
                        if (y % 12 == 0 || x % 12 == 0) {
                            world.setTile(y, x, TileType.ROAD);
                        }
                    }
                    case INDUSTRIAL -> {
                        // Sparse grid: 16x16 blocks (large warehouses)
                        if (y % 16 == 0 || x % 16 == 0) {
                            world.setTile(y, x, TileType.ROAD);
                        }
                    }
                }
            }
        }
    }

    // ==================== CITY BLOCKS ====================

    private void buildCityBlocks() {
        System.out.println("Building city blocks...");

        int h = world.getHeight();
        int w = world.getWidth();

        // Scan for blocks (grass areas surrounded by roads)
        for (int y = 1; y < h - 1; y += 1) {
            for (int x = 1; x < w - 1; x += 1) {

                // Only process if this is grass and we haven't built here yet
                if (world.getTile(y, x).getTileType() != TileType.GRASS) continue;

                // Find the block boundaries
                Block block = findBlock(y, x);
                if (block == null || block.width < 4 || block.height < 4) continue;

                // Fill this block based on its zone
                fillBlock(block);
            }
        }
    }

    private Block findBlock(int startY, int startX) {
        // Find the rectangular block of grass starting at this point
        int y1 = startY;
        int x1 = startX;

        // Find right edge
        int x2 = x1;
        while (x2 < world.getWidth() && world.getTile(y1, x2).getTileType() == TileType.GRASS) {
            x2++;
        }

        // Find bottom edge
        int y2 = y1;
        while (y2 < world.getHeight() && world.getTile(y2, x1).getTileType() == TileType.GRASS) {
            y2++;
        }

        // Verify it's actually a rectangle
        for (int y = y1; y < y2; y++) {
            for (int x = x1; x < x2; x++) {
                if (!world.isInside(y, x) || world.getTile(y, x).getTileType() != TileType.GRASS) {
                    return null; // Not a valid block
                }
            }
        }

        return new Block(y1, x1, y2 - y1, x2 - x1, world.getZone(startY, startX));
    }

    private void fillBlock(Block block) {
        ZoneType zone = block.zone;
        if (zone == null) return;

        switch (zone) {
            case DOWNTOWN -> fillDowntownBlock(block);
            case RESIDENTIAL -> fillResidentialBlock(block);
            case INDUSTRIAL -> fillIndustrialBlock(block);
        }
    }

    private void fillDowntownBlock(Block block) {
        // Downtown: Large buildings that fill most of the block
        int margin = 1; // Small setback from road

        if (block.width < 5 || block.height < 5) return;

        // 70% chance of a building
        if (rand.nextDouble() < 0.7) {
            int buildY = block.y + margin;
            int buildX = block.x + margin;
            int buildH = block.height - 2 * margin;
            int buildW = block.width - 2 * margin;

            buildBuilding(buildY, buildX, buildH, buildW, false);
        }
    }

    private void fillResidentialBlock(Block block) {
        // Residential: 2-4 smaller houses per block with yards
        if (block.width < 6 || block.height < 6) return;

        // Calculate how many houses can fit
        int housesPerRow = Math.max(1, (block.width - 2) / 5);
        int housesPerCol = Math.max(1, (block.height - 2) / 5);

        for (int row = 0; row < housesPerCol; row++) {
            for (int col = 0; col < housesPerRow; col++) {
                if (rand.nextDouble() < 0.6) { // 60% occupancy
                    int houseY = block.y + 2 + row * 5;
                    int houseX = block.x + 2 + col * 5;

                    // Small house: 3x3 or 4x4
                    int size = 3 + rand.nextInt(2);

                    if (canBuildAt(houseY, houseX, size, size)) {
                        buildBuilding(houseY, houseX, size, size, true);
                    }
                }
            }
        }
    }

    private void fillIndustrialBlock(Block block) {
        // Industrial: 1 large warehouse per block
        int margin = 2;

        if (block.width < 8 || block.height < 8) return;

        if (rand.nextDouble() < 0.8) {
            int buildY = block.y + margin;
            int buildX = block.x + margin;
            int buildH = Math.min(block.height - 2 * margin, 10);
            int buildW = Math.min(block.width - 2 * margin, 12);

            buildBuilding(buildY, buildX, buildH, buildW, false);
        }
    }

    // ==================== BUILDING CONSTRUCTION ====================

    private void buildBuilding(int y, int x, int h, int w, boolean isHome) {
        if (!canBuildAt(y, x, h, w)) return;

        for (int dy = 0; dy < h; dy++) {
            for (int dx = 0; dx < w; dx++) {
                int py = y + dy;
                int px = x + dx;

                // Outer walls
                if (dy == 0 || dy == h - 1 || dx == 0 || dx == w - 1) {
                    world.setTile(py, px, TileType.WALL);
                }
                // Interior
                else {
                    if (isHome) {
                        world.setTile(py, px, TileType.BUILDING);
                    } else {
                        // Commercial/Industrial: pattern for rooftop detail
                        if (dy % 2 == 0 && dx % 2 == 0) {
                            world.setTile(py, px, TileType.GROUND);
                        } else {
                            world.setTile(py, px, TileType.BUILDING);
                        }
                    }
                }
            }
        }

        // Add entrance facing nearest road
        addEntrance(y, x, h, w);
    }

    private boolean canBuildAt(int y, int x, int h, int w) {
        // Check bounds
        if (!world.isInside(y, x) || !world.isInside(y + h - 1, x + w - 1)) {
            return false;
        }

        // Check if area is clear (all grass)
        for (int dy = 0; dy < h; dy++) {
            for (int dx = 0; dx < w; dx++) {
                TileType tile = world.getTile(y + dy, x + dx).getTileType();
                if (tile != TileType.GRASS) {
                    return false;
                }
            }
        }

        return true;
    }

    private void addEntrance(int y, int x, int h, int w) {
        // Place door on the side closest to a road
        int midY = y + h / 2;
        int midX = x + w / 2;

        // Check left
        if (x > 0 && isRoad(midY, x - 1)) {
            world.setTile(midY, x, TileType.GROUND);
            return;
        }
        // Check right
        if (x + w < world.getWidth() && isRoad(midY, x + w)) {
            world.setTile(midY, x + w - 1, TileType.GROUND);
            return;
        }
        // Check top
        if (y > 0 && isRoad(y - 1, midX)) {
            world.setTile(y, midX, TileType.GROUND);
            return;
        }
        // Check bottom
        if (y + h < world.getHeight() && isRoad(y + h, midX)) {
            world.setTile(y + h - 1, midX, TileType.GROUND);
            return;
        }

        // Fallback: left side
        world.setTile(midY, x, TileType.GROUND);
    }

    private boolean isRoad(int y, int x) {
        return world.isInside(y, x) && world.getTile(y, x).getTileType() == TileType.ROAD;
    }

    // ==================== URBAN DETAILS ====================

    private void addCityDetails() {
        addParks();
        addParkingLots();
        addTrees();
    }

    private void addParks() {
        // Parks only in residential zones, in empty blocks
        for (int y = 2; y < world.getHeight() - 6; y += 8) {
            for (int x = 2; x < world.getWidth() - 6; x += 8) {
                if (world.getZone(y, x) == ZoneType.RESIDENTIAL && rand.nextDouble() < 0.15) {
                    tryBuildPark(y, x, 5, 5);
                }
            }
        }
    }

    private void tryBuildPark(int y, int x, int h, int w) {
        if (!canBuildAt(y, x, h, w)) return;

        for (int dy = 0; dy < h; dy++) {
            for (int dx = 0; dx < w; dx++) {
                // Mix of trees and grass
                if (rand.nextDouble() < 0.4) {
                    world.setTile(y + dy, x + dx, TileType.TREE);
                }
            }
        }
    }

    private void addParkingLots() {
        // Add parking around downtown buildings
        for (int y = 1; y < world.getHeight() - 1; y++) {
            for (int x = 1; x < world.getWidth() - 1; x++) {
                if (world.getZone(y, x) == ZoneType.DOWNTOWN
                        && world.getTile(y, x).getTileType() == TileType.GRASS
                        && isNextToBuilding(y, x)
                        && rand.nextDouble() < 0.4) {
                    world.setTile(y, x, TileType.GROUND);
                }
            }
        }
    }

    private boolean isNextToBuilding(int y, int x) {
        int[] dy = {-1, 1, 0, 0};
        int[] dx = {0, 0, -1, 1};
        for (int i = 0; i < 4; i++) {
            if (world.isInside(y + dy[i], x + dx[i])
                    && world.getTile(y + dy[i], x + dx[i]).getTileType() == TileType.WALL) {
                return true;
            }
        }
        return false;
    }

    private void addTrees() {
        for (int y = 1; y < world.getHeight() - 1; y++) {
            for (int x = 1; x < world.getWidth() - 1; x++) {
                if (world.getTile(y, x).getTileType() == TileType.GRASS) {
                    ZoneType zone = world.getZone(y, x);
                    double prob = (zone == ZoneType.RESIDENTIAL) ? 0.08 : 0.02;
                    if (rand.nextDouble() < prob) {
                        world.setTile(y, x, TileType.TREE);
                    }
                }
            }
        }
    }

    private void sealEdges() {
        for (int x = 0; x < world.getWidth(); x++) {
            world.setTile(0, x, TileType.WALL);
            world.setTile(world.getHeight() - 1, x, TileType.WALL);
        }
        for (int y = 0; y < world.getHeight(); y++) {
            world.setTile(y, 0, TileType.WALL);
            world.setTile(y, world.getWidth() - 1, TileType.WALL);
        }
    }

    // ==================== HELPER CLASSES ====================

    private static class Block {
        int y, x, height, width;
        ZoneType zone;

        Block(int y, int x, int height, int width, ZoneType zone) {
            this.y = y;
            this.x = x;
            this.height = height;
            this.width = width;
            this.zone = zone;
        }
    }
}