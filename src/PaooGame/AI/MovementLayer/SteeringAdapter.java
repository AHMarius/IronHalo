package PaooGame.AI.MovementLayer;

import PaooGame.Entities.Entity;
import PaooGame.Physics.Transform;
import com.badlogic.gdx.ai.steer.Steerable;
import com.badlogic.gdx.ai.utils.Location;
import com.badlogic.gdx.math.Vector2;

public class SteeringAdapter implements Steerable<Vector2> {

    private final Transform transform;
    private final Entity entity;

    private final Vector2 tmpPos = new Vector2();
    private final Vector2 tmpVel = new Vector2();
    private final Vector2 steering = new Vector2();

    private float zeroLinearSpeedThreshold = 0.5f;

    private float maxLinearSpeed = 15f;
    private float maxLinearAcceleration = 3.5f;
    private float maxAngularSpeed = 2.5f;
    private float maxAngularAcceleration = 5f;

    private boolean tagged = false;

    public SteeringAdapter(Transform transform) {
        this.transform = transform;
        this.entity = null;
    }

    public SteeringAdapter(Entity entity) {
        this.entity = entity;
        this.transform = entity.getTransform();
    }

    @Override
    public Vector2 getPosition() {
        tmpPos.set(transform.position.x, transform.position.y);
        return tmpPos;
    }

    @Override
    public float getOrientation() {
        return transform.rotation;
    }

    @Override
    public void setOrientation(float orientation) {
        transform.rotation = orientation;
    }

    @Override
    public float vectorToAngle(Vector2 vector) {
        return (float) Math.atan2(vector.y, vector.x);
    }

    @Override
    public Vector2 angleToVector(Vector2 outVector, float angle) {
        outVector.x = (float) Math.cos(angle);
        outVector.y = (float) Math.sin(angle);
        return outVector;
    }

    @Override
    public Location<Vector2> newLocation() {
        return new SimpleLocation(getPosition(), getOrientation());
    }

    @Override
    public Vector2 getLinearVelocity() {
        if (entity != null && entity.getRigidBody() != null) {
            var v = entity.getRigidBody().getVelocity();
            tmpVel.set(v.x, v.y);
            return tmpVel;
        }
        return tmpVel.setZero();
    }

    @Override
    public float getAngularVelocity() {
        if (entity != null && entity.getRigidBody() != null)
            return entity.getRigidBody().getAngularVelocity();
        return 0f;
    }

    @Override
    public float getBoundingRadius() {
        if (transform.scale != null)
            return Math.max(transform.scale.x, transform.scale.y) * 0.5f;
        return 16f;
    }

    @Override
    public boolean isTagged() {
        return tagged;
    }

    @Override
    public void setTagged(boolean tagged) {
        this.tagged = tagged;
    }

    @Override
    public float getZeroLinearSpeedThreshold() {
        return zeroLinearSpeedThreshold;
    }

    @Override
    public void setZeroLinearSpeedThreshold(float value) {
        zeroLinearSpeedThreshold = value;
    }

    @Override
    public float getMaxLinearSpeed() {
        return maxLinearSpeed;
    }

    @Override
    public void setMaxLinearSpeed(float value) {
        maxLinearSpeed = value;
    }

    @Override
    public float getMaxLinearAcceleration() {
        return maxLinearAcceleration;
    }

    @Override
    public void setMaxLinearAcceleration(float value) {
        maxLinearAcceleration = value;
    }

    @Override
    public float getMaxAngularSpeed() {
        return maxAngularSpeed;
    }

    @Override
    public void setMaxAngularSpeed(float value) {
        maxAngularSpeed = value;
    }

    @Override
    public float getMaxAngularAcceleration() {
        return maxAngularAcceleration;
    }

    @Override
    public void setMaxAngularAcceleration(float value) {
        maxAngularAcceleration = value;
    }

    private static final class SimpleLocation implements Location<Vector2> {

        private final Vector2 position;
        private float orientation;

        SimpleLocation(Vector2 pos, float orientation) {
            this.position = new Vector2(pos);
            this.orientation = orientation;
        }

        @Override
        public Vector2 getPosition() {
            return position;
        }

        @Override
        public float getOrientation() {
            return orientation;
        }

        @Override
        public void setOrientation(float orientation) {
            this.orientation = orientation;
        }

        @Override
        public float vectorToAngle(Vector2 vector) {
            return (float) Math.atan2(vector.y, vector.x);
        }

        @Override
        public Vector2 angleToVector(Vector2 out, float angle) {
            out.x = (float) Math.cos(angle);
            out.y = (float) Math.sin(angle);
            return out;
        }

        @Override
        public Location<Vector2> newLocation() {
            return new SimpleLocation(new Vector2(position), orientation);
        }
    }
}