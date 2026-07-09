package PaooGame.Physics.colliders;

import PaooGame.Entities.Entity;
import PaooGame.Physics.Transform;
import PaooGame.Physics.shapes.Shape;

import java.awt.*;

/**
 * @class Collider
 * @brief Base class for all physics colliders
 * A collider links an entity to a shape and participates in collision detection and event triggering
 */
public abstract class Collider {
    protected Entity entity;
    protected Shape shape;
    protected boolean enabled;
    protected boolean isTrigger;

    public Collider(Entity entity, Shape shape, boolean isTrigger) {
        this.entity = entity;
        this.shape = shape;
        this.isTrigger = isTrigger;
        this.enabled = true;
    }

    public Entity getEntity() {
        return entity;
    }

    public Transform getTransform() {
        return entity.getTransform();
    }

    public Shape getShape() {
        return shape;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isTrigger() {
        return isTrigger;
    }

    public void setTrigger(boolean trigger) {
        isTrigger = trigger;
    }
}
