package PaooGame.Entities;

/**
 * @interface Enemy
 * @brief Defines the contract for all enemy entities in the game
 *
 * Any entity that acts as an enemy must implement this inteface
 * providing combat behaviour such as dealing contact damage, reciving damage
 * and yielding a reward upon defeat
 */
public interface Enemy{
    int getContactDamage();
    void takeDamage(int damage);
    int getRewardValue();
}
