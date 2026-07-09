package PaooGame.Entities;

import PaooGame.Math.Vector2;
import PaooGame.Physics.Time;
import PaooGame.Physics.Transform;

public class HomingProjectile extends EnemyProjectile
{
    private final float turnStrength;
    public HomingProjectile(String name,String tag,Transform transform,Vector2 velocity,int damage,float lifetime,Player targetPlayer,float turnStrength)
    {
        super(name,tag,transform,velocity,damage,lifetime,targetPlayer);
        this.turnStrength=turnStrength;
    }

    @Override
    public void update()
    {
        if(targetPlayer!=null&&targetPlayer.isActive())
        {
            Vector2 desired=targetPlayer.getTransform().position.copy().sub(transform.position).normalize().scale(velocity.length());
            float dt=Time.getDeltaTime();
            velocity=velocity.add(desired.sub(velocity).normalize().scale(turnStrength*dt));
        }
        super.update();
    }
}