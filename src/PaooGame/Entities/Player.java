package PaooGame.Entities;

import PaooGame.Graphics.MainShipEngineId;
import PaooGame.Physics.RigidBody;
import PaooGame.Physics.Time;
import PaooGame.Physics.Transform;
import PaooGame.Math.Vector2;
import PaooGame.Physics.colliders.Collider;
import PaooGame.Physics.colliders.PolygonCollider;
import PaooGame.Physics.shapes.PolygonShape;
import PaooGame.Shop.CreditHolder;
import PaooGame.Shop.ResourceHolder;
import PaooGame.Shop.Upgradeable;
import PaooGame.Shop.UpgradeEffect;
import PaooGame.Weapons.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static PaooGame.Physics.Time.getDeltaTime;
import static java.lang.Math.abs;

/**
 * @class Player
 * @brief Represents the player-controlled ship entity.
 * The player inherits the generic entity state from Entity and implements
 * the Ship interface to support movement, rotation and shooting actions.
 */
public class Player extends Entity implements Ship, Controllable, Upgradeable, ResourceHolder, CreditHolder,Damageable
{
    private final WeaponHolder  weaponHolder=new WeaponHolder();
    private int                 credits;
    private int                 resources;
    private int                 damage;
    private float               moveSpeed;
    private final Set<String>   ownedUpgrades;
    private final List<Weapon>  unlockedWeapons;
    private final Set<WeaponId> unlockedWeaponIds;
    private int                 currentWeaponIndex;
    private Vector2             aimDirection;
    private int                 health;
    private int                 maxHealth;
    private int                 armor;
    private float               fuel;
    private int                 maxFuel;
    private static final float  FUEL_DRAINING_PER_SECOND=3.5f;
    private static final float  SHOOT_ANIMATION_TIME=0.45f;
    private float               shootAnimationTimer;
    private MainShipEngineId    mainShipEngineId;

    private void initializePhysics()
    {
        rigidBody = new RigidBody();
        rigidBody.setMass(10.0f);
        rigidBody.setLiniearDamping(0.6f);
        rigidBody.setAngularDamping(0.2f);
        if (transform != null && transform.scale != null) {
            rigidBody.setInertia(rigidBody.computeInertia(transform));
        }
        this.size = new Vector2(32, 32);
    }

    public Player(String name,String tag,Transform transform)
    {
        super(name,tag,transform);
        initializePhysics();
        initializeCollider();
        this.credits=75;
        this.resources=0;
        this.damage=10;
        this.moveSpeed=3.0f;
        this.ownedUpgrades=new HashSet<>();
        this.unlockedWeapons=new ArrayList<>();
        this.unlockedWeaponIds=EnumSet.noneOf(WeaponId.class);
        this.currentWeaponIndex=0;
        this.aimDirection=new Vector2(0.0f, -1.0f);
        this.health=100;
        this.maxHealth=100;
        this.armor=0;
        this.fuel=100;
        this.maxFuel=100;
        addStartingWeapon(WeaponId.AUTO_CANNON);
        setMainShipEngineId(MainShipEngineId.BASE_ENGINE);
        equipWeapon(0);
    }


    @Override
    public void update()
    {
        boolean moving=rigidBody != null && rigidBody.getVelocity().length() > 45f;
        boolean dead=health <= 0;
        if(shootAnimationTimer>0.0f)
            shootAnimationTimer=Math.max(0.0f,shootAnimationTimer-Time.getDeltaTime());
        boolean shooting=shootAnimationTimer>0.0f;
        if(fuel<=0.0f&&rigidBody!=null)
            rigidBody.setVelocity(new Vector2(0,0));
        setMoving(moving);
        setShooting(shooting);
        setDead(dead);
        if(weaponHolder!=null)
            weaponHolder.update();
    }

    @Override
    public void shoot()
    {
        if(dead||!active||weaponHolder==null)
            return;
        shootAnimationTimer=SHOOT_ANIMATION_TIME;
        setShooting(true);
        weaponHolder.use(this);
    }
    @Override
    public void render(Graphics graphics) {
        if (!active || transform == null) return;

        if (spriteRenderer != null) {

            spriteRenderer.setState(moving, shooting, dead);
            spriteRenderer.render(graphics, transform);
        }


        graphics.setColor(Color.WHITE);
        int startX = (int) transform.position.x;
        int startY = (int) transform.position.y;
        int endX = (int) (startX + aimDirection.x * 20.0f);
        int endY = (int) (startY + aimDirection.y * 20.0f);
        graphics.drawLine(startX, startY, endX, endY);
    }

