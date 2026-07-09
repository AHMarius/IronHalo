package PaooGame.Entities;

import PaooGame.Managers.EntityManager;
import PaooGame.Math.Vector2;
import PaooGame.Physics.PhysicsWorld;
import PaooGame.Physics.RigidBody;
import PaooGame.Physics.Time;
import PaooGame.Physics.Transform;
import PaooGame.Physics.colliders.BoxCollider;
import PaooGame.Physics.shapes.BoxShape;
import java.awt.*;

public class Asteroid extends Entity implements Damageable
{
    private final int   asteroidLevel;
    private final float despawnY;
    private final float startX;
    private final float phase;
    private float       fallSpeed;
    private float       driftAmplitude;
    private float       driftSpeed;
    private float       rotationSpeed;
    private float       elapsed;
    private int         contactDamage;
    private int         rewardResources;
    private boolean     destroyed;
    private boolean     destroyedByPlayer;
    private boolean     rewardClaimed;

    public Asteroid(Transform transform,int asteroidLevel,float despawnY)
    {
        super("Asteroid","asteroid",transform);

        this.asteroidLevel = Math.max(1, Math.min(3, asteroidLevel));
        this.despawnY = despawnY;
        this.startX = transform.position.x;
        this.phase = (float)(Math.random() * Math.PI * 2.0);

        initializePhysics();

        PhysicsWorld.getInstance().addEntity(this);

        configureByLevel(this.asteroidLevel);
        initializeCollider();

        setSprite("asteroid" + this.asteroidLevel);
        setMoving(true);
    }

    private void configureByLevel(int level)
    {
        this.maxHealth=30+(level-1)*35;
        this.health=this.maxHealth;
        this.fallSpeed=55.0f+(level-1)*18.0f;
        this.driftAmplitude=16.0f+level*4.0f;
        this.driftSpeed=1.0f+level*0.25f;
        this.rotationSpeed=0.35f+level*0.08f;
        this.contactDamage=10+level*6;
        this.rewardResources=level;
        this.size=new Vector2(70,70);
    }

    private void initializeCollider()
    {
        Vector2 half=new Vector2(size.x/2.0f,size.y/2.0f);
        BoxShape shape=new BoxShape(half);
        this.collider=new BoxCollider(this,shape,false);
    }

    @Override
    public void update()
    {
        if(!active)
            return;
        if(destroyed)
        {
            setMoving(false);
            setShooting(false);
            setDead(true);
            if(spriteRenderer==null||spriteRenderer.isDeathAnimationFinished())
                removeFromWorld();
            return;
        }
        elapsed+=Time.getDeltaTime();
        transform.position.y+=fallSpeed*Time.getDeltaTime();
        transform.position.x=startX+(float)Math.sin(elapsed*driftSpeed+phase)*driftAmplitude;
        transform.rotation+=rotationSpeed*Time.getDeltaTime();
        setMoving(true);
        setShooting(false);
        setDead(false);
        if(transform.position.y>despawnY)
            removeFromWorld();
    }

    @Override
    public void render(Graphics g)
    {
        if(!active||transform==null)
            return;
        if(spriteRenderer!=null)
        {
            spriteRenderer.setState(moving,shooting,dead);
            spriteRenderer.render(g,transform);
        }
        else
        {
            g.setColor(Color.GRAY);
            g.fillOval((int)transform.position.x-35,(int)transform.position.y-35,70,70);
        }
    }

    @Override
    public void applyDamage(int damage)
    {
        if(damage<= 0||destroyed)
            return;
        health=Math.max(0,health-damage);
        if(health<=0)
            destroy(true);
    }

    @Override
    public boolean getKilled()
    {
        return destroyed;
    }

    @Override
    public void onCollisionEnter(Entity other)
    {
        if(destroyed)
            return;
        if(other instanceof Player)
        {
            ((Player)other).applyIncomingDamage(contactDamage);
            destroy(false);
        }
    }

    private void destroy(boolean byPlayer)
    {
        destroyed=true;
        destroyedByPlayer=byPlayer;
        setDead(true);
        setMoving(false);
        setShooting(false);
        if(collider!=null)
            collider.setEnabled(false);
        if(rigidBody!=null)
            rigidBody.setVelocity(new Vector2(0,0));
    }

    private void removeFromWorld()
    {
        active=false;
        PhysicsWorld.getInstance().removeEntity(this);
        EntityManager.getInstance().removeEntity(this);
    }

    public boolean shouldRewardPlayer()
    {
        return destroyedByPlayer&&!rewardClaimed;
    }

    public void markRewardClaimed()
    {
        rewardClaimed=true;
    }

    public int getRewardResources()
    {
        return rewardResources;
    }

    public int getAsteroidLevel()
    {
        return asteroidLevel;
    }

    public void setFallSpeed(float fallSpeed)
    {
        if(fallSpeed>0.0f)
            this.fallSpeed=fallSpeed;
    }

    public void setContactDamage(int contactDamage)
    {
        if(contactDamage>=0)
            this.contactDamage=contactDamage;
    }

    public void setRewardResources(int rewardResources)
    {
        if(rewardResources>0)
            this.rewardResources=rewardResources;
    }
    private void initializePhysics()
    {
        rigidBody = new RigidBody();

        rigidBody.setMass(5.0f + asteroidLevel * 2.0f);
        rigidBody.setLiniearDamping(0.1f);
        rigidBody.setAngularDamping(0.05f);
        rigidBody.setVelocity(new Vector2(0, fallSpeed));

        if (transform != null && transform.scale != null)
        {
            rigidBody.computeInertia(transform);
        }
    }
}
