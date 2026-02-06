package Agent;

import javafx.scene.paint.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * GANG CLASS
 *
 * Represents a criminal organization with:
 * - A leader (boss)
 * - Members who follow the boss
 * - A territory color
 * - Power level based on members
 */
public class Gang {

    private UUID gangId;
    private String gangName;
    private Agent leader;  // The boss
    private List<Agent> members;
    private Color gangColor;
    private int totalPower;  // Sum of all member levels

    public Gang(Agent leader, String gangName, Color gangColor) {
        this.gangId = UUID.randomUUID();
        this.leader = leader;
        this.gangName = gangName;
        this.gangColor = gangColor;
        this.members = new ArrayList<>();

        // Leader is automatically the first member
        this.members.add(leader);
        leader.setGang(this);
        leader.setIsLeader(true);

        updatePower();
    }

    /**
     * Add a new member to the gang
     */
    public boolean addMember(Agent agent) {
        if (members.contains(agent)) return false;
        if (agent.getGang() != null) return false;  // Already in a gang

        members.add(agent);
        agent.setGang(this);
        agent.setIsLeader(false);
        updatePower();

        return true;
    }

    /**
     * Remove a member from the gang
     */
    public void removeMember(Agent agent) {
        members.remove(agent);
        agent.setGang(null);
        agent.setIsLeader(false);
        updatePower();
    }

    /**
     * Handle when the leader dies - promote strongest member or disband
     */
    public void handleLeaderDeath() {
        members.remove(leader);

        if (members.isEmpty()) {
            // Gang is disbanded
            disband();
            return;
        }

        // Find the strongest member to become new leader
        Agent newLeader = null;
        int highestLevel = -1;

        for (Agent member : members) {
            if (member.getLevel() > highestLevel) {
                highestLevel = member.getLevel();
                newLeader = member;
            }
        }

        if (newLeader != null) {
            promoteToLeader(newLeader);
        } else {
            disband();
        }
    }

    /**
     * Promote a member to gang leader
     */
    private void promoteToLeader(Agent newLeader) {
        if (leader != null) {
            leader.setIsLeader(false);
        }

        this.leader = newLeader;
        newLeader.setIsLeader(true);

        System.out.println("🔄 " + newLeader.getName() + " is now the leader of " + gangName + "!");
    }

    /**
     * Disband the gang - all members become independent
     */
    public void disband() {
        for (Agent member : new ArrayList<>(members)) {
            member.setGang(null);
            member.setIsLeader(false);
        }
        members.clear();
        leader = null;

        System.out.println("💀 " + gangName + " has been DISBANDED!");
    }

    /**
     * Update total gang power (sum of member levels)
     */
    private void updatePower() {
        totalPower = 0;
        for (Agent member : members) {
            totalPower += member.getLevel();
        }
    }

    /**
     * Check if an agent is in this gang
     */
    public boolean hasMember(Agent agent) {
        return members.contains(agent);
    }

    /**
     * Get all living members
     */
    public List<Agent> getLivingMembers() {
        List<Agent> living = new ArrayList<>();
        for (Agent member : members) {
            if (member.isAlive()) {
                living.add(member);
            }
        }
        return living;
    }

    // ========== GETTERS ==========

    public UUID getGangId() {
        return gangId;
    }

    public String getGangName() {
        return gangName;
    }

    public Agent getLeader() {
        return leader;
    }

    public List<Agent> getMembers() {
        return members;
    }

    public Color getGangColor() {
        return gangColor;
    }

    public int getTotalPower() {
        updatePower();
        return totalPower;
    }

    public int getMemberCount() {
        return getLivingMembers().size();
    }
}