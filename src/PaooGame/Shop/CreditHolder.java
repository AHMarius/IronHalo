package PaooGame.Shop;

/**
 * @interface CreditHolder
 * @brief Defines behavior for objects that can store and manage credits.
 */
public interface CreditHolder
{
    int getCredits();
    boolean spendCredits(int amount);
    void addCredits(int amount);
}
