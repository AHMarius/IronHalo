package PaooGame.Shop;

import PaooGame.Exceptions.Shop.InvalidUpgradeException;
import PaooGame.Weapons.WeaponId;
import PaooGame.Graphics.MainShipEngineId;
import java.util.*;

/**
 * @class UpgradeCatalog
 * @brief Stores and provides access to all available shop upgrades.
 *
 * This class initializes the list of upgrades and allows retrieving
 * either the full collection or only the upgrades from a given category.
 */
public class UpgradeCatalog
{
    private final Map<Integer,List<UpgradeEffect>> upgradesByTier;
    private int currentTier;

    public UpgradeCatalog()
    {
        upgradesByTier=new HashMap<>();
        currentTier=1;
        loadTierOne();
        loadTierTwo();
        loadTierThree();
    }

    public void setTier(int tier)
    {
        if(!upgradesByTier.containsKey(tier))
            throw new InvalidUpgradeException("Invalid shop tier: "+ tier);
        currentTier=tier;
    }

    public int getCurrentTier()
    {
        return currentTier;
    }

    /**
     * @brief Returns all available upgrades.
     * The returned list is unmodifiable to prevent external changes.
     * @return The list of all available upgrades.
     */
    public List<UpgradeEffect> getAvailableUpgrades()
    {
        return Collections.unmodifiableList(upgradesByTier.get(currentTier));
    }

    /**
     * @brief Returns all upgrades belonging to a specific category.
     * @param category The category used for filtering upgrades.
     * @return A list containing the upgrades from the requested category.
     */
    public List<UpgradeEffect> getByCategory(UpgradeCategory category)
    {
        if(category==null)
            throw new InvalidUpgradeException("Upgrade category can't be null");
        List<UpgradeEffect> result=new ArrayList<>();
        for(UpgradeEffect effect: upgradesByTier.get(currentTier))
            if(effect.getCategory()==category)
                result.add(effect);
        return result;
    }

    private void loadTierOne()
    {
        List<UpgradeEffect> upgrades=new ArrayList<>();

        upgrades.add(new ArmorBoost("armor_t1_1","Light Plating","+6 armor",UpgradeCategory.ARMOR,90,6));
        upgrades.add(new ArmorBoost("armor_t1_2","Reinforced Plating","+8 armor",UpgradeCategory.ARMOR,150,8));
        upgrades.add(new ArmorBoost("armor_t1_3","Basic Shield","+10 armor",UpgradeCategory.ARMOR,220,10));

        upgrades.add(new DamageBoost("weapon_t1_1","Hollow Rounds","+3 damage",UpgradeCategory.WEAPONS,100,3));
        upgrades.add(new DamageBoost("weapon_t1_2","Auto Cannon Tuning","+5 damage",UpgradeCategory.WEAPONS,180,5));
        upgrades.add(new WeaponUnlock("weapon_t1_3","Big Space Gun","Unlock heavy cannon",UpgradeCategory.WEAPONS,320,WeaponId.BIG_SPACE_GUN));

        upgrades.add(new SpeedBoost("speed_t1_1","Soft Thruster","+0.15 speed",UpgradeCategory.SPEED,90,0.15f));
        upgrades.add(new SpeedBoost("speed_t1_2","Enhanced Engine","+0.20 speed",UpgradeCategory.SPEED,160,0.20f));
        upgrades.add(new EngineUpgrade("speed_t1_3","Supercharged Engine","+0.25 speed + engine skin",UpgradeCategory.SPEED,240,0.25f,MainShipEngineId.SUPERCHARGED_ENGINE));

        upgrades.add(new FuelBoost("fuel_refill_t1","Fill Tank","Refill missing fuel",UpgradeCategory.FUEL,FuelBoost.DEFAULT_COST_PER_UNIT));
        upgrades.add(new HealthBoost("health_refill_t1","Hull Repair","Repair damage",UpgradeCategory.HEALTH,HealthBoost.DEFAULT_COST_PER_UNIT));

        upgradesByTier.put(1,upgrades);
    }

