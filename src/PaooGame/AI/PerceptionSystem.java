package PaooGame.AI;

import PaooGame.Entities.Asteroid;
import PaooGame.Entities.Entity;
import PaooGame.Entities.Player;
import PaooGame.Math.Vector2;
import PaooGame.Physics.PhysicsWorld;
import PaooGame.Physics.RaycastHit;

import java.util.ArrayList;
import java.util.List;

public class PerceptionSystem {

    private final List<Entity> enemies;
    private final List<Asteroid> asteroids;

    public PerceptionSystem(List<Entity> enemies,
                            List<Asteroid> asteroids) {

        this.enemies = enemies;
        this.asteroids = asteroids;
    }

    public boolean seePlayer(Entity self, Player player) {

        if (self == null || player == null
                || self.getTransform() == null
                || player.getTransform() == null) {
            return false;
        }

        Vector2 origin = self.getTransform().position;

        Vector2 toPlayer = player.getTransform().position.copy().sub(origin);

        float distance = toPlayer.length();

        float detectionRadius = self.getBehaviorProfile() != null
                ? self.getBehaviorProfile().getDetectionRadius()
                : 0;


        if (distance > detectionRadius) {
            return false;
        }

        if (distance <= 0.0001f) {
            return true;
        }

        Vector2 direction = toPlayer.normalize();

        RaycastHit hit = PhysicsWorld.getInstance()
                .getQuerySystem()
                .raycast(origin, direction, distance);

        boolean visible = hit != null && hit.getEntity() == player;
        return visible;
    }

    public List<Entity> getNearbyAllies(Entity self) {

        List<Entity> allies = new ArrayList<>();

        if (self == null || self.getTransform() == null || self.getBehaviorProfile() == null)
            return allies;

        float radius = self.getBehaviorProfile().getSupportRadius();
        float radius2 = radius * radius;

        Vector2 selfPos = self.getTransform().position;

        for (Entity entity : enemies) {

            if (entity == null || entity == self || entity.isDead())
                continue;

            if (entity.getTransform() == null)
                continue;

            Vector2 otherPos = entity.getTransform().position;

            float dx = selfPos.x - otherPos.x;
            float dy = selfPos.y - otherPos.y;

            if (dx * dx + dy * dy <= radius2) {
                allies.add(entity);
            }
        }

        return allies;
    }

    public List<Asteroid> getNearbyCover(Entity self) {

        List<Asteroid> result = new ArrayList<>();

        if (self == null || self.getTransform() == null)
            return result;

        float radius = 500.0f;
        float radius2 = radius * radius;

        Vector2 selfPos = self.getTransform().position;

        for (Asteroid asteroid : asteroids) {

            if (asteroid == null || asteroid.getTransform() == null)
                continue;

            Vector2 pos = asteroid.getTransform().position;

            float dx = selfPos.x - pos.x;
            float dy = selfPos.y - pos.y;

            if (dx * dx + dy * dy <= radius2) {
                result.add(asteroid);
            }
        }

        return result;
    }
}