package PaooGame.Entities;

import PaooGame.Managers.EntityManager;
import PaooGame.Math.Vector2;
import PaooGame.Physics.PhysicsWorld;
import PaooGame.Physics.Time;
import PaooGame.Physics.Transform;
import java.awt.*;

public class EnemyProjectile extends Entity
{
    protected Vector2 velocity;
    protected int     damage;
    protected float   lifetime;
    protected Player  targetPlayer;
    protected float   hitRadius=26.0f;

    public EnemyProjectile(String name,String tag,Transform transform,Vector2 velocity,int damage,float lifetime,Player targetPlayer)
    {
        super(name,tag,transform);
        this.velocity=velocity;
        this.damage=Math.max(1,damage);
        this.lifetime=Math.max(0.1f,lifetime);
        this.targetPlayer=targetPlayer;
    }

    @Override
    public void update()
    {
        if(!active||transform==null)
            return;
        float dt=Time.getDeltaTime();
        lifetime-=dt;
        if(lifetime<=0.0f)
        {
            deactivate();
            return;
        }
        transform.position=transform.position.add(velocity.copy().scale(dt));
        if(velocity.length()>0.0001f)
            transform.rotation=(float)Math.atan2(velocity.y,velocity.x)+(float)Math.toRadians(90);
        if(targetPlayer!=null&&targetPlayer.isActive()&&targetPlayer.getTransform()!=null)
        {
            float distance=targetPlayer.getTransform().position.copy().sub(transform.position).length();
            if(distance<=hitRadius)
            {
                targetPlayer.applyIncomingDamage(damage);
                deactivate();
            }
        }
    }

    protected void deactivate()
    {
        active=false;
        PhysicsWorld.getInstance().removeEntity(this);
        EntityManager.getInstance().removeEntity(this);
    }

    @Override
    public void render(Graphics graphics)
    {
        if(!active||graphics==null||transform==null)
            return;

        if(spriteRenderer!=null&&spriteRenderer.getDefinition()!=null)
        {
            spriteRenderer.setState(true,false,false);
            spriteRenderer.render(graphics,transform);
        } else
        {
            graphics.setColor(Color.ORANGE);
            graphics.fillOval((int) transform.position.x-6,(int)transform.position.y-6,12,12);
        }
    }
}