package PaooGame.Shop;

import PaooGame.Entities.Player;

/**
 * @class SpeedBoost
 * @brief Upgrade effect that increases the player's movement speed.
 */
public class SpeedBoost extends BaseUpgradeEffect
{
    private final float speedBonus;

    public SpeedBoost(String id,String name,String description,UpgradeCategory category,int cost,float speedBonus)
    {
        super(id,name,description,category,cost);
        this.speedBonus=speedBonus;
    }

    @Override
    public void apply(Player player)
    {
        if(player==null)return;
        player.setMoveSpeed(player.getMoveSpeed()+speedBonus);
    }
}
