package PaooGame.Entities;

import PaooGame.Exceptions.Gameplay.InvalidEntityStateException;
import PaooGame.Managers.EntityManager;
import PaooGame.Math.Vector2;
import PaooGame.Physics.PhysicsWorld;
import PaooGame.Physics.Time;
import PaooGame.Physics.colliders.BoxCollider;
import PaooGame.Physics.shapes.BoxShape;
import PaooGame.Physics.RigidBody;
import PaooGame.Physics.Transform;
import java.awt.*;

/**
 * @class Boss
 * @brief Represents a boss enemy entity.
 *
 * A boss is a stronger enemy that has a specific type, health, contact damage
 * and reward value. It can be damaged and becomes inactive when defeated.
 */
public class Boss extends Entity implements Ship,Enemy,Damageable
{
    private final BossId        bossId;
    private final BossType      bossType;
    private int                 health;
    private final int           maxHealth;
    private final int           contactDamage;
    private final int           rewardResources;
    private final int           rewardCredits;
    private boolean             rewardClaimed;
    private float               attackTimer;
    private float               movementTimer;
    private static final float  BOSS_SHOOT_ANIMATION_TIME=0.45f;
    private float               shootAnimationTimer;
    private boolean             deathAnimationCompleted;
    private boolean             arenaBoundsEnabled;
    private float               arenaLeft;
    private float               arenaTop;
    private float               arenaRight;
    private float               arenaBottom;
    private static final float  ARENA_TELEPORT_PADDING=12.0f;

    /**
     * @brief Constructs a boss entity.
     * @param name Boss name.
     * @param bossType Type of the boss.
     * @param transform Initial transform of the boss.
     */
    public Boss(String name,BossId bossId,BossType bossType,Transform transform,int maxHealth, int contactDamage, int rewardCredits, int rewardResources,String spriteId)
    {
        super(name,"boss",transform);
        if(bossId==null||bossType==null||transform==null)
            throw new InvalidEntityStateException("Boss cannot be null!");

        if(maxHealth<=0||contactDamage<0||rewardCredits<0||rewardResources<0)
            throw new InvalidEntityStateException("Boss stats must be valid for "+name+"!");
        this.bossId=bossId;
        this.bossType=bossType;
        this.maxHealth=maxHealth;
        this.health=maxHealth;
        this.contactDamage=contactDamage;
        this.rewardResources=rewardResources;
        this.rewardCredits=rewardCredits;
        this.rewardClaimed=false;
        this.attackTimer=1.0f;
        this.movementTimer=0.0f;
        this.arenaBoundsEnabled=false;
        this.arenaLeft=0.0f;
        this.arenaTop=0.0f;
        this.arenaRight=0.0f;
        this.arenaBottom=0.0f;
        this.shootAnimationTimer=0.0f;
        this.deathAnimationCompleted=false;
        this.rigidBody=new RigidBody();
        this.rigidBody.setMass(80.0f);
        this.rigidBody.setLiniearDamping(0.9f);

        Vector2 half=new Vector2(transform.scale.x/2.0f,transform.scale.y/2.0f);
        this.collider=new BoxCollider(this,new BoxShape(half),false);
        if(spriteId!=null&&!spriteId.isBlank())
            setSprite(spriteId);
    }

    public Boss(String name,BossType bossType,Transform transform)
    {
        this(name,BossId.HALO_CRUISER,bossType,transform,350,20,400,3,null);
    }
    /**
     * @brief Returns the default maximum health for a boss type.
     * @param type Boss type.
     * @return Default maximum health value.
     */
    private int getDefaultMaxHealth(BossType type)
    {
        switch(type)
        {
            case MELEE:
                return 250;
            case RANGED:
                return 300;
            case HYBRID:
                return 400;
            default:
                return 250;
        }
    }

    /**
     * @brief Returns the default contact damage for a boss type.
     * @param type Boss type.
     * @return Default contact damage value.
     */
    private int getDefaultContactDamage(BossType type)
    {
        switch(type)
        {
            case MELEE:
                return 25;
            case RANGED:
                return 15;
            case HYBRID:
                return 30;
            default:
                return 15;
        }
    }

    /**
     * @brief Returns the default reward value for a boss type.
     * @param type Boss type.
     * @return Default reward value.
     */
    private int getDefaultRewardValue(BossType type)
    {
        switch(type)
        {
            case MELEE:
                return 200;
            case RANGED:
                return 250;
            case HYBRID:
                return 350;
            default:
                return 200;
        }
    }

