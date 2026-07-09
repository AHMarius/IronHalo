package PaooGame.Shop;

import PaooGame.Entities.Player;

/**
 * @class HealthBoost
 * @brief Upgrade effect that restores the player's health.
 */
public class HealthBoost extends BaseUpgradeEffect
{
    public static final int DEFAULT_COST_PER_UNIT=5;

    public HealthBoost(String id, String name, String description, UpgradeCategory category, int costPerUnit)
    {
        super(id,name,description,category,costPerUnit);
    }

    @Override
    public void apply(Player player)
    {
        if(player==null)
            return;
        player.setHealth(player.getMaxHealth());
    }

    @Override
    public int getCost(Player player)
    {
        if(player==null)
            return 0;
        int missingHealth=player.getMaxHealth()-player.getHealth();
        if(missingHealth<0)
            return 0;
        return missingHealth*cost;
    }

    @Override
    public boolean isRepeatable()
    {
        return true;
    }
}
