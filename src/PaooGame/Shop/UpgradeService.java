package PaooGame.Shop;

import PaooGame.Entities.Player;

/**
 * @class UpgradeService
 * @brief Handles the purchase logic for player upgrades.
 *
 * This service validates upgrade purchases, checks ownership and available credits,
 * and applies the upgrade effect to the player if the purchase is successful.
 */
public class UpgradeService
{
    /**
     * @brief Attempts to purchase and apply an upgrade to the player.
     * The purchase succeeds only if the player and upgrade are valid,
     * the upgrade is not already owned, and the player has enough credits.
     * @param player The player attempting to buy the upgrade.
     * @param effect The upgrade effect being purchased.
     * @return true if the purchase was completed successfully
     */
    public boolean purchase(Player player,UpgradeEffect effect)
    {
        if(!canPurchase(player,effect))
            return false;
        if(!player.spendCredits(effect.getCost(player)))
            return false;
        player.applyUpgrade(effect);
        return true;
    }

    public boolean canPurchase(Player player,UpgradeEffect effect)
    {
        if(player==null||effect==null)
            return false;
        if(!effect.isRepeatable()&&player.hasUpgrade(effect.getID()))
            return false;
        if(effect.getCost(player)<=0)
            return false;
        return player.getCredits()>=effect.getCost(player);
    }
}
