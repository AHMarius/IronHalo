package PaooGame.Shop;

import PaooGame.Entities.Player;
import PaooGame.Graphics.MainShipEngineId;

public class EngineUpgrade extends SpeedBoost
{
    private final MainShipEngineId engineId;

    public EngineUpgrade(String id,String name,String description,UpgradeCategory category,int cost,float speedBonus,MainShipEngineId engineId)
    {
        super(id,name,description,category,cost,speedBonus);
        this.engineId=engineId;
    }

    @Override
    public void apply(Player player)
    {
        if(player==null)
            return;
        super.apply(player);
        player.setMainShipEngineId(engineId);
    }
}
