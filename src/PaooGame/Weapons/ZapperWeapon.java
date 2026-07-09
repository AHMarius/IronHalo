package PaooGame.Weapons;

import PaooGame.Entities.Damageable;
import PaooGame.Entities.EnemyProjectile;
import PaooGame.Entities.Entity;
import PaooGame.Entities.Player;
import PaooGame.Entities.Projectile;
import PaooGame.Factory.EntityFactory;
import PaooGame.Factory.EntityType;
import PaooGame.Managers.EntityManager;
import PaooGame.Math.Vector2;
import PaooGame.Physics.PhysicsWorld;
import PaooGame.Physics.Time;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ZapperWeapon implements Weapon
{
    private static final float  COOLDOWN=0.55f;
    private static final float  RANGE=1800.0f;
    private static final float  PROJECTILE_SPEED=2600.0f;
    private static final float  DAMAGE_MULTIPLIER=1.15f;
    private static final float  RECOIL_STRENGTH=10.0f;
    private static final float  LINE_RADIUS=40.0f;
    private static final int    MAX_TARGETS=3;
    private float               timer;

    @Override
    public void use(Entity user)
    {
        if(user==null||user.getTransform()==null||timer>0.0f)
            return;
        shoot(user);
        timer=COOLDOWN;
    }

    private void shoot(Entity user)
    {
        Vector2 dir=getForward(user);
        Vector2 origin=user.getTransform().position.copy().add(dir.copy().scale(20.0f));
        Vector2 end=origin.copy().add(dir.copy().scale(RANGE));
        recoil(user,dir);
        spawnVisualProjectile(user,origin,end);
        damagePiercedTargets(user,origin,dir);
    }

    private void spawnVisualProjectile(Entity user,Vector2 origin,Vector2 end)
    {
        Entity projectile=EntityFactory.create(EntityType.PROJECTILE,origin.x,origin.y);
        projectile.getTransform().rotation=user.getTransform().rotation;
        if(projectile instanceof Projectile)
        {
            Projectile p=(Projectile)projectile;
            p.setOwner(user);
            p.setProjectileSprite("projectile_zapper");
            p.initTrajectory(origin,end,PROJECTILE_SPEED,null,0);
        }
        PhysicsWorld.getInstance().addInitialEntity(projectile);
        EntityManager.getInstance().addEntity(projectile);
    }

    private void damagePiercedTargets(Entity user,Vector2 origin,Vector2 dir)
    {
        List<ZapperTarget> targets=new ArrayList<>();
        List<Entity> snapshot=new ArrayList<>(EntityManager.getInstance().getEntities());
        for(Entity entity:snapshot)
        {
            if(!canDamage(entity,user)||entity.getTransform()==null)
                continue;
            Vector2 toEntity=entity.getTransform().position.copy().sub(origin);
            float projection=toEntity.dot(dir);
            if(projection<0.0f||projection>RANGE)
                continue;
            Vector2 closestPoint=origin.copy().add(dir.copy().scale(projection));
            float distance=entity.getTransform().position.copy().sub(closestPoint).length();
            if(distance<=LINE_RADIUS)
                targets.add(new ZapperTarget(entity,projection));
        }
        targets.sort(Comparator.comparingDouble(target -> target.distance));
        int damage=getFinalDamage(user);
        int count=Math.min(MAX_TARGETS,targets.size());
        for(int i=0;i<count;i++)
            applyDamage(targets.get(i).entity,damage);
    }

    private boolean canDamage(Entity entity,Entity user)
    {
        if(entity==null||entity==user||!entity.isActive())
            return false;
        if(entity instanceof Projectile||entity instanceof EnemyProjectile)
            return false;
        String tag=entity.getTag();
        if(entity instanceof Damageable)
            return true;
        return tag!=null&&(tag.equals("enemy")||tag.equals("fighter")||tag.equals("torpedo")||tag.equals("boss"));
    }

    private void applyDamage(Entity entity,int damage)
    {
        if(entity instanceof Damageable)
        {
            ((Damageable)entity).applyDamage(damage);
            return;
        }
        entity.setHealth(entity.getHealth()-damage);
    }

    private int getFinalDamage(Entity user)
    {
        if(user instanceof Player)
            return Math.max(1,Math.round(((Player)user).getDamage()*DAMAGE_MULTIPLIER));
        return Math.max(1,Math.round(10.0f*DAMAGE_MULTIPLIER));
    }

    private Vector2 getForward(Entity user)
    {
        float angle=user.getTransform().rotation-(float)Math.toRadians(90);
        return new Vector2((float)Math.cos(angle),(float)Math.sin(angle)).normalize();
    }

    private void recoil(Entity user,Vector2 direction)
    {
        if(user.getRigidBody()!=null)
            user.getRigidBody().addVelocity(direction.copy().scale(-RECOIL_STRENGTH));
    }

    @Override
    public void update()
    {
        if(timer>0.0f)
            timer-=Time.getDeltaTime();
    }

    @Override
    public String getPlayerSpriteId()
    {
        return "player_zapper";
    }

    private static class ZapperTarget
    {
        private final Entity entity;
        private final float distance;
        private ZapperTarget(Entity entity,float distance)
        {
            this.entity=entity;
            this.distance=distance;
        }
    }
}
