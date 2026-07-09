package PaooGame.Physics.contacts;

import PaooGame.Physics.colliders.Collider;

import java.util.Objects;

/**
 * @class ContactPair
 * @brief Represents a pair of colliders involved in a collision
 * Maintains the relationship between 2 colliders, including their current contact state and associated
 * contact manifold data
 * Consistent ordering of colliders to allow reliable comparisons
 */
public class ContactPair {
    public final Collider a;
    public final Collider b;
    public ContactState state;
    public ContactManifold contactManifold;

    public ContactPair(Collider a, Collider b) {
        if (a == null || b == null) {
            throw new IllegalArgumentException("Cannot create ContactPair with null collider");
        }

        if (a == b) {
            throw new IllegalArgumentException("Cannot create Contact Pair with same collider");
        }

        if (System.identityHashCode(a) < System.identityHashCode(b)) {
            this.a = a;
            this.b = b;
        } else {
            this.a = b;
            this.b = a;
        }

        this.state = ContactState.Enter;
        this.contactManifold = null;
    }

    /**
     * @param isColliding true if colliders are intersecting this frame
     * @brief Updates the contact state based on collision
     * Transition logic:
     * - Enter -> Stay if collision continues
     * - Exit if collision stops
     */
    public void updateState(boolean isColliding) {
        if (isColliding) {
            state = (state == ContactState.Enter) ? ContactState.Stay : state;
        } else {
            state = ContactState.Exit;
        }
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof ContactPair)) return false;
        ContactPair p = (ContactPair) o;
        return a == p.a && b == p.b;
    }

    public boolean involves(Collider c) {
        return a == c || b == c;
    }

    public void setManifold(ContactManifold manifold) {
        this.contactManifold = manifold;
    }

    @Override
    public int hashCode() {
        return Objects.hash(System.identityHashCode(a), System.identityHashCode(b));
    }
}