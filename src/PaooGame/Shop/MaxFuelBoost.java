package PaooGame.Shop;

import PaooGame.Entities.Player;

public class MaxFuelBoost extends BaseUpgradeEffect
{
    private final int maxFuelBonus;

    public MaxFuelBoost(String id,String name,String description,UpgradeCategory category,int cost,int maxFuelBonus)
    {
        super(id,name,description,category,cost);
        this.maxFuelBonus=maxFuelBonus;
    }

    @Override
    public void apply(Player player)
    {
        if(player==null)
            return;
        player.setMaxFuel(player.getMaxFuel()+maxFuelBonus);
        player.setFuel(player.getMaxFuel());
    }
}
