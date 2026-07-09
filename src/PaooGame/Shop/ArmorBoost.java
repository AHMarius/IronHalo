package PaooGame.Shop;

import PaooGame.Entities.Player;

/**
 * @class ArmorBoost
 * @brief Upgrade effect that increases the player's armor value.
 */
public class ArmorBoost extends BaseUpgradeEffect
{
    private final int armorBonus;

    public ArmorBoost(String id,String name,String description,UpgradeCategory category,int cost,int armorBonus)
    {
        super(id,name,description,category,cost);
        this.armorBonus=armorBonus;
    }

    /**
     * @brief Applies the armor upgrade to the player.
     *
     * @param player The player receiving the armor bonus.
     */
    @Override
    public void apply(Player player)
    {
        if(player==null)return;
        player.setArmor(player.getArmor()+armorBonus);
    }
}
