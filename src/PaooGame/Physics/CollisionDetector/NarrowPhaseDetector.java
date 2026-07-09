package PaooGame.Physics.CollisionDetector;

import PaooGame.Physics.colliders.Collider;
import PaooGame.Physics.contacts.ContactPair;

/**
 * @class NarrowPhaseDetector
 * @brief Performs precise collision detection between two colliders
 * Acts as a filtering layer after broadphase detection
 */
public class NarrowPhaseDetector {
    private final SATCollisionDetector collisionDetector;
    public  NarrowPhaseDetector() {
        collisionDetector =  new SATCollisionDetector();
    }
    public  NarrowPhaseDetector(SATCollisionDetector collisionDetector) {
        this.collisionDetector =  collisionDetector;
    }

    /**
     * @brief Performs narrow-phase collision detection for a contact pair
     * Validates both colliders are enabled
     * Runs SAT collision test
     * Normalizes collision direction to always point from A to B
     * @param pair Pair of colliders to test
     * @return CollisionInfo if collision occurs, otherwise null
     */
    CollisionInfo detect(ContactPair pair) {
        Collider a = pair.a;
        Collider b = pair.b;
        if(!a.isEnabled()||!b.isEnabled()) {
            return null;
        }
        CollisionInfo info = collisionDetector.test(a,b);
        if(info == null) {
            return null;
        }
        if(info.a !=a)
        {
            info.normal = info.normal.copy().scale(-1);
        }
        return  info;
    }
}
