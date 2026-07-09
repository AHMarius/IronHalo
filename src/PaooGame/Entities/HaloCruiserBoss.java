package PaooGame.Entities;

import PaooGame.Factory.EntityFactory;
import PaooGame.Factory.EntityType;
import PaooGame.Managers.EntityManager;
import PaooGame.Physics.PhysicsWorld;
import PaooGame.Physics.Time;
import PaooGame.Physics.Transform;
import java.util.ArrayList;
import java.util.List;

public class HaloCruiserBoss extends Boss
{
    private float summonTimer=8.0f;
    private final List<Entity> summonedScouts=new ArrayList<>();
    public HaloCruiserBoss(Transform transform)
    {
        super("Halo Cruiser",BossId.HALO_CRUISER,BossType.RANGED,transform,500,25,450,3,"halo_cruiser");
    }

    @Override
    public void updateAI(Player player,EntityManager entityManager,PhysicsWorld physicsWorld)
    {
        super.updateAI(player,entityManager,physicsWorld);
        summonedScouts.removeIf(scout -> scout==null||!scout.isActive());
        if(summonedScouts.size()>=2)
            return;
        summonTimer-=Time.getDeltaTime();
        if(summonTimer<=0.0f)
        {
            if(summonedScouts.size()<1)
                spawnScout(entityManager,physicsWorld,-85,-65);
            if(summonedScouts.size()<2)
                spawnScout(entityManager,physicsWorld,-85,65);
            summonTimer=9.0f;
        }
    }

    private void spawnScout(EntityManager entityManager,PhysicsWorld physicsWorld,float offsetX,float offsetY)
    {
        Entity scout=EntityFactory.create(EntityType.SCOUT,getTransform().position.x+offsetX,getTransform().position.y+offsetY);
        entityManager.addEntity(scout);
        summonedScouts.add(scout);
    }
}