package PaooGame.Physics;

import PaooGame.Entities.Entity;
import PaooGame.Math.Vector2;
import PaooGame.Physics.colliders.Collider;
/**
 * @class RaycastHit
 * @brief Represents the result of a raycast or circlecast query.
 */
public class RaycastHit {
    private Vector2 point;
    private Vector2 normal;
    private float distance;
    private Collider collider;
    private Entity entity;

    public RaycastHit(Vector2 point, Vector2 normal, float distance, Collider collider, Entity entity) {
        this.point = point;
        this.normal = normal;
        this.collider = collider;
        this.entity = entity;
        this.distance = distance;
    }

    public Vector2 getPoint() {
        return point;
    }

    public Vector2 getNormal() {
        return normal;
    }

    public Collider getCollider() {
        return collider;
    }
    public float getDistance() {
        return distance;
    }
    public boolean hasHit()
    {
        return collider != null;
    }
    public Entity getEntity() {
        return entity;
    }
}
