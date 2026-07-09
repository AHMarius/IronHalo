package PaooGame.AI.IntegrationLayer;

import PaooGame.Entities.Asteroid;
import PaooGame.Entities.Entity;
import PaooGame.Entities.Player;
import PaooGame.Math.Vector2;

import java.util.Collections;
import java.util.List;

public class AIContext {

    private final Entity self;
    private final Player player;

    private final float healthPct;
    private final boolean playerVisible;
    private final float distanceToPlayer;

    private final List<Entity> nearbyAllies;
    private final List<Asteroid> nearbyCover;

    private final Vector2 lastKnownPlayerPosition;

    public AIContext(Entity self,
                     Player player,
                     float healthPct,
                     boolean playerVisible,
                     float distanceToPlayer,
                     List<Entity> nearbyAllies,
                     List<Asteroid> nearbyCover,
                     Vector2 lastKnownPlayerPosition) {

        this.self = self;
        this.player = player;

        this.healthPct = healthPct;
        this.playerVisible = playerVisible;
        this.distanceToPlayer = distanceToPlayer;

        this.nearbyAllies = nearbyAllies != null
                ? nearbyAllies
                : Collections.emptyList();

        this.nearbyCover = nearbyCover != null
                ? nearbyCover
                : Collections.emptyList();

        this.lastKnownPlayerPosition = lastKnownPlayerPosition;
    }

    public Entity getSelf() {
        return self;
    }

    public Player getPlayer() {
        return player;
    }

    public float getHealthPct() {
        return healthPct;
    }

    public boolean isPlayerVisible() {
        return playerVisible;
    }

    public float getDistanceToPlayer() {
        return distanceToPlayer;
    }

    public List<Entity> getNearbyAllies() {
        return nearbyAllies;
    }

    public List<Asteroid> getNearbyCover() {
        return nearbyCover;
    }

    public Vector2 getLastKnownPlayerPosition() {
        return lastKnownPlayerPosition;
    }
}