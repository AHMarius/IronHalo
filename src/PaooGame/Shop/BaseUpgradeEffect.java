package PaooGame.Shop;

import PaooGame.Entities.Player;
/**
 * @class BaseUpgradeEffect
 * @brief Abstract base class for all upgrade effects.
 *
 * This class stores the common data shared by all upgrades,
 * such as identifier, name, description, category, and cost.
 */
public abstract class BaseUpgradeEffect implements UpgradeEffect
{
    protected final String id;
    protected final String name;
    protected final String description;
    protected final UpgradeCategory category;
    protected final int cost;

    public BaseUpgradeEffect(String id,String name,String description,UpgradeCategory category,int cost)
    {
        this.id=id;
        this.name=name;
        this.description=description;
        this.category=category;
        this.cost=cost;
    }

    @Override
    public int getCost()
    {
        return this.cost;
    }

    @Override
    public int getCost(Player player)
    {
        return this.cost;
    }

    @Override
    public String getName()
    {
        return this.name;
    }

    @Override
    public String getID()
    {
        return this.id;
    }

    @Override
    public String getDescription()
    {
        return this.description;
    }

    @Override
    public UpgradeCategory getCategory()
    {
        return this.category;
    }

    @Override
    public boolean isRepeatable()
    {
        return false;
    }
}
