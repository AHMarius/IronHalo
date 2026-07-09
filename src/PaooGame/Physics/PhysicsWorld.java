package PaooGame.Physics;

import PaooGame.Entities.Entity;
import PaooGame.Physics.CollisionDetector.CollisionSystem;
import PaooGame.Physics.colliders.Collider;

import java.util.ArrayList;
import java.util.List;

/**
 * @class PhysicsWorld
 * @brief Manages physics simulation for all entities in the world
 */
public class PhysicsWorld {

    private final List<Entity> entities;
    private final List<Entity> toAdd;
    private final List<Entity> toRemove;
    private final List<Collider> colliders;

    private final CollisionSystem collisionSystem;
    private final PhysicsQuerySystem querySystem;

    private static PhysicsWorld instance;
    private PhysicsWorld() {
        this.entities = new ArrayList<>();
        this.colliders = new ArrayList<>();
        this.toAdd = new ArrayList<>();
        this.toRemove = new ArrayList<>();
        this.collisionSystem = new CollisionSystem();
        this.querySystem = new PhysicsQuerySystem();
        instance = this;
    }
    public static PhysicsWorld getInstance() {
        if (instance == null) {
            instance = new PhysicsWorld();
        }
        return instance;
    }
    public void addInitialEntity(Entity entity) {
        if (entity != null) {
            entities.add(entity);
        }
    }
    /**
     * @brief Advances physics simulation by one time step
     * Performs entity queue processing, rigidbody integration,
     * collider collection, collision detection, query system update
     */
    public void step() {
        processEntityQueues();
        colliders.clear();

        for (Entity entity : entities)
            if (entity.getRigidBody() != null) entity.getRigidBody().integrate(entity.getTransform());
        for (Entity entity : entities)
            if (entity.getCollider() != null && entity.getCollider().isEnabled()) colliders.add(entity.getCollider());

        collisionSystem.step(colliders);
        querySystem.update(colliders);
    }

    public List<Entity> getEntities() {
        return entities;
    }

    public PhysicsQuerySystem getQuerySystem() {
        return querySystem;
    }

    public void addEntity(Entity entity) {
        if (entity != null) {
            toAdd.add(entity);
        }
    }

    public void removeEntity(Entity entity) {
        if (entity != null) {
            toRemove.add(entity);
        }
    }

    /**
     * @brief Handles process additions and removals
     */
    private void processEntityQueues() {
        if (!toAdd.isEmpty()) {
            entities.addAll(toAdd);
            toAdd.clear();
        }

        if (!toRemove.isEmpty()) {
            entities.removeAll(toRemove);
            toRemove.clear();
        }
    }

    public void clearWorld()
    {
        entities.clear();
        toAdd.clear();
        toRemove.clear();
        colliders.clear();
    }
}