    private void loadTierTwo()
    {
        List<UpgradeEffect> upgrades=new ArrayList<>();

        upgrades.add(new ArmorBoost("armor_t2_1","Enhanced Shield","+12 armor",UpgradeCategory.ARMOR,320,12));
        upgrades.add(new ArmorBoost("armor_t2_2","Alloy Plating","+14 armor",UpgradeCategory.ARMOR,460,14));
        upgrades.add(new ArmorBoost("armor_t2_3","Damage Absorber","+16 armor",UpgradeCategory.ARMOR,620,16));

        upgrades.add(new DamageBoost("weapon_t2_1","Plasma Cannon","+8 damage",UpgradeCategory.WEAPONS,350,8));
        upgrades.add(new DamageBoost("weapon_t2_2","Dual Blasters","+10 damage",UpgradeCategory.WEAPONS,520,10));
        upgrades.add(new WeaponUnlock("weapon_t2_3","Rocket Launcher","Unlock rockets",UpgradeCategory.WEAPONS,750,WeaponId.ROCKETS));

        upgrades.add(new SpeedBoost("speed_t2_1","Afterburner","+0.25 speed",UpgradeCategory.SPEED,330,0.25f));
        upgrades.add(new SpeedBoost("speed_t2_2","Vector Thrusters","+0.30 speed",UpgradeCategory.SPEED,470,0.30f));
        upgrades.add(new EngineUpgrade("speed_t2_3","Big Pulse Engine","+0.35 speed + engine skin",UpgradeCategory.SPEED,640,0.35f,MainShipEngineId.BIG_PULSE_ENGINE));

        upgrades.add(new FuelBoost("fuel_t2","Fill Tank","Refill missing fuel",UpgradeCategory.FUEL,FuelBoost.DEFAULT_COST_PER_UNIT));
        upgrades.add(new HealthBoost("health_t2","Hull Repair","Repair damage",UpgradeCategory.HEALTH,HealthBoost.DEFAULT_COST_PER_UNIT));

        upgradesByTier.put(2,upgrades);
    }

    private void loadTierThree()
    {
        List<UpgradeEffect> upgrades=new ArrayList<>();

        upgrades.add(new ArmorBoost("armor_t3_1","Quantum Hull","+18 armor",UpgradeCategory.ARMOR,750,18));
        upgrades.add(new ArmorBoost("armor_t3_2","Shield Matrix","+22 armor",UpgradeCategory.ARMOR,980,22));
        upgrades.add(new ArmorBoost("armor_t3_3","Reactive Armor","+25 armor",UpgradeCategory.ARMOR,1300,25));

        upgrades.add(new DamageBoost("weapon_t3_1","Nova Cannon","+12 damage",UpgradeCategory.WEAPONS,820,12));
        upgrades.add(new DamageBoost("weapon_t3_2","Railgun Core","+14 damage",UpgradeCategory.WEAPONS,1100,14));
        upgrades.add(new WeaponUnlock("weapon_t3_3","Zapper","Unlock electric shots",UpgradeCategory.WEAPONS,1450,WeaponId.ZAPPER));

        upgrades.add(new SpeedBoost("speed_t3_1","Warp Drive","+0.35 speed",UpgradeCategory.SPEED,760,0.35f));
        upgrades.add(new SpeedBoost("speed_t3_2","Combat Stabilizers","+0.45 speed",UpgradeCategory.SPEED,980,0.45f));
        upgrades.add(new EngineUpgrade("speed_t3_3","Burst Engine","+0.55 speed + engine skin",UpgradeCategory.SPEED,1250,0.55f,MainShipEngineId.BURST_ENGINE));

        upgrades.add(new HealthBoost("health_t3","Hull Repair","Repair damage",UpgradeCategory.HEALTH,HealthBoost.DEFAULT_COST_PER_UNIT));
        upgrades.add(new FuelBoost("fuel_t3","Fill Tank","Refill missing fuel",UpgradeCategory.FUEL,FuelBoost.DEFAULT_COST_PER_UNIT));

        upgradesByTier.put(3,upgrades);
    }
}
