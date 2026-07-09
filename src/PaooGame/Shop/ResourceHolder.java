package PaooGame.Shop;

/**
 * @interface ResourceHolder
 * @brief Defines behavior for objects that can store and manage resources.
 */
public interface ResourceHolder
{
    int getResources();
    boolean spendResources(int amount);
    void addResources(int amount);
}
