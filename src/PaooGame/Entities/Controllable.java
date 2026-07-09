package PaooGame.Entities;

import PaooGame.Math.Vector2;

/**
 * @interface Controllable
 * @brief Interface for entities that can receive player or input commands.
 */
public interface Controllable
{
    void move(Vector2 direction, float speed);
    void fire();
    void nextWeapon();
    void previousWeapon();
}
