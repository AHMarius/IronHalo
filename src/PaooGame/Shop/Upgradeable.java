package PaooGame.Shop;

/**
 * @interface Upgradeable
 * @brief Defines behavior for objects that can receive and store upgrades.
 */
public interface Upgradeable
{
    void applyUpgrade(UpgradeEffect effect);
    boolean hasUpgrade(String id);
}
