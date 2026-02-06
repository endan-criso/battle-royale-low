package World;

public class ZonePlanner {

    private final World world;

    public ZonePlanner(World world) {
        this.world = world;
    }

    /**
     *
     *
     * LAYOUT LOGIC:
     * - Downtown (center): High-density commercial core
     * - Residential (surrounding): Medium-density housing
     * - Industrial (periphery): Low-density warehouses/factories
     *
     * This mimics real cities where:
     * 1. The CBD (Central Business District) is in the center
     * 2. Residential areas surround the core
     * 3. Industrial zones are pushed to the edges (near highways/ports)
     */
    public void plan() {
        int h = world.getHeight();
        int w = world.getWidth();

        System.out.println("=== Planning City Zones ===");
        System.out.println("World size: " + h + "x" + w);

        // Step 1: Initialize everything as RESIDENTIAL (default/fallback)
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                world.setZone(y, x, ZoneType.RESIDENTIAL);
            }
        }

        // Step 2: Carve out DOWNTOWN in the center (1/3 of map size)
        int downtownY1 = h / 3;
        int downtownY2 = 2 * h / 3;
        int downtownX1 = w / 3;
        int downtownX2 = 2 * w / 3;

        fillZone(downtownY1, downtownX1, downtownY2, downtownX2, ZoneType.DOWNTOWN);
        System.out.println("Downtown zone: (" + downtownY1 + "," + downtownX1 + ") to (" + downtownY2 + "," + downtownX2 + ")");

        // Step 3: Industrial zone on bottom edge (factories/warehouses)
        int industrialY1 = 2 * h / 3;
        fillZone(industrialY1, 0, h, w, ZoneType.INDUSTRIAL);
        System.out.println("Industrial zone: Bottom third of map");

        // The rest remains RESIDENTIAL (top third + sides of middle third)
        System.out.println("Residential zone: Remaining areas");
        System.out.println("=== Zone Planning Complete ===");
    }

    private void fillZone(int y1, int x1, int y2, int x2, ZoneType type) {
        for (int y = y1; y < y2 && y < world.getHeight(); y++) {
            for (int x = x1; x < x2 && x < world.getWidth(); x++) {
                world.setZone(y, x, type);
            }
        }
    }
}