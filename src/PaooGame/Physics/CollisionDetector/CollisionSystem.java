package PaooGame.Physics.CollisionDetector;

import PaooGame.Physics.colliders.Collider;
import PaooGame.Physics.contacts.ContactEventDispatcher;
import PaooGame.Physics.contacts.ContactPair;
import PaooGame.Physics.contacts.ContactState;

import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

/**
 * @class CollisionSystem
 * @brief Main physics collision pipeline manager
 * Handles the full collision pipeline:
 * Broadphase (pair generation)
 * Narrophase (SAT collision detection)
 * Contact state management
 * Collision resolution (impulse and correction)
 * The central coordinator of the physics collision system
 */
public class CollisionSystem {
    private BroadPhaseDetector          broadPhaseDetector = new BroadPhaseDetector();
    private NarrowPhaseDetector         narrowPhaseDetector = new NarrowPhaseDetector(new SATCollisionDetector());
    private CollisionResolver           collisionResolver = new CollisionResolver();
    private ContactEventDispatcher      contactEventDispatcher = new ContactEventDispatcher();
    private final Set<ContactPair>      previousContacts = new HashSet<>();
    public CollisionSystem() {

    }

    /**
     * @brief Exeecute one physics collision step
     * Pipeline:
     *  1.Broad-phase generates possible colliders
     *  2.Narrow-phase computes actual collisions
     *  3.Contact states are updated
     *  4.Events are dispatched
     *  5.Valid collisions are resolved
     * @param colliders List of active colliders in the world
     */
    public void step(List<Collider> colliders){
        List<ContactPair> pairs = broadPhaseDetector.findPairs(colliders);
        List<CollisionInfo> collisions = new ArrayList<>();
        Set<ContactPair> currentContacts = new HashSet<>();

        for(ContactPair pair : pairs)
        {
            CollisionInfo info = narrowPhaseDetector.detect(pair);

            if(info == null)
                continue;

            pair.state = previousContacts.contains(pair)
                    ? ContactState.Stay
                    : ContactState.Enter;

            contactEventDispatcher.dispatch(pair);
            currentContacts.add(pair);

            if(pair.a.isEnabled() && pair.b.isEnabled()
                    && !pair.a.isTrigger() && !pair.b.isTrigger())
            {
                collisions.add(info);
            }
        }
        for(ContactPair oldPair : previousContacts)
        {
            if(!currentContacts.contains(oldPair))
            {
                oldPair.state = ContactState.Exit;
                contactEventDispatcher.dispatch(oldPair);
            }
        }

        previousContacts.clear();
        previousContacts.addAll(currentContacts);
        for(CollisionInfo info : collisions)
        {
            collisionResolver.resolve(info);
        }
    }
}
