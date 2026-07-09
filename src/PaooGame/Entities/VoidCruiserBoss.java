package PaooGame.Entities;

import PaooGame.Managers.EntityManager;
import PaooGame.Math.Vector2;
import PaooGame.Physics.PhysicsWorld;
import PaooGame.Physics.Time;
import PaooGame.Physics.Transform;

public class VoidCruiserBoss extends Boss
{
    private float homingTimer=3.5f;

    public VoidCruiserBoss(Transform transform)
    {
        super("Void Cruiser",BossId.VOID_CRUISER,BossType.HYBRID,transform,1500,45,1600,10,"void_cruiser");
    }

    @Override
    public void updateAI(Player player,EntityManager entityManager,PhysicsWorld physicsWorld)
    {
        super.updateAI(player,entityManager,physicsWorld);
        homingTimer-=Time.getDeltaTime();
        if(homingTimer<=0.0f&&player!=null)
        {
            Vector2 direction=player.getTransform().position.copy().sub(getTransform().position).normalize();
            Transform torpedoTransform=new Transform();
            torpedoTransform.position=getTransform().position.copy().add(direction.copy().scale(55));
            torpedoTransform.scale=new Vector2(28,28);
            torpedoTransform.rotation=0.0f;
            HomingProjectile torpedo=new HomingProjectile("Void Torpedo","enemy_projectile",torpedoTransform,direction.copy().scale(190.0f),35,7.0f,player,155.0f);
            torpedo.setSprite("projectile");
            entityManager.addEntity(torpedo);
            physicsWorld.addInitialEntity(torpedo);
            homingTimer=getHealth()<getMaxHealth()*0.35f ? 2.1f: 3.4f;
        }
    }
}