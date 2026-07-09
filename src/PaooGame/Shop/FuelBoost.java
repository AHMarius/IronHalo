package PaooGame.Shop;

import PaooGame.Entities.Player;

/**
 * @class FuelBoost
 * @brief Upgrade effect that restores the player's fuel.
 */
public class FuelBoost extends BaseUpgradeEffect
{
    public static final int DEFAULT_COST_PER_UNIT=2;
    public FuelBoost(String id, String name, String description, UpgradeCategory category, int costPerUnit)
    {
        super(id,name,description,category, costPerUnit);
    }

    @Override
    public void apply(Player player)
    {
        if(player==null)
            return;
        player.setFuel(player.getMaxFuel());
    }

    @Override
    public int getCost(Player player)
    {
        if(player==null)
            return 0;
        int missingFuel=player.getMaxFuel()-player.getFuel();
        if(missingFuel<=0)
            return 0;
        return missingFuel*cost;
    }

    @Override
    public boolean isRepeatable()
    {
        return true;
    }
}
