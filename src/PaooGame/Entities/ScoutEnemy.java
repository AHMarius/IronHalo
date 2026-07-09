package PaooGame.Entities;

import PaooGame.AI.IntegrationLayer.*;
import PaooGame.AI.DecisionLayer.EnemyStateMachine;
import PaooGame.AI.MovementLayer.*;
import PaooGame.Math.Vector2;
import PaooGame.Physics.*;
import PaooGame.Physics.colliders.BoxCollider;
import PaooGame.Physics.shapes.BoxShape;
import PaooGame.Weapons.Gun;
import PaooGame.Weapons.WeaponHolder;

import java.awt.*;

public class ScoutEnemy extends Entity implements Ship, EnemySkin, Enemy, Damageable, EnemyCombatStats
{

    private float                   moveSpeed;
    private static final float      SHOOT_ANIMATION_TIME=0.2f;
    private float                   shootAnimationTimer;
    private static final String     BASE_SPRITE_ID="scout";
    private final WeaponHolder      weaponHolder=new WeaponHolder();
    private int                     projectileDamage=6;
    private int                     contactDamage=10;
    private int                     rewardValue=45;

    public ScoutEnemy(Transform transform,
                      BehaviorProfile behaviorProfile,
                      AIContextFactory contextFactory,
                      AIBehavior seek,
                      AIBehavior hide,
                      AIBehavior swarm,
                      AIBehavior support,
                      AIBehavior kamikaze,
                      GdxLocation dynamicTarget) {

        super("ScoutEnemy", "enemy", transform);

        this.size = new Vector2(32, 32);
        this.moveSpeed = behaviorProfile.getSpeed();

        this.health = 25;
        this.maxHealth = 25;
        this.behaviorProfile = behaviorProfile;

        initializePhysics();
        initializeCollider();

        weaponHolder.setWeapon(new Gun(
                0.9f,        // cooldown
                0.8f,        // damage multiplier
                1600.0f,     // projectile speed
                1800.0f,     // range
                5.0f,        // recoil
                "projectile_enemy_scout",
                "scout1",
                0.0f,
                0.0f
        ));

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

        PhysicsWorld.getInstance().addEntity(this);

        applySkinTier(1);
    }

    private void initializePhysics() {
        rigidBody = new RigidBody();
        rigidBody.setMass(5.0f);
        rigidBody.setLiniearDamping(0.4f);
        rigidBody.setAngularDamping(0.2f);

        if (transform != null && transform.scale != null) {
            rigidBody.setInertia(rigidBody.computeInertia(transform));
        }
    }

    private void initializeCollider() {
        Vector2 half = new Vector2(size.x / 2, size.y / 2);
        BoxShape shape = new BoxShape(half);
        this.collider = new BoxCollider(this, shape, false);
    }

    @Override
    public void update() {

        if (health <= 0) {
            setDead(true);
            setActive(false);
            return;
        }

        if (shootAnimationTimer > 0.0f) {
            shootAnimationTimer =
                    Math.max(0.0f, shootAnimationTimer - Time.getDeltaTime());
        }

        if (aiComponent != null) {
            aiComponent.update();
        }

        if (rigidBody != null && transform != null) {
            Vector2 v = rigidBody.getVelocity();

            if (v.length()*v.length() > 0.001f) {
                transform.rotation =
                        (float)Math.atan2(v.y, v.x) + (float)Math.toRadians(90);
            }
        }

        boolean moving = rigidBody != null &&
                rigidBody.getVelocity().length() > 5f;

        setMoving(moving);
        setShooting(shootAnimationTimer > 0.0f);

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

        Vector2 force = direction.normalize().scale(moveSpeed*5);
        rigidBody.addForce(force);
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
        setSprite(BASE_SPRITE_ID+tier);
    }

    @Override
    public void applyDamage(int damage)
    {
        if(damage<=0||dead)
            return;
        health-=damage;
        if(health<=0)
        {
            health=0;
            setDead(true);
            setActive(false);
            if(rigidBody!=null)
                rigidBody.setVelocity(new Vector2(0,0));
            if(collider!=null)
                collider.setEnabled(false);
        }
    }

    @Override
    public boolean getKilled()
    {
        return health<=0;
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
        if(this.projectileDamage<=6)
        {
            this.contactDamage=10;
            this.rewardValue=45;
        }
        else if(this.projectileDamage<=10)
        {
            this.contactDamage=14;
            this.rewardValue=60;
        }
        else
        {
            this.contactDamage=18;
            this.rewardValue=75;
        }
    }
}