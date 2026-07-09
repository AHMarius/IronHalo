package PaooGame.Physics.contacts;

import PaooGame.Math.Vector2;

/**
 * @class ContactPoint
 * @brief Represents a single point of contact between two physics bodies
 *
 * Stores the contact position and impulse applied at that point during resolution.
 */
public class ContactPoint {
    public Vector2 position;
    public float impulse;

    public ContactPoint(Vector2 position,float impulse ) {
        this.position = position;
        this.impulse = impulse;
    }
}
