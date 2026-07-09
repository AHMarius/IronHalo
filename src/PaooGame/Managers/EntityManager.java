package PaooGame.Managers;

import PaooGame.Entities.Entity;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class EntityManager
{
    private static final EntityManager instance = new EntityManager();

    private final List<Entity> entities;

    private EntityManager()
    {
        entities = new ArrayList<>();
    }

    public static EntityManager getInstance()
    {
        return instance;
    }

    public void setEntities(List<Entity> newEntities)
    {
        entities.clear();

        if(newEntities != null)
            entities.addAll(newEntities);
    }

    public void update()
    {
        List<Entity> snapshot = new ArrayList<>(entities);

        for(Entity e : snapshot)
            if(e.isActive())
                e.update();
    }

    public void render(Graphics g)
    {
        List<Entity> snapshot = new ArrayList<>(entities);

        for(Entity e : snapshot)
            if(e.isActive())
                e.render(g);
    }

    public List<Entity> getEntities()
    {
        return entities;
    }

    public void addEntity(Entity e)
    {
        if(e != null)
            entities.add(e);
    }
    public void removeEntity(Entity e)
    {
        if(e != null)
            entities.remove(e);
    }
}