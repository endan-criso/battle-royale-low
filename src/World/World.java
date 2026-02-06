package World;

import Agent.Agent;

import java.util.ArrayList;
import java.util.List;
import Agent.Gang;
import Core.Main;

public class World {

    private int width;
    private int height;

    private List<Agent> agents = new ArrayList<>();
    private List<Gang> gangs = new ArrayList<>();
    private Tile[][] tiles;
    private ZoneType[][] zones;

    private Main gui;

    public void setGui(Main gui){this.gui = gui;}

    public void setTileGUI(int row, int col, TileType tileType){
        if(!isInside(row, col)) return;

        //update the actual data
        tiles[row][col] = new Tile(tileType);

        // Tell the GUI to redraw this specific spot
        if (gui != null) {
            gui.triggerTileUpdate(row, col);
        }
    }


    public World(int height, int width){
        this.height = height;
        this.width = width;
        tiles = new Tile[height][width];
        zones = new ZoneType[height][width];

        buildTile();

    }



    public void setZone(int y, int x, ZoneType zone) {
        zones[y][x] = zone;
    }

    public ZoneType getZone(int y, int x) {
        return zones[y][x];
    }

    public void addGang(Gang gang) {
        gangs.add(gang);
    }

    public List<Gang> getGangs() {
        return gangs;
    }

    public void cleanDead(){
        agents.removeIf(agent -> !agent.isAlive());
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public void addAgent(Agent agent)
    {
        agents.add(agent);
    }

    public List<Agent> getAgent(){
        return agents;
    }

    private void buildTile(){
        for(int i = 0; i < height; i++)
        {
            for(int j = 0; j < width; j++)
            {
                tiles[i][j] = new Tile(TileType.GRASS);
            }
        }
    }

    public boolean isInside(int y, int x)
    {
        return x >= 0 && x < tiles[0].length &&  y >= 0 && y < tiles.length;
    }


    public Tile getTile(int y, int x) {
        return tiles[y][x];
    }

    public void setTile(int y, int x, TileType type) {
        if (!isInside(y, x)) return;
        tiles[y][x] = new Tile(type);
    }
}
