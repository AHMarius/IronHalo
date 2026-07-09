package PaooGame.Shop;

import PaooGame.Entities.Player;

public class MaxHealthBoost extends BaseUpgradeEffect
{
    private final int maxHealthBonus;

    public MaxHealthBoost(String id,String name,String description,UpgradeCategory category,int cost,int maxHealthBonus)
    {
        super(id,name,description,category,cost);
        this.maxHealthBonus=maxHealthBonus;
    }

    @Override
    public void apply(Player player)
    {
        if(player==null)
            return;
        player.setMaxHealth(player.getMaxHealth()+maxHealthBonus);
        player.setHealth(player.getMaxHealth());
    }
}