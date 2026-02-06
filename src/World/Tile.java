package World;

import Logs.Logger;

import java.util.UUID;

public class Tile {

    private TileType tileType;
    private int health;
    private UUID id;

    public Tile(TileType tileType) {
        this.tileType = tileType;
        this.id = UUID.randomUUID();
    }

    public TileType getTileType() {
        return tileType;
    }

    public void setTileType(TileType tileType) {
        this.tileType = tileType;

        switch (tileType)
        {
            case TREE -> health = 30;
            case BUILDING -> health = 100;
            case WALL -> health = 60;
            default -> health = 0;
        }
    }

    public boolean isWalkable()
    {
        return tileType == TileType.GROUND || tileType == TileType.RUBBLE || tileType == TileType.GRASS || tileType == TileType.ROAD;
    }

    public boolean isDestructable(){
        return tileType == TileType.WALL || tileType == TileType.BUILDING || tileType == TileType.TREE;
    }

    public int getHealth() {
        return health;
    }

    public void damage(int amount)
    {
        if(!isDestructable()) return;

        health -= amount;
        Logger.get().warn("Tile " + id + " (" + tileType +  ") took " + amount + " damage. HP=" + health);


        if(health <= 0)
        {
            breakTile();
        }
    }

    public void breakTile(){

        Logger.get().info("Tile " + id + " (" + tileType + ") destroyed -> RUBBLE");
        tileType = TileType.RUBBLE;
        health = 0;
    }

    public int defensePoint(){
        switch (tileType){
            case TREE -> {
                return  8;
            }
            case WALL -> {
                return 20;
            }
            case RUBBLE -> {
                return 1;
            }
            case BUILDING -> {
                return 10;
            }
            default -> {
                return 0;
            }
        }
    }

    public double getMovementCost() {
        switch (tileType) {
            case RUBBLE: return 1.5; // harder to move
            default: return 1.0;
        }
    }

}
