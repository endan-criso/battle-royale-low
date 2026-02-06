    package Agent;

    import Logs.Logger;
    import Transport.Car;
    import Utils.SoundManager;
    import World.Tile;
    import World.TileType;
    import World.World;
    import World.LifeCycle;
    import javafx.scene.paint.Color;

    import java.util.UUID;

    /**
     * AGENT CLASS
     *
     * This agent represents a human in the simulation.
     * Humans can:
     * - Age over time
     * - Get sick
     * - Go home when tired
     * - Reproduce (make babies)
     * - Fight and gain power
     * - Feel fear of stronger agents
     */
    public class Agent {

        // ========== BASIC PROPERTIES ==========

        Body body = new Body();        // Physical stats (strength, speed, etc)
        Mind mind = new Mind();        // Mental stats (intelligence, etc)

        // Position in the world
        double x;                      // X coordinate
        double y;                      // Y coordinate

        // Movement
        double vx;                     // Velocity in X direction
        double vy;                     // Velocity in Y direction

        // Identity
        String name;                   // Agent's name
        UUID id;                       // Unique ID

        // Life stats
        boolean alive = true;          // Is this agent alive?
        int health;                    // Current health
        int maxHealth;                 // Maximum health
        double energy;
        double maxEnergy;
        int age;                       // Age in ticks (increases every tick)
        int ageInYears;                // Age in years (for display)
        char sex;
        LifeCycle stage;                // CHILD, TEEN, ADULT, OLD, DEAD

        //Vehicle
        private Car car;

        //visual effect
        public boolean justAttack = false;
        public double lastHitX;
        public double lastHitY;

        // ========== ANIMATION VARIABLES ==========

        // Direction constants
        public static final int DOWN = 0;
        public static final int LEFT = 1;
        public static final int RIGHT = 2;
        public static final int UP = 3;

        private int direction = DOWN;   // Current direction
        private int animFrame = 0;      // Current frame (0, 1, 2, 3)
        private int animTimer = 0;      // Timer to control animation speed
        private int animSpeed = 5;      // Lower = faster animation (ticks per frame)
        private boolean isMoving = false;

        //EMOTION && PERSONALITY
        Personality personality;
        Emotion emotion = Emotion.CALM;


        // Sleep system
        boolean sleeping;              // Is agent sleeping?
        int sleepTickRemaining;        // How many ticks left to sleep

        // Home system
        int homeX = -1;                // Home X position (-1 means no home)
        int homeY = -1;                // Home Y position
        boolean goingHome = false;     // Is agent trying to go home?

        // ========== NEW HUMAN FEATURES ==========

        // Disease system
        boolean sick = false;          // Is agent sick?
        String disease = "";           // Name of disease
        int sicknessDuration = 0;      // How long sick (in ticks)
        double diseaseChance = 0.001;  // 0.1% chance per tick to get sick

        // Reproduction system
        boolean canReproduce = false;  // Can this agent have babies?
        int reproductionCooldown = 0;  // Ticks before can reproduce again

        // Power & Combat
        int kills = 0;                 // How many agents this one killed
        double powerLevel = 1.0;       // Multiplier for damage (increases with kills)

        // Fear system
        boolean afraid = false;        // Is agent currently afraid?
        Agent fearTarget = null;       // Who are they afraid of?
        double fearThreshold = 1.5;    // Run from agents this much stronger

        // Combat stats
        double detectRange = 10.0;      // How far can see enemies
        double attackRange = 1.5;      // Attack range
        double throwRange = 3.0;       // Throw range
        int attackCooldown = 0;        // Ticks until can attack again
        int cooldownDuration = 10;     // Attack cooldown length

        // Throw physics
        boolean isBeingThrown = false; // Currently flying through air?
        int throwDuration = 0;         // Ticks left in throw
        double throwVelocityX = 0;     // Throw speed X
        double throwVelocityY = 0;     // Throw speed Y
        boolean isStunned = false;     // Stunned after crash?
        int stunDuration = 0;          // Ticks left stunned


        // level XP
        private int level = 1;
        private int xp = 0;

        // ========== GANG SYSTEM ==========

        private Gang gang = null;           // What gang am I in? (null = no gang)
        private boolean isLeader = false;   // Am I the leader of my gang?
        private Color gangColor = null;     // My gang's color (for visuals)

        // Gang formation
        private int gangFormationCooldown = 0;  // Time before can try to form gang again
        private double gangFormChance = 0.005;   // 0.5% chance per tick to try forming gang


        // ========== CONSTRUCTOR ==========

        /**
         * Create a new agent
         * @param health Starting health
         * @param maxHealth Maximum health
         * @param name Agent's name
         */
        public Agent(int health, int maxHealth, double maxEnergy, String name) {
            this.health = health;
            this.maxHealth = maxHealth;
            this.maxEnergy = maxEnergy;
            this.name = name;
            this.id = UUID.randomUUID();
            this.age = 0;
            this.ageInYears = 0;
            this.stage = LifeCycle.CHILD;
            this.energy = 100;

            assignPersonality();
        }

        // ========== GETTERS AND SETTERS ==========
        // (These let other classes access private data)

        public boolean isAlive() { return alive; }
        public Body getBody() { return body; }
        public void setBody(Body body) { this.body = body; }
        public Mind getMind() { return mind; }
        public void setMind(Mind mind) { this.mind = mind; }
        public double getX() { return x; }
        public void setX(double x) { this.x = x; }
        public double getY() { return y; }
        public void setY(double y) { this.y = y; }
        public int getHealth() { return health; }
        public void setHealth(int health) { this.health = health; }
        public double getEnergy() { return energy; }
        public void setEnergy(double energy) { this.energy = energy; }
        public int getAge() { return age; }
        public int getAgeInYears() { return ageInYears; }
        public void setAge(int age) { this.age = age; }
        public int getMaxHealth() { return maxHealth; }
        public void setMaxHealth(int maxHealth) { this.maxHealth = maxHealth; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public UUID getId() { return id; }
        public LifeCycle getStage() { return stage; }
        public void setStage(LifeCycle stage) { this.stage = stage; }
        public boolean isBeingThrown() { return isBeingThrown; }
        public boolean isStunned() { return isStunned; }
        public boolean isSleeping() { return sleeping; }
        public boolean isSick() { return sick; }
        public boolean isAfraid() { return afraid; }
        public int getKills() { return kills; }
        public double getPowerLevel() { return powerLevel; }
        public double getVx() { return vx; }
        public double getVy() { return vy; }
        public void setSex(char sex){this.sex = sex;}
        public char getSex(){return sex;}
        public int getDirection() { return direction; }
        public int getAnimFrame() { return animFrame; }
        public boolean isMoving() { return isMoving; }

        public void exitVehicle() {
            this.car = null;
        }

        public void enterVehicle(Car car) {
            this.car = car;
        }

        public boolean isDriving(){
            return car != null;
        }

        // Gang getters/setters
        public int getLevel() { return level; }
        public Gang getGang() { return gang; }
        public void setGang(Gang gang) {
            this.gang = gang;
            if (gang != null) {
                this.gangColor = gang.getGangColor();
            } else {
                this.gangColor = null;
            }
        }
        public boolean isLeader() { return isLeader; }
        public void setIsLeader(boolean isLeader) { this.isLeader = isLeader; }
        public Color getGangColor() { return gangColor; }


        public void setHomePosition(int x, int y) {
            this.homeX = x;
            this.homeY = y;
            Logger.get().info(name + " now has a home at (" + x + ", " + y + ")");
        }

        private void assignPersonality() {
            double r = Math.random();
            if (r < 0.25) personality = Personality.PACIFIST;
            else if (r < 0.45) personality = Personality.COWARD;
            else if (r < 0.75) personality = Personality.NEUTRAL;
            else if (r < 0.9) personality = Personality.AGGRESSIVE;
            else personality = Personality.BERSERKER;
        }

        private void updateEmotion(World world) {
            // DISEASE OVERRIDES EVERYTHING
            if (sick) {
                if (health < maxHealth * 0.3) {
                    emotion = Emotion.DESPERATE;
                } else {
                    emotion = Emotion.SICK;
                }
                return;
            }

            // EXTREME FATIGUE
            if (energy < 20) {
                emotion = Emotion.TIRED;
                return;
            }

            // FEAR OVERRIDES ANGER
            if (afraid) {
                emotion = Emotion.AFRAID;
                return;
            }

            // INJURED → ANGRY
            if (health < maxHealth * 0.4) {
                emotion = Emotion.ANGRY;
                return;
            }

            // DEFAULT
            emotion = Emotion.CALM;
        }



        // ========== MAIN GAME LOOP ==========

        /**
         * THIS IS CALLED EVERY GAME TICK
         * This is where the agent decides what to do
         */
        public void takeTurn(World world) {

            // Can't do anything if dead
            if (!alive) return;

            // STEP 1: Handle being thrown through the air
            if (isBeingThrown) {
                updateThrowPhysics(world);
                return;
            }

            // STEP 2: Handle being stunned
            if (isStunned) {
                updateStun();
                return;
            }

            // STEP 3: Handle sleeping
            if (sleeping) {
                agentSleep(world);  // Sleep and recover
                return;
            }

            //Age increases every tick
            increaseAge(world);

            // Check if we get sick
            checkForDisease(world);

            //If sick, lose health slowly
            if (sick) {
                sufferFromDisease();
            }

            //Update Emotion
            updateEmotion(world);

            //Decrease attack cooldown
            if (attackCooldown > 0) {
                attackCooldown--;
            }

            // Decrease gang formation cooldown
            if (gangFormationCooldown > 0) {
                gangFormationCooldown--;
            }

            //Check if energy is low - need to go home!
            if (energy < 20 && !goingHome) {
                startGoingHome();
            }

            // If going home, walk to home
            if (goingHome) {
                walkToHome(world);
                return;
            }

            // ========== GANG BEHAVIOR ==========

            // NEW: Try to form a gang if we don't have one
            if (gang == null && stage == LifeCycle.ADULT && gangFormationCooldown == 0) {
                tryFormGang(world);
            }

            // NEW: If I'm a gang member (not leader), follow my boss
            if (gang != null && !isLeader && energy > 30) {
                Agent leader = gang.getLeader();
                if (leader != null && leader.isAlive()) {
                    followLeader(leader);
                    updatePhysics(world);
                }
            }

            // Look for other agents nearby
            Agent nearbyAgent = findNearestTarget(world);  // Changed from findNearestAgent

            // Decide what to do based on nearby agents
            if (nearbyAgent != null && nearbyAgent.isAlive()) {

                // Check if we should be afraid
                checkFear(nearbyAgent);

                if (afraid) {
                    // RUN AWAY from scary agent!
                    runAwayFrom(nearbyAgent);
                    updatePhysics(world);
                }
                else {
                    // Try to fight
                    double distance = getDistanceTo(nearbyAgent);

                    if (distance <= attackRange && energy > 15 && attackCooldown == 0) {
                        // Close enough to attack!
                        if (Math.random() < 0.3) {
                            throwAgent(nearbyAgent, world);
                        } else {
                            meleeAttack(nearbyAgent);
                        }
                    }
                    else if (distance <= throwRange && energy > 20 && attackCooldown == 0) {
                        // Medium range - grab and throw
                        grabAndThrow(nearbyAgent, world);
                    }
                    else if (energy > 15) {
                        // Chase them
                        chase(nearbyAgent);
                        updatePhysics(world);
                    }
                    else{
                        runAwayFrom(nearbyAgent);
                        updatePhysics(world);
                        return;
                    }
                }
            }
            else {
                // No one nearby - just wander around
                updatePhysics(world);
            }

            // Check for reproduction opportunity
            if (canReproduce && reproductionCooldown == 0 && energy > 50) {
                tryToReproduce(world);
            }

            //  Decrease reproduction cooldown
            if (reproductionCooldown > 0) {
                reproductionCooldown--;
            }

            //If energy hits zero, go to sleep
            if (energy <= 0 && !sleeping) {
                energy = 0;
                startSleeping();
            }

            updateAnimationState();
        }

        // ========== GANG SYSTEM METHODS ==========

        /**
         * Try to form a gang with nearby agents
         *
         * REQUIREMENTS TO FORM A GANG:
         * 1. I must be an adult
         * 2. I must NOT already be in a gang
         * 3. I must find at least 1 other adult who also has no gang
         * 4. Random chance (0.5% per tick)
         */
        private void tryFormGang(World world) {
            // Random chance check
            if (Math.random() > gangFormChance) return;

            // Look for nearby agents who could join my gang
            Agent potentialPartner = findPotentialGangMember(world);

            if (potentialPartner != null) {
                // FORM A GANG!
                formGang(world, potentialPartner);
                // Set cooldown so we don't spam gang creation
                gangFormationCooldown = 500;  // Wait 500 ticks before trying again
            }
        }

        /**
         * Find someone nearby who could join a gang
         * They must be:
         * - Alive and adult
         * - Not already in a gang
         * - Close enough (within 5 tiles)
         */
        private Agent findPotentialGangMember(World world) {
            for (Agent other : world.getAgent()) {
                // Skip myself
                if (other == this) continue;

                // Must be alive and adult
                if (!other.isAlive() || other.stage != LifeCycle.ADULT) continue;

                // Must not already be in a gang
                if (other.gang != null) continue;

                // Must be close enough
                double distance = getDistanceTo(other);
                if (distance < 5.0) {
                    return other;
                }
            }

            return null;  // No one found
        }

        /**
         * Actually create the gang with another agent
         */
        private void formGang(World world, Agent partner) {
            // Pick a random gang name
            String[] gangNames = {
                    "Street Kings", "Shadow Crew", "Iron Fists", "The Reapers",
                    "Blood Brothers", "The Syndicate", "Night Wolves", "The Vipers",
                    "Death Squad", "The Outlaws", "Dark Legion", "The Enforcers"
            };
            String gangName = gangNames[(int)(Math.random() * gangNames.length)];

            // Pick a random gang color
            Color[] gangColors = {
                    Color.RED, Color.BLUE, Color.GREEN, Color.PURPLE,
                    Color.ORANGE, Color.YELLOW, Color.PINK, Color.CYAN
            };
            Color gangColor = gangColors[(int)(Math.random() * gangColors.length)];

            // Create the gang with ME as the leader
            Gang newGang = new Gang(this, gangName, gangColor);
            world.addGang(newGang);

            // Add the partner as a member
            newGang.addMember(partner);

            Logger.get().warn("🔥 " + name + " formed a gang: " + gangName + " with " + partner.getName() + "!");
        }

        /**
         * Follow my gang leader
         * Stay close to the boss for protection!
         */

        private void followLeader(Agent leader) {
            double distance = getDistanceTo(leader);

            // If too far from leader (more than 8 tiles), move towards them
            if (distance > 8.0) {
                double dx = leader.x - this.x;
                double dy = leader.y - this.y;

                // Normalize direction
                dx /= distance;
                dy /= distance;

                double followForce = 0.25;
                vx += dx * followForce;
                vy += dy * followForce;
            }
            // If too close (less than 2 tiles), move away a bit
            else if (distance < 2.0 && distance > 0) {
                double dx = this.x - leader.x;
                double dy = this.y - leader.y;

                dx /= distance;
                dy /= distance;

                double spreadForce = 0.1;
                vx += dx * spreadForce;
                vy += dy * spreadForce;
            }
        }

        /**
         * SOCIAL RECOGNITION LOGIC:
         * - Ignore agents in MY gang (they're friends!)
         * - Target agents in OTHER gangs or no gang
         * - Prioritize enemies over neutrals
         */
        private Agent findNearestTarget(World world) {
            Agent closestEnemy = null;
            double closestDist = Double.MAX_VALUE;

            for (Agent other : world.getAgent()) {
                // Skip myself
                if (other == this) continue;

                // Skip if dead or child
                if (!other.isAlive() || other.stage == LifeCycle.CHILD) continue;

                // ===== GANG LOGIC =====
                // If I'm in a gang and they're in MY gang, SKIP them (they're allies!)
                if (gang != null && other.gang == gang) {
                    continue;
                }

                double distance = getDistanceTo(other);

                // Only consider if in detection range
                if (distance <= detectRange && distance < closestDist) {
                    closestEnemy = other;
                    closestDist = distance;
                }
            }

            return closestEnemy;
        }



        /**
         * Updates the animation frame and direction based on velocity
         */
        private void updateAnimationState() {
            // 1. Determine if moving (ignore very small movements)
            isMoving = (Math.abs(vx) > 0.1 || Math.abs(vy) > 0.1);

            // 2. Determine Direction
            if (isMoving) {
                if (Math.abs(vx) > Math.abs(vy)) {
                    // Moving horizontally
                    if (vx > 0) direction = RIGHT;
                    else direction = LEFT;
                } else {
                    // Moving vertically
                    if (vy > 0) direction = DOWN;
                    else direction = UP;
                }
            }

            // 3. Cycle Frames
            if (isMoving) {
                animTimer++;
                if (animTimer >= animSpeed) {
                    animTimer = 0;
                    animFrame++;
                    // Assuming a 4-frame walk cycle (0, 1, 2, 3)
                    if (animFrame > 3) {
                        animFrame = 0;
                    }
                }
            } else {
                // Reset to standing still frame when stopped
                animFrame = 0;
                animTimer = 0;
            }
        }

        // ========== AGING SYSTEM ==========

        /**
         * Increase age by 1 tick
         * Every 1000 ticks = 1 year
         */


        private void increaseAge(World world) {
            age++;  // Increase age by 1 tick

            // Calculate age in years (1000 ticks = 1 year)
            ageInYears = age / 1000;

            // Update life stage based on age
            if (stage == LifeCycle.DEAD) return;

            if (ageInYears < 5) {
                stage = LifeCycle.CHILD;
                canReproduce = false;  // Children can't have babies
            }
            else if (ageInYears < 18) {
                stage = LifeCycle.TEEN;
                canReproduce = false;  // Teens can't have babies yet
            }
            else if (ageInYears < 60) {
                stage = LifeCycle.ADULT;
                canReproduce = true;   // Adults can reproduce!
            }
            else if (ageInYears < 80) {
                stage = LifeCycle.OLD;
                canReproduce = false;  // Too old to have babies
            }
            else {
                // Die of old age at 80
                die("old age");
            }
        }

        // ========PROGRESS XP=========
        public void gainXP(int amount)
        {
            xp += amount;
            if(xp >= level * 10){
                levelUp();
            }
        }

        private void levelUp(){
            level++;
            maxHealth += 1;
            maxEnergy += 1;
            health = maxHealth;
            energy = maxEnergy;
            body.setStrength(body.getStrength() + 1);
            Logger.get().warn("⭐ " + name + " LEVELED UP to Level " + level + "!");
        }


        // ========== DISEASE SYSTEM ==========

        /**
         * Random chance to get sick each tick
         */
        private void checkForDisease(World world) {
            // If already sick, don't get sick again
            if (sick) return;

            // Random chance to get sick
            if (Math.random() < diseaseChance) {
                getSick();
            }
        }

        /**
         * Agent becomes sick with a random disease
         */
        private void getSick() {
            sick = true;

            // Pick a random disease
            String[] diseases = {"Cold", "Flu", "Fever", "Cough", "Infection"};
            disease = diseases[(int)(Math.random() * diseases.length)];

            // Disease lasts 500-1500 ticks
            sicknessDuration = 500 + (int)(Math.random() * 1000);

            Logger.get().warn(name + " got sick with " + disease + "!");
        }

        /**
         * Lose health while sick
         */
        private void sufferFromDisease() {
            sicknessDuration--;

            // Lose 1 health every 50 ticks while sick
            if (sicknessDuration % 50 == 0) {
                health--;
                Logger.get().info(name + " is suffering from " + disease + " (HP: " + health + ")");

                if (health <= 0) {
                    die("died from " + disease);
                }
            }

            // Recover when duration ends
            if (sicknessDuration <= 0) {
                recoverFromSickness();
            }
        }

        /**
         * Agent recovers from being sick
         */
        private void recoverFromSickness() {
            sick = false;
            disease = "";
            sicknessDuration = 0;
            Logger.get().info(name + " recovered from sickness!");
        }

        // ========== HOME SYSTEM ==========

        /**
         * Start going home when energy is low
         */
        private void startGoingHome() {
            // Check if agent has a home
            if (homeX == -1 || homeY == -1) {
                // No home yet - try to find one
                Logger.get().info(name + " has no home! Looking for a house...");
                goingHome = false;
                return;
            }

            goingHome = true;
            Logger.get().info(name + " is tired! Going home to (" + homeX + ", " + homeY + ")");
        }

        /**
         * Walk towards home
         */
        private void walkToHome(World world) {
            // Calculate direction to home
            double dx = homeX - x;
            double dy = homeY - y;
            double distance = Math.sqrt(dx * dx + dy * dy);

            // If we're at home, start sleeping
            if (distance < 1.0) {
                goingHome = false;
                startSleeping();
                Logger.get().info(name + " arrived home and is sleeping");
                return;
            }

            // Walk towards home
            dx /= distance;
            dy /= distance;

            double walkSpeed = 0.4;
            vx += dx * walkSpeed;
            vy += dy * walkSpeed;

            updatePhysics(world);
        }

        // ========== FEAR SYSTEM ==========

        /**
         * Check if we should be afraid of another agent
         */
        private void checkFear(Agent other) {
            // Compare power levels
            double theirPower = other.getPowerLevel();
            double myPower = this.powerLevel;

            // If they're much stronger, be afraid!
            if (theirPower > myPower * fearThreshold) {
                afraid = true;
                fearTarget = other;
            } else {
                afraid = false;
                fearTarget = null;
            }
        }

        /**
         * Run away from a scary agent
         */
        private void runAwayFrom(Agent scary) {
            double distance = getDistanceTo(scary);
            if (distance == 0) return;

            // Run in opposite direction
            double dx = this.x - scary.x;
            double dy = this.y - scary.y;

            dx /= distance;
            dy /= distance;

            double fleeSpeed = 0.5;  // Run faster when afraid!

            vx += dx * fleeSpeed;
            vy += dy * fleeSpeed;

            Logger.get().info(name + " is AFRAID of " + scary.getName() + " and running away!");
        }

        // ========== REPRODUCTION SYSTEM ==========

        /**
         * Try to find a mate and make a baby
         */
        private void tryToReproduce(World world) {
            // Look for a nearby adult agent
            for (Agent other : world.getAgent()) {
                // Skip if it's me
                if (other == this) continue;

                // Skip if they're dead or not adult
                if (!other.isAlive() || !other.canReproduce) continue;

                // Check if they're close enough
                double distance = getDistanceTo(other);
                if (distance < 2.0) {
                    // Make a baby!
                    createBaby(world, other);
                    return;
                }
            }
        }

        /**
         * Create a baby agent
         */
        private void createBaby(World world, Agent partner) {
            // Create new baby
            Agent baby = new Agent(50, 50, 100.0,"Baby_" + world.getAgent().size());

            // Baby spawns near parents
            baby.setX(this.x + (Math.random() - 0.5) * 2);
            baby.setY(this.y + (Math.random() - 0.5) * 2);

            // Baby inherits some stats from parents
            Body babyBody = new Body(50, 25, 25, 25);
            int parentAvgStrength = (this.body.getStrength() + partner.body.getStrength()) / 2;
            babyBody.setStrength(parentAvgStrength / 2);  // Half of average
            baby.setBody(babyBody);

            baby.setEnergy(50);
            baby.setAge(0);  // Baby is age 0
            baby.setStage(LifeCycle.CHILD);

            // Add baby to world
            world.addAgent(baby);

            // Set cooldown so we don't spam babies
            this.reproductionCooldown = 2000;  // Wait 2000 ticks (2 years)
            partner.reproductionCooldown = 2000;

            // Lose energy from reproduction
            this.energy -= 20;
            partner.energy -= 20;

            Logger.get().warn("🍼 " + this.name + " and " + partner.name + " had a baby: " + baby.name + "!");
        }

        // ========== COMBAT SYSTEM ==========

        /**
         * Punch another agent
         */
        private void meleeAttack(Agent target) {
            // Calculate damage
            int baseDamage = 10;
            int strengthBonus = body.getStrength() / 10;
            int powerBonus = (int)(powerLevel * 5);  // More powerful = more damage
            int damage = baseDamage + strengthBonus + powerBonus + (int)(Math.random() * 5);

            // Apply damage
            target.takeDamage(damage, this);

            // Knockback
            double dx = target.x - this.x;
            double dy = target.y - this.y;
            double dist = Math.sqrt(dx * dx + dy * dy);

            if (dist > 0) {
                target.vx += (dx / dist) * 0.5;
                target.vy += (dy / dist) * 0.5;
            }

            energy -= 8;
            SoundManager.punch1.play(0.5);
            attackCooldown = cooldownDuration;

            //visual effect
            justAttack = true;
            lastHitX = target.getX();
            lastHitY = target.getY();

            Logger.get().info(name + " punched " + target.getName() + " for " + damage + " damage!");
        }

        /**
         * Grab and throw an agent
         */
        private void grabAndThrow(Agent target, World world) {
            double distance = getDistanceTo(target);
            if (distance > throwRange) return;

            // Calculate throw direction
            double dx = target.x - this.x;
            double dy = target.y - this.y;
            double dist = Math.sqrt(dx * dx + dy * dy);
            if (dist == 0) return;

            dx /= dist;
            dy /= dist;

            // Throw force based on strength and power
            double throwForce = (2.0 + (body.getStrength() / 20.0)) * powerLevel;

            target.isBeingThrown = true;
            target.throwDuration = 15 + (int)(Math.random() * 10);
            target.throwVelocityX = dx * throwForce;
            target.throwVelocityY = dy * throwForce;
            target.vx = 0;
            target.vy = 0;

            energy -= 15;
            attackCooldown = cooldownDuration * 2;

            Logger.get().warn(name + " THREW " + target.getName() + "!");
        }

        private void throwAgent(Agent target, World world) {
            grabAndThrow(target, world);
        }

        /**
         * Update physics when flying through air
         */
        private void updateThrowPhysics(World world) {
            throwDuration--;

            double nextX = x + throwVelocityX;
            double nextY = y + throwVelocityY;

            int nextTileX = (int) Math.floor(nextX);
            int nextTileY = (int) Math.floor(nextY);

            // Check collision
            if (!world.isInside(nextTileY, nextTileX)) {
                takeDamage(20, null);
                crashLanding();
                return;
            }

            Tile tile = world.getTile(nextTileY, nextTileX);
            TileType type = tile.getTileType();

            if (type == TileType.BUILDING || type == TileType.WALL) {
                handleBuildingCrash(world, nextTileY, nextTileX);
                SoundManager.throwHit.play(0.7);
                crashLanding();
                return;
            } else if (type == TileType.TREE) {
                world.setTile(nextTileY, nextTileX, TileType.GRASS);
                takeDamage(15, null);
                throwVelocityX *= 0.5;
                throwVelocityY *= 0.5;
            }

            x = nextX;
            y = nextY;

            throwVelocityX *= 0.92;
            throwVelocityY *= 0.92;

            double speed = Math.sqrt(throwVelocityX * throwVelocityX + throwVelocityY * throwVelocityY);

            if (throwDuration <= 0 || speed < 0.1) {
                crashLanding();
            }
        }

        /**
         * Crash into building and break walls
         */
        private void handleBuildingCrash(World world, int tileY, int tileX) {
            double impactSpeed = Math.sqrt(throwVelocityX * throwVelocityX + throwVelocityY * throwVelocityY);

            int impactDamage = (int)(impactSpeed * 15) + 10;
            takeDamage(impactDamage, null);

            Logger.get().warn(name + " CRASHED INTO A BUILDING!");

            if (impactSpeed > 1.5) {
                SoundManager.wallBreak.play(0.6);
                world.setTileGUI(tileY, tileX, TileType.RUBBLE);
                Logger.get().warn("The wall was DESTROYED!");
                damageNearbyWalls(world, tileY, tileX, (int)impactSpeed);
            }
        }

        /**
         * Damage walls around crash site
         */
        private void damageNearbyWalls(World world, int centerY, int centerX, int strength) {
            int radius = Math.min(strength / 2, 2);

            for (int dy = -radius; dy <= radius; dy++) {
                for (int dx = -radius; dx <= radius; dx++) {
                    if (dy == 0 && dx == 0) continue;

                    int ny = centerY + dy;
                    int nx = centerX + dx;

                    if (!world.isInside(ny, nx)) continue;

                    TileType type = world.getTile(ny, nx).getTileType();

                    if (type == TileType.BUILDING && Math.random() < 0.4) {
                        world.setTileGUI(ny, nx, TileType.RUBBLE);
                    }
                }
            }
        }

        /**
         * Crash landing and get stunned
         */
        private void crashLanding() {
            isBeingThrown = false;
            throwDuration = 0;
            throwVelocityX = 0;
            throwVelocityY = 0;

            isStunned = true;
            stunDuration = 20 + (int)(Math.random() * 15);

            vx = 0;
            vy = 0;

            Logger.get().info(name + " crash landed and is stunned!");
        }

        /**
         * Update stun status
         */
        private void updateStun() {
            stunDuration--;
            vx = 0;
            vy = 0;

            energy += Math.random() * getRecoveryRate();

            if(energy > maxEnergy) energy = maxEnergy;

            if (stunDuration <= 0) {
                isStunned = false;
                Logger.get().info(name + " recovered from stun!");
            }
        }

        /**
         * Take damage and check if dead
         */
        public void takeDamage(int damage, Agent attacker) {
            health -= damage;

            if (attacker != null) {
                Logger.get().info(name + " took " + damage + " damage from " + attacker.getName());
            }

            if (health <= 0) {
                health = 0;

                // Attacker gets more powerful!
                if (attacker != null) {
                    attacker.gainPowerFromKill();
                    die("killed by " + attacker.getName());
                } else {
                    die("impact damage");
                }
            }
        }

        /**
         * BECOME MORE POWERFUL when you kill someone!
         */
        private void gainPowerFromKill() {
            kills++;
            powerLevel += 0.2;  // Get 20% stronger with each kill!

            // Also heal a bit
            health += 10;
            if (health > maxHealth) health = maxHealth;

            Logger.get().warn("💪 " + name + " gained power! Kills: " + kills + ", Power: " + powerLevel);
        }

        /**
         * Agent dies
         */
        private void die(String reason) {
            alive = false;
            stage = LifeCycle.DEAD;
            vx = 0;
            vy = 0;

            // ===== GANG DEATH LOGIC =====
            // If I was a gang leader, handle succession
            if (gang != null && isLeader) {
                Logger.get().warn("👑 Gang leader " + name + " died! Choosing new leader...");
                gang.handleLeaderDeath();
            }
            // If I was just a member, remove me from gang
            else if (gang != null) {
                gang.removeMember(this);
            }

            Logger.get().warn("💀 " + name + " died (" + reason + ") at age " + ageInYears + " years");
        }

        // ========== MOVEMENT & PHYSICS ==========

        /**
         * Random wandering movement
         */
        public void updatePhysics(World world) {
            double force = 0.3f;

            vx += (Math.random() - 0.5) * force;
            vy += (Math.random() - 0.5) * force;

            vx *= 0.9;
            vy *= 0.9;

            double maxSpeed = 0.4;
            double speed = Math.sqrt(vx * vx + vy * vy);

            if (speed > maxSpeed) {
                vx = (vx / speed) * maxSpeed;
                vy = (vy / speed) * maxSpeed;
            }

            double nextX = x + vx;
            double nextY = y + vy;

            int nextTileX = (int) Math.floor(nextX);
            int nextTileY = (int) Math.floor(nextY);

            if (!world.isInside(nextTileY, nextTileX)) {
                vx = -vx * 0.5;
                vy = -vy * 0.5;
                return;
            }

            Tile t = world.getTile(nextTileY, nextTileX);

            if (t.isWalkable()) {
                x = nextX;
                y = nextY;

                double cost = t.getMovementCost();
                vx /= cost;
                vy /= cost;
            } else {
                tryAvoid(world);
            }

            double moveCost = Math.sqrt(vx * vx + vy * vy);
            energy -= moveCost * 2.0;

            if (energy < 0) {
                energy = 0;
            }
        }

        /**
         * Try to avoid obstacles
         */
        private void tryAvoid(World world) {
            int cx = (int) Math.floor(x);
            int cy = (int) Math.floor(y);

            int[][] directions = {{0, 1}, {1, 0}, {0, -1}, {-1, 0}, {-1, -1}, {-1, 1}, {1, -1}, {1, 1}};

            for (int[] d : directions) {
                int nx = cx + d[0];
                int ny = cy + d[1];

                if (world.isInside(ny, nx)) {
                    Tile tile = world.getTile(ny, nx);

                    if (tile.isWalkable()) {
                        vx += d[0] * 0.2;
                        vy += d[1] * 0.2;
                        return;
                    }
                }
            }
        }

        /**
         * Chase another agent
         */
        private void chase(Agent target) {
            double distance = getDistanceTo(target);
            if (distance == 0) return;

            double dx = target.x - this.x;
            double dy = target.y - this.y;

            dx /= distance;
            dy /= distance;

            double chaseForce = 0.3;

            vx += dx * chaseForce;
            vy += dy * chaseForce;
        }

        // ========== SLEEPING SYSTEM ==========

        /**
         * Start sleeping
         */
        private void startSleeping() {
            sleeping = true;

            int minTick = 42;
            int maxTick = 60;

            sleepTickRemaining = minTick + (int)(Math.random() * (maxTick - minTick + 1));

            vx = 0;
            vy = 0;

            Logger.get().info(name + " started sleeping for " + sleepTickRemaining + " ticks");
        }

        /**
         * Sleep and recover
         */
        private void agentSleep(World world) {
            if (!sleeping) return;

            vx = 0;
            vy = 0;

            // Recover energy based on age
            int recovery = getRecoveryRate();
            energy += 1 + Math.random() * recovery;

            sleepTickRemaining--;

            if (sleepTickRemaining <= 0) {
                wakeUp();
            }
        }

        /**
         * How fast we recover energy (based on age)
         */
        private int getRecoveryRate() {
            if (ageInYears < 10) return 8;
            else if (ageInYears < 30) return 6;
            else if (ageInYears < 40) return 5;
            else return 4;
        }

        /**
         * Wake up from sleep
         */
        private void wakeUp() {
            sleeping = false;
            sleepTickRemaining = 0;
            goingHome = false;  // Not going home anymore

            // Heal a bit when waking up
            int heal = 1 + (int)(Math.random() * 3);
            health += heal;

            if (health > maxHealth) {
                health = maxHealth;
            }

            Logger.get().info(name + " woke up! Energy: " + energy + ", Health: " + health);
        }

        // ========== HELPER FUNCTIONS ==========

        /**
         * Find the nearest agent
         */
        private Agent findNearestAgent(World world) {
            Agent closest = null;
            double closestDist = Double.MAX_VALUE;

            for (Agent other : world.getAgent()) {
                if (other == this) continue;
                if (!other.isAlive()) continue;
                if(other.stage == LifeCycle.CHILD) continue;

                double distance = getDistanceTo(other);

                if (distance <= detectRange && distance < closestDist) {
                    closest = other;
                    closestDist = distance;
                }
            }

            return closest;
        }

        /**
         * Calculate distance to another agent
         */
        private double getDistanceTo(Agent other) {
            double dx = other.x - this.x;
            double dy = other.y - this.y;
            return Math.sqrt(dx * dx + dy * dy);
        }
    }