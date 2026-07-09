package PaooGame.Entities;

import PaooGame.Graphics.SpriteRenderer;
import PaooGame.Managers.EntityManager;
import PaooGame.Math.Vector2;
import PaooGame.Physics.PhysicsWorld;
import PaooGame.Physics.Time;
import PaooGame.Physics.Transform;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * @class Projectile
 * @brief Represents a moving projectile that travels toward a target
 */
public class Projectile extends Entity
{

    private Vector2        start;
    private Vector2        target;
    private float          lifeTime;
    private float          timer;
    private Entity         hitTarget;
    private Entity         owner;
    private int            damage = 10;
    private SpriteRenderer spriteRenderer;
    private boolean        active = true;
    private float          splashRadius = 0.0f;
    private float          splashDamageMultiplier = 0.0f;

    public Projectile(String name, String tag, Transform t) {
        super(name, tag, t);

        spriteRenderer = new SpriteRenderer();
        spriteRenderer.setSprite("projectile");

        active = true;
    }

    public void setOwner(Entity owner)
    {
        this.owner=owner;
    }

    /**
     * @brief Initializes the projectile trajectory.
     */
    public void initTrajectory(Vector2 start, Vector2 target, float speed, Entity hitTarget,int damage)
    {
        this.start = start.copy();
        this.target = target.copy();
        this.hitTarget = hitTarget;
        this.damage=damage;

        // FIX 3: ensure transform starts correctly
        getTransform().position = start.copy();

        float dist = target.copy().sub(start).length();
        this.lifeTime = (speed <= 0.0001f) ? 0.0001f : dist / speed;
        this.timer = 0f;
    }

    public void initTrajectory(Vector2 start, Vector2 target, float speed, Entity hitTarget)
    {
        initTrajectory(start,target,speed,hitTarget,damage);
    }

    @Override
    public void update()
    {
        timer += Time.getDeltaTime();

        float t = timer / lifeTime;

        if (t >= 1.0f) {
            onHit();
            active=false;
            setActive(false);
            PhysicsWorld.getInstance().removeEntity(this);
            EntityManager.getInstance().removeEntity(this);
            return;
        }

        getTransform().position = lerp(start, target, t);
    }

    @Override
    public void render(Graphics g) {
        if (!active || transform == null)
            return;

        if (spriteRenderer != null) {
            spriteRenderer.setState(true, false, false);
            spriteRenderer.render(g, transform);
        }
    }

    public void setProjectileSprite(String spriteId)
    {
        if(spriteId!=null&&!spriteId.isBlank()&&spriteRenderer!=null)
            spriteRenderer.setSprite(spriteId);
    }

    public void setSplash(float splashRadius,float splashDamageMultiplier)
    {
        this.splashRadius=Math.max(0.0f,splashRadius);
        this.splashDamageMultiplier=Math.max(0.0f,splashDamageMultiplier);
    }

    private void onHit()
    {
        if(hitTarget==null)
            return;
        if(hitTarget!=owner)
            applyDamageTo(hitTarget,damage);
        if(splashRadius>0.0f&&splashDamageMultiplier>0.0f)
            applySplashDamage();
    }

    private void applySplashDamage()
    {
        int splashDamage=Math.max(1,Math.round(damage*splashDamageMultiplier));
        List<Entity> snapshot=new ArrayList<>(EntityManager.getInstance().getEntities());
        for(Entity entity:snapshot)
        {
            if(!canSplashDamage(entity))
                continue;
            float distance=entity.getTransform().position.copy().sub(target).length();
            if(distance<=splashRadius)
                applyDamageTo(entity,splashDamage);
        }
    }

    private boolean canSplashDamage(Entity entity)
    {
        if(entity==null||entity==this||entity==owner||entity==hitTarget||!entity.isActive()||entity.getTransform()==null)
            return false;
        if(entity instanceof Projectile||entity instanceof EnemyProjectile||entity instanceof HomingProjectile)
            return false;
        if(entity instanceof Damageable)
            return true;
        String tag=entity.getTag();
        return tag!=null&&(tag.equals("enemy")||tag.equals("fighter")||tag.equals("torpedo")||tag.equals("boss"));
    }

    private Vector2 lerp(Vector2 a, Vector2 b, float t) {
        return new Vector2(
                a.x + (b.x - a.x) * t,
                a.y + (b.y - a.y) * t
        );
    }

    private void applyDamageTo(Entity entity,int damageAmount)
    {
        if(entity==null||damageAmount<=0)
            return;
        if(entity instanceof Damageable)
        {
            ((Damageable)entity).applyDamage(damageAmount);
            return;
        }
        entity.setHealth(entity.getHealth()-damageAmount);
    }

}