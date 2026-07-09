package PaooGame.Weapons;

import PaooGame.Entities.Entity;
import PaooGame.Entities.Player;
import PaooGame.Entities.Projectile;
import PaooGame.Factory.EntityFactory;
import PaooGame.Factory.EntityType;
import PaooGame.Managers.EntityManager;
import PaooGame.Math.Vector2;
import PaooGame.Physics.PhysicsQuerySystem;
import PaooGame.Physics.PhysicsWorld;
import PaooGame.Physics.RaycastHit;
import PaooGame.Physics.Time;
import PaooGame.Entities.EnemyCombatStats;

/**
 * @class Gun
 * @brief Ranged weapon that fires projectiles using raycast targeting.
 * The Gun performs a raycast to determine hit location, spawns a projectile,
 * applies recoil to the user, and enforces a cooldown between shots
 */
public class Gun implements Weapon
{
    private final float     cooldown;
    private float           timer;
    private final float     range;
    private final float     projectileSpeed;
    private final float     damageMultiplier;
    private final float     recoilStrength;
    private final String    projectileSpriteId;
    private final String    playerSpriteId;
    private final float     splashRadius;
    private final float     splashDamageMultiplier;


    public Gun(float cooldown)
    {
        this(cooldown,1.0f,1800.0f,2000.0f,20.0f,"projectile_auto_cannon","player_auto_cannon",0.0f,0.0f);
    }

    public Gun(float cooldown,float damageMultiplier,float projectileSpeed,float range,float recoilStrength,String projectileSpriteId,String playerSpriteId,float splashRadius,float splashDamageMultiplier)
    {
        this.cooldown=cooldown;
        this.damageMultiplier=damageMultiplier;
        this.projectileSpeed=projectileSpeed;
        this.range=range;
        this.recoilStrength=recoilStrength;
        this.projectileSpriteId=projectileSpriteId;
        this.playerSpriteId=playerSpriteId;
        this.splashRadius=splashRadius;
        this.splashDamageMultiplier=splashDamageMultiplier;
        this.timer=0.0f;
    }

    /**
     * @param user Entity using the weapon.
     * @brief Attempts to use the weapon.
     * Fires a shot if cooldown allows.
     */
    @Override
    public void use(Entity user)
    {
        if(user==null||user.getTransform()==null||!canShoot())
            return;
        shoot(user);
        timer=cooldown;
    }

    /**
     * @param user Entity firing the gun.
     * @brief Executes the shooting logic.
     * Performs recoil, raycast targeting, and projectile spawning
     */
    private void shoot(Entity user)
    {
        recoil(user);
        Vector2 dir=getForward(user);
        Vector2 origin=user.getTransform().position.copy().add(dir.copy().scale(20f));
        PhysicsQuerySystem querySystem=PhysicsWorld.getInstance().getQuerySystem();
        RaycastHit hit=querySystem.raycast(origin,dir,range);
        Vector2 targetPoint;
        Entity targetEntity = null;

        if (hit != null) {
            targetPoint = hit.getPoint();
            targetEntity = hit.getEntity();
        } else {
            targetPoint = origin.copy().add(dir.scale(range));
        }

        Entity projectile = EntityFactory.create(EntityType.PROJECTILE, origin.x, origin.y);
        projectile.getTransform().rotation = user.getTransform().rotation;
        if(projectile instanceof Projectile)
        {
            Projectile p=(Projectile)projectile;
            p.setOwner(user);
            p.setProjectileSprite(projectileSpriteId);
            p.setSplash(splashRadius,splashDamageMultiplier);
            p.initTrajectory(origin,targetPoint,projectileSpeed,targetEntity,getFinalDamage(user));
        }
        PhysicsWorld.getInstance().addInitialEntity(projectile);
        EntityManager.getInstance().addEntity(projectile);
    }

    /**
     * @param user Entity whose direction is computed.
     * @return Normalized forward vector
     * @brief Computes forward direction based on entity rotation.
     */
    private Vector2 getForward(Entity user) {
        float angle = user.getTransform().rotation - (float)Math.toRadians(90);

        return new Vector2((float) Math.cos(angle), (float) Math.sin(angle)).normalize();
    }

    /**
     * @param user Entity receiving recoil.
     * @brief Applies recoil force to the user.
     * Pushes the entity backward when firing
     */
    private void recoil(Entity user)
    {
        if (user.getRigidBody() == null)
            return;
        Vector2 dir = getForward(user).scale(-recoilStrength);
        user.getRigidBody().addVelocity(dir);

    }

    private boolean canShoot() {
        return timer <= 0;
    }

    @Override
    public void update() {
        if (timer > 0.0f) {
            timer -= Time.getDeltaTime();
        }
    }

    protected int getFinalDamage(Entity user)
    {
        if(user instanceof Player)
            return Math.max(1,Math.round(((Player)user).getDamage()*damageMultiplier));
        if(user instanceof EnemyCombatStats)
            return Math.max(1,Math.round(((EnemyCombatStats)user).getProjectileDamage()*damageMultiplier));
        return Math.max(1,Math.round(10.0f*damageMultiplier));
    }

    @Override
    public String getPlayerSpriteId()
    {
        return playerSpriteId;
    }
}