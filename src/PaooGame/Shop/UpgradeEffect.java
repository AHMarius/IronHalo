package PaooGame.Shop;

import PaooGame.Entities.Player;

/**
 * @interface UpgradeEffect
 * @brief Defines the common behavior of all shop upgrade effects.
 */
public interface UpgradeEffect
{
    void apply(Player player);
    int getCost();
    int getCost(Player player);
    String getName();
    String getID();
    String getDescription();
    UpgradeCategory getCategory();
    boolean isRepeatable();
}
