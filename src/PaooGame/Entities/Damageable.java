package PaooGame.Entities;

/**
 * @interface Damageable
 * @brief Interface for entities that can receive damage.
 */
public interface Damageable
{
    void applyDamage(int damage);
    boolean getKilled();
}