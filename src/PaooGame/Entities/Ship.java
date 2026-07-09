package PaooGame.Entities;

import PaooGame.Math.Vector2;

/**
 * @interface Ship
 * @brief Defines the core controls available to ship-type entities.
 *
 * Implementations expose movement, rotation and attack behaviour used by
 * player-controlled or AI-controlled ships.
 */
public interface Ship {
    //void accelerate(Vector2 direction, float deltaTime);
    void shoot();
    void rotate(float rotation);
}
