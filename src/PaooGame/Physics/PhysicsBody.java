package PaooGame.Physics;

import PaooGame.Math.Vector2;

/**
 * @interface PhysicsBody
 * @brief Defines the basic physical behavior of an object participating in the physics system
 * <p>
 * Any object that needs to interact with forces, velocity, and integration over time should
 * implement this interface
 */
public interface PhysicsBody {
    /**
     * @param force the force vector to be applied
     * @brief Aplies a force to the physics body
     */
    public void addForce(Vector2 force);

    /**
     * @param transform The position and rotation
     * @brief Integrates the physics body over time
     * Updates the position and velocity based on the acumulated forces and the elipsed time step
     */
    public void integrate(Transform transform);

    public Vector2 getVelocity();

    public void setVelocity(Vector2 velocity);

    public float getMass();
}
