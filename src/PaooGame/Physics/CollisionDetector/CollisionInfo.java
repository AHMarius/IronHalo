package PaooGame.Physics.CollisionDetector;

import PaooGame.Math.Vector2;
import PaooGame.Physics.colliders.Collider;

import java.util.List;

/**
 * @brief Represents the result of a narrow phase collision test
 * Contains the two colliders, collision normal, penetration deoth, and contact points used for resolution
 */
public class CollisionInfo {
    public final Collider a, b;
    public final List<Vector2> contactPoints;
    public Vector2 normal;
    public final float penetration;

    public CollisionInfo(Collider a, Collider b, Vector2 normal, float penetration, List<Vector2> contactPoints) {
        this.a = a;
        this.b = b;
        this.normal = normal;
        this.penetration = penetration;
        this.contactPoints = contactPoints;
    }
}
