package PaooGame.Shop;

import PaooGame.Entities.Player;
import PaooGame.Exceptions.Shop.InvalidSellOperationException;
import PaooGame.Progress.GameProgress;

/**
 * @class SellService
 * @brief Handles the conversion of player resources into credits.
 */
public class SellService
{
    private final int          creditsPerResource;
    private final GameProgress gameProgress;

    public SellService(int creditsPerResource)
    {
        this.creditsPerResource=creditsPerResource;
        this.gameProgress=null;
    }

    public SellService(int creditsPerResource,GameProgress gameProgress)
    {
        if(creditsPerResource<=0)
            throw new InvalidSellOperationException("Credits per resource must be positive");
        this.creditsPerResource=creditsPerResource;
        this.gameProgress=gameProgress;
    }

    /**
     * @brief Sells all resources owned by the player.
     * All available resources are converted into credits based on the configured
     * exchange rate.
     * @param player The player whose resources are sold.
     * @return The number of resources that were sold.
     */
    public int sellAll(Player player)
    {
        if(player==null)
            throw new InvalidSellOperationException("Player cannot be null");
        int count=player.getResources();
        if(count<=0)
            return 0;
        int earnedCredits=count*creditsPerResource;
        player.spendResources(count);
        player.addCredits(earnedCredits);
        if(gameProgress!=null)
            gameProgress.addCreditsEarnedInLevel(earnedCredits);
        return count;
    }
}
