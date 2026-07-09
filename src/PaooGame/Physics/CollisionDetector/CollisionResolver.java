package PaooGame.Physics.CollisionDetector;

import PaooGame.Entities.Damageable;
import PaooGame.Entities.Player;
import PaooGame.Entities.StaticBody;
import PaooGame.Math.Vector2;
import PaooGame.Physics.RigidBody;

/**
 * @class CollisionResolver
 * @brief Resolves collision response using impulse based resolution
 * Handles velocity and positional correction
 */
public class CollisionResolver {
    /**
     * @param info Collision information from narrows phase
     * @brief Resolves a single collision
     * Performs velocity impulse resolution and positional penetration correction
     */
    public void resolve(CollisionInfo info) {
        if (info == null) return;

        resolveVelocity(info);
        resolvePosition(info);
        applyCollisionDamage(info);
    }

    /**
     * @param info Collision information from narrows phase
     * @brief Applies impulse-based velocity resolution
     * Uses relative velocity, restitiutiom and inverse mass
     * Skips resolution if objects are seoarating
     */
    private void resolveVelocity(CollisionInfo info) {
        RigidBody a = info.a.getEntity().getRigidBody();
        RigidBody b = info.b.getEntity().getRigidBody();

        if (a == null && b == null) return;
        Vector2 normal = info.normal;
        Vector2 va = (a != null) ? a.getVelocity() : new Vector2(0, 0);
        Vector2 vb = (b != null) ? b.getVelocity() : new Vector2(0, 0);

        Vector2 rv = vb.copy().sub(va);
        float velAlongNormal = rv.dot(normal);

        if (velAlongNormal > 0) {
            return;
        }
        float restitution = Math.min(a != null ? a.getRestitution() : 0, b != null ? b.getRestitution() : 0);
        float invMassA = (a != null) ? a.getInvMass() : 0;
        float invMassB = (b != null) ? b.getInvMass() : 0;
        float j = -(1 + restitution) * velAlongNormal;
        j /= (invMassA + invMassB);
        Vector2 impulse = normal.copy().scale(j);
        if (a != null) a.setVelocity(a.getVelocity().copy().sub(impulse.copy().scale(invMassA)));
        if (b != null) b.setVelocity(b.getVelocity().copy().add(impulse.copy().scale(invMassB)));

    }

    /**
     * @param info Collision information from narrows phase
     * @brief Corrects positional penetration
     * Prevents sinking and overlap accumulation over time
     * Uses slop and percent based correction avoiding jitter
     */
    private void resolvePosition(CollisionInfo info) {
        RigidBody a = info.a.getEntity().getRigidBody();
        RigidBody b = info.b.getEntity().getRigidBody();
        float invMassA = (a != null) ? a.getInvMass() : 0;
        float invMassB = (b != null) ? b.getInvMass() : 0;
        float totalInvMass = invMassA + invMassB;
        if (totalInvMass == 0) return;

        float slop = 0.01f;
        float percent = 0.8f;

        float correctionMagnitude = Math.max(info.penetration - slop, 0.0f) / totalInvMass * percent;

        Vector2 correction = info.normal.copy().scale(correctionMagnitude);
        if (a != null) {
            Vector2 pos = info.a.getEntity().getTransform().position;
            pos = pos.copy().sub(correction.copy().scale(invMassA));
            info.a.getEntity().getTransform().position = pos;
        }
        if (b != null) {
            Vector2 pos = info.b.getEntity().getTransform().position;
            pos = pos.copy().add(correction.copy().scale(invMassB));
            info.b.getEntity().getTransform().position = pos;
        }
    }
    private void applyCollisionDamage(CollisionInfo info) {
        RigidBody a = info.a.getEntity().getRigidBody();
        RigidBody b = info.b.getEntity().getRigidBody();

        if (a == null || b == null) {
            return;
        }

        Object entityA = info.a.getEntity();
        Object entityB = info.b.getEntity();

        if (entityA instanceof StaticBody || entityB instanceof StaticBody) return;

        boolean aIsPlayer = entityA instanceof Player;
        boolean bIsPlayer = entityB instanceof Player;

        // ONLY apply damage if at least one is player
        if (!aIsPlayer && !bIsPlayer) {
            return;
        }

        Vector2 relativeVelocity = b.getVelocity().copy().sub(a.getVelocity());
        float impactSpeed = Math.abs(relativeVelocity.dot(info.normal));


        if (impactSpeed < 10.0f) {
            return;
        }

        int baseDamage = (int)(impactSpeed * 0.5f);

        applyDamageToEntity(entityA, baseDamage, "A");
        applyDamageToEntity(entityB, baseDamage, "B");
    }
    private void applyDamageToEntity(Object entity, int damage, String label) {
        if (!(entity instanceof Damageable)) {
            return;
        }
        if(entity instanceof StaticBody)
            return;
        Damageable d = (Damageable) entity;

        int finalDamage = damage;

        if (entity instanceof Player)
            finalDamage = (int)(damage * 0.25f);

        d.applyDamage(finalDamage);
    }
}
