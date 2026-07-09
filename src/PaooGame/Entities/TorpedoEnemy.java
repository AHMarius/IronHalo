package PaooGame.Entities;

import PaooGame.AI.DecisionLayer.EnemyStateMachine;
import PaooGame.AI.IntegrationLayer.*;
import PaooGame.AI.MovementLayer.*;
import PaooGame.Math.Vector2;
import PaooGame.Physics.*;
import PaooGame.Physics.colliders.BoxCollider;
import PaooGame.Physics.shapes.BoxShape;
import PaooGame.Weapons.Gun;
import PaooGame.Weapons.WeaponHolder;
import PaooGame.Managers.EntityManager;

import java.awt.*;

public class TorpedoEnemy extends Entity implements Ship, EnemySkin, Enemy, Damageable, EnemyCombatStats
{

    private float               moveSpeed;
    private static final float  SHOOT_ANIMATION_TIME = 0.2f;
    private float               shootAnimationTimer;
    private static final String BASE_SPRITE_ID="torpedo";
    private final WeaponHolder  weaponHolder=new WeaponHolder();
    private boolean             dying=false;
    private boolean             explosionDamageApplied=false;
    private static final float  EXPLOSION_TRIGGER_DISTANCE=70.0f;
    private static final float  EXPLOSION_DAMAGE_RADIUS=90.0f;
    private int                 explosionDamage=25;
    private int                 projectileDamage=12;
    private int                 contactDamage=25;
    private int                 rewardValue=110;
    private final Player        targetPlayer;

    public TorpedoEnemy(Transform transform,
                        BehaviorProfile behaviorProfile,
                        AIContextFactory contextFactory,
                        AIBehavior seek,
                        AIBehavior hide,
                        AIBehavior swarm,
                        AIBehavior support,
                        AIBehavior kamikaze,
                        GdxLocation dynamicTarget,
                        Player targetPlayer) {

        super("TorpedoEnemy", "torpedo", transform);
        this.targetPlayer = targetPlayer;
        this.size = new Vector2(32, 32);
        this.behaviorProfile = behaviorProfile;
        this.moveSpeed = behaviorProfile.getSpeed();

        this.health = 80;
        this.maxHealth = 80;

        initializePhysics();
        initializeCollider();

        MovementModule movementModule = new MovementModule(this);
        movementModule.setTargetLocation(dynamicTarget);

        EnemyStateMachine stateMachine = new EnemyStateMachine();

        EnemyBrain brain = new EnemyBrain(
                stateMachine,
                movementModule,
                seek,
                hide,
                swarm,
                support,
                kamikaze,
                this::shoot
        );

        this.aiComponent = new AIComponent(this, brain, contextFactory);

        weaponHolder.setWeapon(new Gun(
                0.9f,        // cooldown
                1.0f,        // damage multiplier
                1600.0f,     // projectile speed
                2200.0f,     // range
                0.0f,        // recoil
                "projectile_enemy_torpedo",
                "torpedo1",
                0.0f,
                0.0f
        ));

        PhysicsWorld.getInstance().addEntity(this);

        applySkinTier(1);
    }

    private void initializePhysics() {
        rigidBody = new RigidBody();
        rigidBody.setMass(12.0f);
        rigidBody.setLiniearDamping(0.6f);
        rigidBody.setAngularDamping(0.3f);

        if (transform != null && transform.scale != null) {
            rigidBody.setInertia(rigidBody.computeInertia(transform));
        }
    }

    private void initializeCollider() {
        Vector2 halfExtents = new Vector2(size.x / 2, size.y / 2);
        BoxShape shape = new BoxShape(halfExtents);
        collider = new BoxCollider(this, shape, false);
    }

    @Override
    public void update()
    {
        if (dying)
        {
            setDead(true);
            setMoving(false);
            setShooting(false);
            if(rigidBody!=null)
                rigidBody.setVelocity(new Vector2(0,0));
            if(spriteRenderer==null||spriteRenderer.isDeathAnimationFinished())
                removeFromWorld();
            return;
        }
        if(health<=0)
        {
            startDeathAnimation();
            return;
        }
        checkKamikazeProximity();
        if(dying)
            return;
        if(shootAnimationTimer>0.0f)
            shootAnimationTimer=Math.max(0.0f,shootAnimationTimer-Time.getDeltaTime());
        if (aiComponent!=null)
            aiComponent.update();
        boolean moving=rigidBody!=null&&rigidBody.getVelocity().length()>5f;
        if(rigidBody!=null&&transform!=null)
        {
            Vector2 v=rigidBody.getVelocity();
            if(v.length()>0.001f)
                transform.rotation=(float)Math.atan2(v.y,v.x)+(float)Math.toRadians(90);
        }
        setMoving(moving);
        setShooting(shootAnimationTimer>0.0f);
        weaponHolder.update();
    }

