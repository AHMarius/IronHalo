package PaooGame.Physics;

import PaooGame.Math.Vector2;

/**
 * @class RigidBody
 * @brief Represent a 2D rigidbody used for physics simulation
 */
public class RigidBody implements PhysicsBody {
    private Vector2 velocity;
    private Vector2 acceleration;
    private float mass;
    private float invMass;
    private float linearDamping;
    private float angularDamping;
    private float angularAcceleration;
    private float angularVelocity;
    private float inertia;
    private float invInertia;
    private float restitution;


    public RigidBody() {
        velocity = new Vector2(0, 0);
        acceleration = new Vector2(0, 0);
        mass = 1.0f;
        invMass = 1.0f;
        linearDamping = 0.0f;
        angularVelocity = 0.0f;
        angularAcceleration = 0.0f;
        angularDamping = 0.0f;
        inertia = 1.0f;
        invInertia = 1.0f;
        restitution = 0.2f;

    }

    /**
     * @brief Applies a force to the center of mass
     * @param force the force vector to be applied
     */
    public void addForce(Vector2 force) {
        if (invMass == 0) return;
        acceleration.add(force.copy().scale(invMass));
    }

    /**
     * @brief Computes inertia for a box like aproximation
     * @param transform contains scale
     * @return computed inertia
     */
    public float computeInertia(Transform transform) {
        float w = transform.scale.x;
        float h = transform.scale.y;
        inertia = (mass / 12.0f) * (w * w + h * h);
        return inertia;
    }

    /**
     * @brief Applies torque to the rigidbody
     * @param torque Torque value
     */
    public void addTorque(float torque) {
        if (invInertia == 0) return;
        angularAcceleration += torque * invInertia;
    }

    /**
     * @brief Applies force at a specific world-space point
     * @param force Force vector
     * @param point Application point in world space
     * @param transform Current transform of the body
     */
    public void addForceAtPoint(Vector2 force, Vector2 point, Transform transform) {
        addForce(force);
        Vector2 r = point.copy().sub(transform.position);
        float torque = r.x * force.y - r.y * force.x;
        addTorque(torque);
    }

    /**
     * @brief Integrates motion over time using semi-implicit euler integration
     * @param transform transform to update
     */
    public void integrate(Transform transform) {
        if (invMass == 0) return;
        Vector2 frameAcceleration = acceleration.copy().scale(Time.getDeltaTime());

        velocity.add(frameAcceleration);

        float dampingFactor = 1.0f / (1.0f + linearDamping * Time.getDeltaTime());
        velocity.x *= dampingFactor;
        velocity.y *= dampingFactor;

        if (transform.freezeX) velocity.x = 0;
        if (transform.freezeY) velocity.y = 0;
        Vector2 deltaPos = velocity.copy().scale(Time.getDeltaTime());
        transform.position.add(deltaPos);
        angularVelocity += angularAcceleration * Time.getDeltaTime();
        angularVelocity *= (1.0f / (1.0f + angularDamping * Time.getDeltaTime()));

        if (transform.freezeRotation) angularVelocity = 0;

        transform.rotation += angularVelocity * Time.getDeltaTime();
        acceleration = new Vector2(0, 0);
        angularAcceleration = 0;
    }

    public void addVelocity(Vector2 velocity) {
        this.velocity.add(velocity);
    }

    public float getRestitution() {
        return restitution;
    }

    public float getInvMass() {
        return invMass;
    }

    public Vector2 getVelocity() {
        return velocity;
    }

    public float getMass() {
        return mass;
    }

    public float getLiniearDamping() {
        return linearDamping;
    }

    public float getAngularDamping() {
        return angularDamping;
    }

    public void setVelocity(Vector2 velocity) {
        this.velocity.x = velocity.x;
        this.velocity.y = velocity.y;
    }
    public void setMass(float mass) {
        this.mass = Math.max(0.0001f, mass);
        this.invMass = 1.0f / this.mass;
    }

    public void setInertia(float inertia) {
        this.inertia = inertia;
    }

    public void setLiniearDamping(float liniearDamping) {
        this.linearDamping = liniearDamping;
    }

    public void setAngularDamping(float angularDamping) {
        this.angularDamping = angularDamping;
    }
    public float getAngularVelocity() {
        return angularVelocity;
    }
}
