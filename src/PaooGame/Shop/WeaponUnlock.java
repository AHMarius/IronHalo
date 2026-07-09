package PaooGame.Shop;

import PaooGame.Entities.Player;
import PaooGame.Weapons.WeaponId;

public class WeaponUnlock extends BaseUpgradeEffect
{
    private final WeaponId weaponId;
    public WeaponUnlock(String id,String name,String description,UpgradeCategory category,int cost,WeaponId weaponId)
    {
        super(id,name,description,category,cost);
        this.weaponId=weaponId;
    }
    @Override
    public void apply(Player player)
    {
        if(player==null||weaponId==null)
            return;
        player.unlockWeapon(weaponId);
    }
}