    @Override
    public void render(Graphics g) {

        if (!active || transform == null)
            return;

        if (spriteRenderer != null) {
            spriteRenderer.setState(moving, shooting, dead);
            spriteRenderer.render(g, transform);
        }
    }

    @Override
    public void shoot() {

        if (!active || dead)
            return;

        shootAnimationTimer = SHOOT_ANIMATION_TIME;
        setShooting(true);
        weaponHolder.use(this);
    }

    @Override
    public void rotate(float rotation) {
        if (transform != null)
            transform.rotation += rotation;
    }

    public void move(Vector2 direction) {
        if (rigidBody == null || direction == null)
            return;

        rigidBody.setVelocity(
                direction.normalize().scale(moveSpeed * 100f)
        );
    }

    public float getMoveSpeed() {
        return moveSpeed;
    }

    public void setMoveSpeed(float moveSpeed) {
        this.moveSpeed = moveSpeed;
    }

    @Override
    public void applySkinTier(int tier)
    {
        setSprite(BASE_SPRITE_ID + tier);
    }

    public float getExplosionTriggerDistance()
    {
        return EXPLOSION_TRIGGER_DISTANCE;
    }

    public void triggerKamikazeExplosion(Player player)
    {
        if(dying||dead)
            return;
        startDeathAnimation();
        if (!explosionDamageApplied&&player!=null&&player.getTransform()!=null&&transform!=null)
        {
            float distance=player.getTransform().position.copy().sub(transform.position).length();
            if (distance<=EXPLOSION_DAMAGE_RADIUS)
                player.applyIncomingDamage(explosionDamage);
            explosionDamageApplied=true;
        }
    }

    private void startDeathAnimation()
    {
        dying=true;
        setDead(true);
        setMoving(false);
        setShooting(false);
        if(rigidBody!=null)
            rigidBody.setVelocity(new Vector2(0,0));
        if (collider!=null)
            collider.setEnabled(false);
    }

    private void removeFromWorld()
    {
        active=false;
        PhysicsWorld.getInstance().removeEntity(this);
        EntityManager.getInstance().removeEntity(this);
    }

    @Override
    public void onCollisionEnter(Entity other)
    {
        if(other instanceof Player)
            triggerKamikazeExplosion((Player)other);
    }

    private void checkKamikazeProximity()
    {
        if(targetPlayer==null||!targetPlayer.isActive()||targetPlayer.getTransform()==null||transform==null)
            return;
        float distance=targetPlayer.getTransform().position.copy().sub(transform.position).length();
        if(distance<=EXPLOSION_TRIGGER_DISTANCE)
            triggerKamikazeExplosion(targetPlayer);
    }

    @Override
    public void onCollisionStay(Entity other)
    {
        if(other instanceof Player)
            triggerKamikazeExplosion((Player)other);
    }

    @Override
    public void applyDamage(int damage)
    {
        if(damage<=0||dying||dead)
            return;
        health-=damage;
        if(health<=0)
        {
            health=0;
            startDeathAnimation();
        }
    }

    @Override
    public boolean getKilled()
    {
        return health<=0||dying;
    }

    @Override
    public int getContactDamage()
    {
        return contactDamage;
    }

    @Override
    public void takeDamage(int damage)
    {
        applyDamage(damage);
    }

    @Override
    public int getRewardValue()
    {
        return rewardValue;
    }

    @Override
    public int getProjectileDamage()
    {
        return projectileDamage;
    }

    @Override
    public void setCombatStats(int maxHealth,float moveSpeed,int projectileDamage)
    {
        this.maxHealth=Math.max(1,maxHealth);
        this.health=this.maxHealth;
        this.moveSpeed=Math.max(0.1f,moveSpeed);
        this.projectileDamage=Math.max(1,projectileDamage);
        if(this.projectileDamage<=12)
        {
            this.contactDamage=25;
            this.explosionDamage=25;
            this.rewardValue=110;
        }
        else if(this.projectileDamage<=16)
        {
            this.contactDamage=35;
            this.explosionDamage=35;
            this.rewardValue=135;
        }
        else
        {
            this.contactDamage=45;
            this.explosionDamage=45;
            this.rewardValue=170;
        }
    }
}