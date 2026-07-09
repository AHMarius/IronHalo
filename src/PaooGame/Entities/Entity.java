package PaooGame.Entities;

import PaooGame.AI.IntegrationLayer.AIComponent;
import PaooGame.AI.IntegrationLayer.EnemyBrain;
import PaooGame.Graphics.SpriteRenderer;
import PaooGame.Math.Vector2;
import PaooGame.Physics.RigidBody;
import PaooGame.Physics.Transform;
import PaooGame.Physics.colliders.Collider;
import PaooGame.AI.IntegrationLayer.BehaviorProfile;

import java.awt.*;

/**
 * @class Entity
 * @brief Abstract base class fpr all game entities
 * Represents a generic object in the game world with position, velocity, and active state.
 * All specific entities (players, enemy ships, projectiles, asteroids, etc.) should extend this class.
 */
public abstract class Entity {
    protected String name;
    protected String tag;
    protected Transform transform;
    protected RigidBody rigidBody;
    protected Collider collider;
    protected Vector2 size;
    protected boolean active = true;
    //temporar
    protected int health = 100;
    protected int maxHealth = 100;
    protected SpriteRenderer spriteRenderer = new SpriteRenderer();
    protected boolean moving;
    protected boolean shooting;
    protected boolean dead;
    //PlaceHolder for entity Flyweight
    protected BehaviorProfile behaviorProfile;
    protected AIComponent aiComponent;

    public BehaviorProfile getBehaviorProfile() {
        return behaviorProfile;
    }

    public void setBehaviorProfile(BehaviorProfile behaviorProfile) {
        this.behaviorProfile = behaviorProfile;
    }

    public AIComponent getAIComponent() {
        return aiComponent;
    }

    public void setAIComponent(AIComponent aiComponent) {
        this.aiComponent = aiComponent;
    }

    protected float speedMultiplier = 1.0f;

    public float getSpeedMultiplier() { return speedMultiplier; }
    public void  setSpeedMultiplier(float multiplier) { this.speedMultiplier = Math.max(0.05f, multiplier); }

    public Entity(String name, String tag, Transform transform) {
        this.name = name;
        this.tag = tag;
        this.transform = transform;
    }

    public SpriteRenderer getSpriteRenderer() {
        return spriteRenderer;
    }

    public void setMoving(boolean moving) {
        this.moving = moving;
    }

    public void setShooting(boolean shooting) {
        this.shooting = shooting;
    }

    public void setDead(boolean dead) {
        this.dead = dead;
    }

    public void setSprite(String spriteId) {
        if (spriteRenderer != null) {
            spriteRenderer.setSprite(spriteId);
        }
    }

    public void onTriggerExit(Collider other) {
    }

    public abstract void update();

    public abstract void render(Graphics g);

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Transform getTransform() {
        return transform;
    }

    public void setTransform(Transform transform) {
        this.transform = transform;
    }

    public RigidBody getRigidBody() {
        return rigidBody;
    }

    public void setRigidBody(RigidBody rigidBody) {
        this.rigidBody = rigidBody;
    }

    public String getTag() {
        return tag;
    }

    public String getName() {
        return name;
    }

    public void setHealth(int health) {
        if (health <= maxHealth)
            this.health = health;
        else
            this.health = maxHealth;
    }

    public int getHealth() {
        return health;
    }

    public void onCollisionEnter(Entity other) {
    }

    public void onCollisionStay(Entity other) {
    }

    public void onTriggerEnter(Collider other) {
    }

    public void onTriggerStay(Collider other) {
    }

    public Vector2 getPosition() {
        return (transform == null) ? new Vector2(0, 0) : transform.position;
    }

    public void onCollisionExit(Entity other) {
    }

    public Collider getCollider() {
        return collider;
    }

    public void setCollider(Collider collider) {
        this.collider = collider;
    }

    public boolean isDead() {
        return dead;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public EnemyBrain getBrain() {
        return aiComponent.getBrain();
    }

    public void setMaxHealth(int maxHealth) {
        this.maxHealth = Math.max(1, maxHealth);
        if (health > this.maxHealth)
            health = this.maxHealth;
    }
}
