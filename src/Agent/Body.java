package Agent;

public class Body {
    int strength;
    int speed;
    int durability;
    int stamina;

    public Body(int strength, int speed, int durability, int stamina) {
        this.strength = strength;
        this.speed = speed;
        this.durability = durability;
        this.stamina = stamina;
    }

    public int getStrength() {
        return strength;
    }

    public void setStrength(int strength) {
        this.strength = strength;
    }

    public int getSpeed() {
        return speed;
    }

    public void setSpeed(int speed) {
        this.speed = speed;
    }

    public int getDurability() {
        return durability;
    }

    public void setDurability(int durability) {
        this.durability = durability;
    }

    public int getStamina() {
        return stamina;
    }

    public void setStamina(int stamina) {
        this.stamina = stamina;
    }

    public Body(){}
}
