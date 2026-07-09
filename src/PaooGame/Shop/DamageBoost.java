package PaooGame.Shop;

import PaooGame.Entities.Player;

/**
 * @class DamageBoost
 * @brief Upgrade effect that increases the player's damage value.
 */
public class DamageBoost extends BaseUpgradeEffect
{
    private final int damageBonus;

    public DamageBoost(String id,String name,String description,UpgradeCategory category,int cost,int damageBonus)
    {
        super(id,name,description,category,cost);
        this.damageBonus=damageBonus;
    }

    @Override
    public void apply(Player player)
    {
        if(player==null)return;
        player.setDamage(player.getDamage()+damageBonus);
    }
}