    public void rotate(float rotation) {
        if (transform != null) transform.rotation = rotation;
    }


    @Override
    public void fire() {
        shoot();
    }

    @Override
    public void move(Vector2 direction, float speed)
    {
        if(direction==null||rigidBody==null||dead||!active)
            return;
        if(direction.length()<=0.0001f||!consumeFuelForMovement())
        {
            rigidBody.setVelocity(new Vector2(0,0));
            return;
        }
        float finalSpeed = speed * moveSpeed * 100 * speedMultiplier;
        this.getRigidBody().setVelocity(direction.copy().normalize().scale(finalSpeed));
    }

    private boolean consumeFuelForMovement()
    {
        if(fuel<=0.0f)
        {
            fuel=0.0f;
            return false;
        }
        fuel=Math.max(0.0f,fuel-FUEL_DRAINING_PER_SECOND*Time.getDeltaTime());
        return fuel>0.0f;
    }


    @Override
    public void nextWeapon()
    {
        if(unlockedWeapons.isEmpty())
            return;
        currentWeaponIndex=(currentWeaponIndex+1)%unlockedWeapons.size();
        equipCurrentWeapon();
    }

    @Override
    public void previousWeapon()
    {
        if(unlockedWeapons.isEmpty())
            return;
        currentWeaponIndex--;
        if(currentWeaponIndex<0)
            currentWeaponIndex=unlockedWeapons.size()-1;
        equipCurrentWeapon();
    }

    @Override
    public void applyUpgrade(UpgradeEffect effect) {
        if (effect == null)
            return;
        if (!effect.isRepeatable()&&ownedUpgrades.contains(effect.getID())) return;
        effect.apply(this);
        if(!effect.isRepeatable())
            ownedUpgrades.add(effect.getID());
    }

    @Override
    public boolean hasUpgrade(String id) {
        return ownedUpgrades.contains(id);
    }

    @Override
    public int getCredits() {
        return credits;
    }

    @Override
    public boolean spendCredits(int amount) {
        if (amount < 0) return false;
        if (credits < amount) return false;
        credits -= amount;
        return true;
    }

    @Override
    public void addCredits(int amount) {
        if (amount > 0) credits += amount;
    }

    @Override
    public int getResources() {
        return resources;
    }

    @Override
    public boolean spendResources(int amount) {
        if (amount < 0) return false;
        if (resources < amount) return false;
        resources -= amount;
        return true;
    }
    private void initializeCollider() {
        Vector2[] triangle = new Vector2[] {
                new Vector2(0, -16),
                new Vector2(-12, 12),
                new Vector2(12, 12)
        };

        PolygonShape shape = new PolygonShape(triangle);
        this.collider = new PolygonCollider(this, shape, false);
    }
    public void addResources(int amount) {
        if (amount > 0) resources += amount;
    }

    public int getDamage() {
        return damage;
    }

    public void setDamage(int damage) {
        this.damage = damage;
    }

    public float getMoveSpeed() {
        return moveSpeed;
    }

    public void setMoveSpeed(float moveSpeed)
    {
        this.moveSpeed=Math.min(moveSpeed,5.2f);
    }

    public Vector2 getAimDirection() {
        return this.aimDirection;
    }

    public void setAimDirection(Vector2 aimDirection) {
        if (aimDirection != null && aimDirection.length() > 0.0f) this.aimDirection = aimDirection.normalize();
    }

    public int getHealth() {
        return this.health;
    }

    public void setHealth(int health)
    {
        this.health=Math.max(0,Math.min(health,maxHealth));
        dead=this.health<=0;
        active=!dead;
        if(dead&&rigidBody!=null)
            rigidBody.setVelocity(new Vector2(0,0));
    }

