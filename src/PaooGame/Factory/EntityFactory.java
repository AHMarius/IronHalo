package PaooGame.Factory;

import PaooGame.Entities.Entity;
import PaooGame.Math.Vector2;
import PaooGame.Entities.EntityDefinition;
import PaooGame.Exceptions.Factory.InvalidEntityTypeException;
import PaooGame.Exceptions.Factory.MissingFactoryRegistrationException;
import PaooGame.Entities.EnemyCombatStats;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public class EntityFactory
{
    private static final Map<EntityType, Function<Vector2, Entity>> registry = new HashMap<>();

    public static void register(EntityType type, Function<Vector2, Entity> creator)
    {
        if(type==null||creator==null)
            throw new InvalidEntityTypeException("Cannot have a null entity factory.");
        registry.put(type,creator);
    }

    // runtime spawning (Gun, AI, etc.)
    public static Entity create(EntityType type, float x, float y)
    {
        if(type==null)
            throw new InvalidEntityTypeException("Cannot create a null type entity.");
        Function<Vector2, Entity> creator = registry.get(type);

        if (creator == null)
            throw new MissingFactoryRegistrationException("No factory registered for " + type);

        return creator.apply(new Vector2(x, y));
    }

    // DB / scene spawning
    public static Entity create(EntityDefinition def, Vector2 position)
    {
        if(def==null)
            throw new InvalidEntityTypeException("Cannot create an entity from a null definition.");
        EntityType type = def.getType();

        if(type==null)
            throw new InvalidEntityTypeException("Cannot create a null type entity.");
        Function<Vector2, Entity> creator = registry.get(type);
        if(creator==null)
            throw new MissingFactoryRegistrationException("No factory registered for " + type);
        Entity entity=creator.apply(position);
        if (def.getSpriteId()!=null&&!def.getSpriteId().isBlank())
            entity.setSprite(def.getSpriteId());
        if(entity instanceof EnemyCombatStats)
        {
            int maxHealth=def.getHealth()>0 ? (int)def.getHealth(): entity.getMaxHealth();
            float moveSpeed=def.getMoveSpeed()>0 ? def.getMoveSpeed(): 1.0f;
            int projectileDamage=def.getDamage()>0 ? def.getDamage(): ((EnemyCombatStats)entity).getProjectileDamage();
            ((EnemyCombatStats)entity).setCombatStats(maxHealth,moveSpeed,projectileDamage);
        }
        else if(def.getHealth()>0)
        {
            entity.setMaxHealth((int)def.getHealth());
            entity.setHealth((int)def.getHealth());
        }
        return entity;
    }
}