    /**
     * @brief Updates the boss state. If health reaches zero, the boss becomes inactive.
     */
    @Override
    public void update()
    {
        if(deathAnimationCompleted)
            return;
        if(health<=0)
        {
            startDeathAnimation();
            return;
        }
        if(dead)
            return;
        if(shootAnimationTimer>0.0f)
            shootAnimationTimer=Math.max(0.0f,shootAnimationTimer-Time.getDeltaTime());
        setMoving(true);
        setShooting(shootAnimationTimer>0.0f);
        setDead(false);
    }

    public void updateAI(Player player,EntityManager entityManager,PhysicsWorld physicsWorld)
    {
        if(!active||dead||player==null||entityManager==null||physicsWorld==null)
            return;
        teleportIfAtArenaEdge();
        float dt=Time.getDeltaTime();
        movementTimer+=dt;
        if(transform==null||player.getTransform()==null)
            return;
        Vector2 toPlayer=player.getTransform().position.copy().sub(transform.position);
        float distanceToPlayer=toPlayer.length();
        if(distanceToPlayer<=0.0001f)
            return;
        Vector2 directionToPlayer=toPlayer.normalize();
        rotate((float)Math.atan2(directionToPlayer.y,directionToPlayer.x)+(float)Math.toRadians(90));
        transform.position.y+=Math.sin(movementTimer*1.5f)*0.7f;
        if(distanceToPlayer>900.0f)
            return;
        attackTimer-=dt;
        if(attackTimer<=0.0f)
        {
            spawnBasicShot(player,entityManager,physicsWorld);
            attackTimer=getAttackCooldown();
        }
    }

    protected float getAttackCooldown()
    {
        switch(bossId)
        {
            case HALO_CRUISER:
                return health < maxHealth * 0.35f ? 0.85f : 1.25f;
            case FRACTURE_DREADNOUGHT:
                return health < maxHealth * 0.35f ? 1.0f : 1.55f;
            case VOID_CRUISER:
                return health < maxHealth * 0.35f ? 0.75f : 1.1f;
            default:
                return 1.25f;
        }
    }

    protected void spawnBasicShot(Player player,EntityManager entityManager,PhysicsWorld physicsWorld)
    {
        if(player==null||player.getTransform()==null||transform==null)
            return;
        Vector2 toPlayer=player.getTransform().position.copy().sub(transform.position);
        if(toPlayer.length()<=0.0001f)
            return;
        Vector2 direction=toPlayer.normalize();
        float spawnDistance=Math.max(transform.scale.x,transform.scale.y)*0.55f+12.0f;
        Vector2 projectilePosition=transform.position.copy().add(direction.copy().scale(spawnDistance));
        Transform projectileTransform=new Transform();
        projectileTransform.position=projectilePosition;
        projectileTransform.scale=new Vector2(24,24);
        projectileTransform.rotation=(float)Math.atan2(direction.y,direction.x)+(float)Math.toRadians(90);
        EnemyProjectile projectile=new EnemyProjectile(name+" Shot","enemy_projectile",projectileTransform,direction.copy().scale(260.0f),getProjectileDamage(),4.0f,player);
        projectile.setSprite("projectile");
        entityManager.addEntity(projectile);
        physicsWorld.addInitialEntity(projectile);
        shootAnimationTimer=BOSS_SHOOT_ANIMATION_TIME;
        setShooting(true);
    }

    /**
     * @brief Renders the boss on the screen.
     * @param graphics Graphics context used for drawing.
     */
    @Override
    public void render(Graphics graphics)
    {
        if((!active&&!dead)||deathAnimationCompleted||transform==null||graphics==null)
            return;
        if(spriteRenderer!=null&&spriteRenderer.getDefinition()!=null)
        {
            spriteRenderer.setState(moving,shooting,dead);
            spriteRenderer.render(graphics,transform);
            if(dead&&spriteRenderer.isDeathAnimationFinished())
            {
                deathAnimationCompleted=true;
                active=false;
                if(collider!=null)
                    collider.setEnabled(false);
                if(rigidBody!=null)
                    rigidBody.setVelocity(new Vector2(0,0));
                PhysicsWorld.getInstance().removeEntity(this);
                return;
            }
        }
        else
        {
            graphics.setColor(Color.MAGENTA);
            graphics.fillRect((int)transform.position.x-40,(int)transform.position.y-40,80,80);
        }
        if(!dead)
        {
            graphics.setColor(Color.WHITE);
            graphics.setFont(new Font("Arial",Font.BOLD,13));
            graphics.drawString(name,(int)transform.position.x-55,(int)transform.position.y-58);
        }
    }