    public void applyIncomingDamage(int amount)
    {
        if(amount<=0)
            return;
        int reducedDamage=Math.max(1,amount-armor/10);
        setHealth(health-reducedDamage);
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public void setMaxHealth(int maxHealth)
    {
        this.maxHealth=maxHealth;
        if(health>this.maxHealth)
            health=this.maxHealth;
    }

    public int getArmor() {
        return armor;
    }

    public void setArmor(int armor)
    {
        this.armor = armor;
    }

    public int getFuel()
    {
        return (int)Math.floor(Math.max(0.0f,fuel));
    }

    public void setFuel(int fuel)
    {
        this.fuel=Math.max(0,Math.min(fuel,maxFuel));
    }

    public int getMaxFuel() {
        return maxFuel;
    }

    public void setMaxFuel(int maxFuel)
    {
        this.maxFuel=Math.max(1,maxFuel);
        if(fuel>this.maxFuel)
            fuel=this.maxFuel;
        if(fuel<0)
            fuel=0;
    }

    public WeaponHolder getWeaponHolder() {
        return weaponHolder;
    }

    public void unlockWeapon(WeaponId weaponId)
    {
        if(weaponId==null||unlockedWeaponIds.contains(weaponId))
            return;
        Weapon weapon=createWeapon(weaponId);
        if(weapon==null)
            return;
        unlockedWeaponIds.add(weaponId);
        unlockedWeapons.add(weapon);
        currentWeaponIndex=unlockedWeapons.size()-1;
        equipCurrentWeapon();
    }

    public boolean hasWeapon(WeaponId weaponId)
    {
        return weaponId!=null&&unlockedWeaponIds.contains(weaponId);
    }

    private void addStartingWeapon(WeaponId weaponId)
    {
        if(weaponId==null||unlockedWeaponIds.contains(weaponId))
            return;
        Weapon weapon=createWeapon(weaponId);
        if(weapon==null)
            return;
        unlockedWeaponIds.add(weaponId);
        unlockedWeapons.add(weapon);
    }

    private void equipWeapon(int index)
    {
        if(unlockedWeapons.isEmpty())
            return;
        if(index<0)
            index=0;
        if(index>=unlockedWeapons.size())
            index=unlockedWeapons.size()-1;
        currentWeaponIndex=index;
        equipCurrentWeapon();
    }

    private void equipCurrentWeapon()
    {
        if(unlockedWeapons.isEmpty())
            return;
        Weapon weapon=unlockedWeapons.get(currentWeaponIndex);
        weaponHolder.setWeapon(weapon);
        if(weapon.getPlayerSpriteId()!=null&&!weapon.getPlayerSpriteId().isBlank())
            setSprite(weapon.getPlayerSpriteId());
    }

    private Weapon createWeapon(WeaponId weaponId)
    {
        switch(weaponId)
        {
            case AUTO_CANNON:
                return new AutoCannonWeapon();
            case BIG_SPACE_GUN:
                return new BigSpaceGunWeapon();
            case ROCKETS:
                return new RocketLauncherWeapon();
            case ZAPPER:
                return new ZapperWeapon();
            default:
                return null;
        }
    }

    public MainShipEngineId getMainShipEngineId()
    {
        return mainShipEngineId;
    }

    public void setMainShipEngineId(MainShipEngineId engineId)
    {
        if(engineId==null)
            engineId=MainShipEngineId.BASE_ENGINE;
        this.mainShipEngineId=engineId;
        if(spriteRenderer!=null)
        {
            spriteRenderer.setEngineSprite(getEngineSpritePath(engineId));
            spriteRenderer.setEngineEffects(getEngineIdleEffectPath(engineId),getEngineIdleFrameCount(engineId),getEnginePoweringEffectPath(engineId),getEnginePoweringFrameCount(engineId));
        }
    }

    private String getEngineSpritePath(MainShipEngineId engineId)
    {
        switch(engineId)
        {
            case SUPERCHARGED_ENGINE:
                return "SpriteSources/Foozle_2DS0011_Void_MainShip/Main Ship/Main Ship - Engines/PNGs/Main Ship - Engines - Supercharged Engine.png";
            case BIG_PULSE_ENGINE:
                return "SpriteSources/Foozle_2DS0011_Void_MainShip/Main Ship/Main Ship - Engines/PNGs/Main Ship - Engines - Big Pulse Engine.png";
            case BURST_ENGINE:
                return "SpriteSources/Foozle_2DS0011_Void_MainShip/Main Ship/Main Ship - Engines/PNGs/Main Ship - Engines - Burst Engine.png";
            case BASE_ENGINE:
            default:
                return "SpriteSources/Foozle_2DS0011_Void_MainShip/Main Ship/Main Ship - Engines/PNGs/Main Ship - Engines - Base Engine.png";
        }
    }

    private String getEngineIdleEffectPath(MainShipEngineId engineId)
    {
        switch(engineId)
        {
            case SUPERCHARGED_ENGINE:
                return "SpriteSources/Foozle_2DS0011_Void_MainShip/Main Ship/Main Ship - Engine Effects/PNGs/Main Ship - Engines - Supercharged Engine - Idle.png";
            case BIG_PULSE_ENGINE:
                return "SpriteSources/Foozle_2DS0011_Void_MainShip/Main Ship/Main Ship - Engine Effects/PNGs/Main Ship - Engines - Big Pulse Engine - Idle.png";
            case BURST_ENGINE:
                return "SpriteSources/Foozle_2DS0011_Void_MainShip/Main Ship/Main Ship - Engine Effects/PNGs/Main Ship - Engines - Burst Engine - Idle.png";
            case BASE_ENGINE:
            default:
                return "SpriteSources/Foozle_2DS0011_Void_MainShip/Main Ship/Main Ship - Engine Effects/PNGs/Main Ship - Engines - Base Engine - Idle.png";
        }
    }

    private String getEnginePoweringEffectPath(MainShipEngineId engineId)
    {
        switch(engineId)
        {
            case SUPERCHARGED_ENGINE:
                return "SpriteSources/Foozle_2DS0011_Void_MainShip/Main Ship/Main Ship - Engine Effects/PNGs/Main Ship - Engines - Supercharged Engine - Powering.png";
            case BIG_PULSE_ENGINE:
                return "SpriteSources/Foozle_2DS0011_Void_MainShip/Main Ship/Main Ship - Engine Effects/PNGs/Main Ship - Engines - Big Pulse Engine - Powering.png";
            case BURST_ENGINE:
                return "SpriteSources/Foozle_2DS0011_Void_MainShip/Main Ship/Main Ship - Engine Effects/PNGs/Main Ship - Engines - Burst Engine - Powering.png";
            case BASE_ENGINE:
            default:
                return "SpriteSources/Foozle_2DS0011_Void_MainShip/Main Ship/Main Ship - Engine Effects/PNGs/Main Ship - Engines - Base Engine - Powering.png";
        }
    }

    private int getEngineIdleFrameCount(MainShipEngineId engineId)
    {
        switch(engineId)
        {
            case BURST_ENGINE:
                return 7;
            case BASE_ENGINE:
                return 3;
            case SUPERCHARGED_ENGINE:
            case BIG_PULSE_ENGINE:
            default:
                return 4;
        }
    }

    private int getEnginePoweringFrameCount(MainShipEngineId engineId) {
        switch (engineId) {
            case BURST_ENGINE:
                return 6;
            case BASE_ENGINE:
            case SUPERCHARGED_ENGINE:
            case BIG_PULSE_ENGINE:
            default:
                return 4;
        }

    }

    public void setCredits(int credits) {
        this.credits = Math.max(0, credits);
    }

    public void setResources(int resources) {
        this.resources = Math.max(0, resources);
    }

    public Set<String> getOwnedUpgrades() {
        return new HashSet<>(ownedUpgrades);
    }

    public void setOwnedUpgrades(Set<String> upgrades) {
        ownedUpgrades.clear();
        if (upgrades != null) {
            ownedUpgrades.addAll(upgrades);
        }
    }

    @Override
    public void applyDamage(int damage)
    {
        applyIncomingDamage(damage);
    }

    @Override
    public boolean getKilled()
    {
        return false;
    }

    public void resetForNewGame()
    {
        credits=76000;
        resources=0;
        damage=10;
        moveSpeed=3.0f;
        armor=0;
        maxHealth=10000;
        health=maxHealth;
        maxFuel=100;
        fuel=maxFuel;
        ownedUpgrades.clear();
        unlockedWeapons.clear();
        unlockedWeaponIds.clear();
        currentWeaponIndex=0;
        aimDirection=new Vector2(0.0f,-1.0f);
        shootAnimationTimer=0.0f;
        active=true;
        dead=false;
        moving=false;
        shooting=false;
        if(rigidBody!=null)
            rigidBody.setVelocity(new Vector2(0,0));
        addStartingWeapon(WeaponId.AUTO_CANNON);
        setMainShipEngineId(MainShipEngineId.BASE_ENGINE);
        equipWeapon(0);
    }
}