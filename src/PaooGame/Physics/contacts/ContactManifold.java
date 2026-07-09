package PaooGame.Physics.contacts;

import PaooGame.Math.Vector2;
import PaooGame.Physics.colliders.Collider;

import java.util.ArrayList;
import java.util.List;

/**
 * @class ContactManifold
 * @brief Stores collision information between two colliders
 *
 * Contains collision normal, penetration depth, and one or more
 * contact points used for impulse resolution
 */
public class ContactManifold {
    public Collider a,b;
    public final Vector2 normal;
    public final float penetration;
    public final List<ContactPoint> contactPoints;
    /**
     * @brief Constructs a contact manifold
     *
     * @param a First collider
     * @param b Second collider
     * @param normal Collision normal (should be normalized)
     * @param penetration Penetration depth
     * @param contactPoints List of contact points
     */
    public ContactManifold(Collider a, Collider b, Vector2 normal, float penetration, List<ContactPoint> contactPoints) {
        this.a = a;
        this.b = b;

        this.normal = normal.copy().normalize();
        this.penetration = penetration;

        this.contactPoints = new ArrayList<>(contactPoints.size());
        for (ContactPoint cp : contactPoints) {
            this.contactPoints.add(
                    new ContactPoint(cp.position.copy(), cp.impulse)
            );
        }
    }
}