    @Override
    public void shoot()
    {
        // projectile spawning will be added when the attack system is connected
    }

    /**
     * @brief Rotates the boss entity.
     * @param rotation New rotation value.
     * @param rotation Rotation speed.
     */
    @Override
    public void rotate(float rotation)
    {
        if(transform!=null)
            transform.rotation=rotation;
    }

    /**
     * @brief Returns the damage dealt by contact with the boss.
     * @return Contact damage value.
     */
    @Override
    public int getContactDamage()
    {
        return contactDamage;
    }

    /**
     * @brief Applies incoming damage to the boss.
     * @param damage Damage amount.
     */
    @Override
    public void takeDamage(int damage)
    {
        applyDamage(damage);
    }

    /**
     * @brief Returns the reward value of the boss.
     * @return Reward value given after defeating the boss.
     */
    @Override
    public int getRewardValue()
    {
        return rewardCredits;
    }

    public int getRewardCredits()
    {
        return rewardCredits;
    }

    public int getRewardResources()
    {
        return rewardResources;
    }

    public boolean isRewardClaimed()
    {
        return rewardClaimed;
    }

    public void markRewardClaimed()
    {
        rewardClaimed=true;
    }

    /**
     * @brief Reduces boss health by a damage amount.
     * @param damage Damage amount that will be applied.
     */
    @Override
    public void applyDamage(int damage)
    {
        if(damage<=0||!active||dead)
            return;
        health-=damage;
        if(health<=0)
        {
            health=0;
            startDeathAnimation();
        }
    }

    /**
     * @brief Checks whether the boss has been defeated.
     * @return True if the boss health is zero or below, false otherwise.
     */
    @Override
    public boolean getKilled()
    {
        return health<=0;
    }

    public BossType getBossType()
    {
        return bossType;
    }

    public BossId getBossId()
    {
        return bossId;
    }
    /**
     * @brief Returns the current boss health.
     * @return Current health value.
     */
    public int getHealth()
    {
        return health;
    }

    public int getMaxHealth()
    {
        return maxHealth;
    }

    @Override
    public void setHealth(int health)
    {
        this.health=Math.max(0,Math.min(health,maxHealth));
        if(this.health==0)
            startDeathAnimation();
    }

    private void startDeathAnimation()
    {
        if(dead)
            return;
        dead=true;
        active=true;
        moving=false;
        shooting=false;
        shootAnimationTimer=0.0f;
        if(collider!=null)
            collider.setEnabled(false);
        if(rigidBody!=null)
            rigidBody.setVelocity(new Vector2(0,0));
        setMoving(false);
        setShooting(false);
        setDead(true);
    }

    public void setArenaBounds(float left,float top,float right,float bottom)
    {
        if(right<=left||bottom<=top)
        {
            arenaBoundsEnabled=false;
            return;
        }
        arenaLeft=left;
        arenaTop=top;
        arenaRight=right;
        arenaBottom=bottom;
        arenaBoundsEnabled=true;
    }

    private void teleportToArenaCenter()
    {
        if(transform==null||transform.position==null)
            return;
        transform.position.x=(arenaLeft+arenaRight)/2.0f;
        transform.position.y=(arenaTop+arenaBottom)/2.0f;
        if(rigidBody!=null)
            rigidBody.setVelocity(new Vector2(0,0));
    }

    private void teleportIfAtArenaEdge()
    {
        if(!arenaBoundsEnabled||transform==null||transform.position==null||transform.scale==null)
            return;
        if(dead)
            return;
        float halfWidth=transform.scale.x/2.0f;
        float halfHeight=transform.scale.y/2.0f;
        float minX=arenaLeft+halfWidth+ARENA_TELEPORT_PADDING;
        float maxX=arenaRight-halfWidth-ARENA_TELEPORT_PADDING;
        float minY=arenaTop+halfHeight+ARENA_TELEPORT_PADDING;
        float maxY=arenaBottom-halfHeight-ARENA_TELEPORT_PADDING;
        boolean outsideLeft=transform.position.x<=minX;
        boolean outsideRight=transform.position.x>=maxX;
        boolean outsideTop=transform.position.y<=minY;
        boolean outsideBottom=transform.position.y>=maxY;
        if(outsideLeft||outsideRight||outsideTop||outsideBottom)
            teleportToArenaCenter();
    }

    protected int getProjectileDamage()
    {
        switch(bossId)
        {
            case HALO_CRUISER:
                return 12;
            case FRACTURE_DREADNOUGHT:
                return 18;
            case VOID_CRUISER:
                return 24;
            default:
                return Math.max(8,contactDamage/2);
        }
    }
}