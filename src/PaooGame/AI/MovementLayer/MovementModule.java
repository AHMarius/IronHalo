package PaooGame.AI.MovementLayer;

import PaooGame.AI.IntegrationLayer.AIContext;
import PaooGame.Entities.Entity;
import PaooGame.Math.Vector2;
import com.badlogic.gdx.ai.steer.SteeringAcceleration;

public class MovementModule {

    private AIBehavior behavior;
    private final SteeringAcceleration<com.badlogic.gdx.math.Vector2> steeringOutput;
    private final Entity owner;

    private final SteeringAdapter steeringOwner;
    private final GdxLocation targetLocation;

    private float maxForce = 2.5f;
    private float rotationSpeed = 8.0f;

    public MovementModule(Entity owner) {
        this.owner = owner;
        this.steeringOutput = new SteeringAcceleration<>(new com.badlogic.gdx.math.Vector2());

        this.steeringOwner = new SteeringAdapter(owner);
        this.targetLocation = new GdxLocation();
    }

    public void setBehavior(AIBehavior behavior) {
        this.behavior = behavior;

        if (behavior != null) {
            behavior.getBehavior().setOwner(steeringOwner);
            if (behavior.getBehavior() instanceof com.badlogic.gdx.ai.steer.behaviors.Seek) {

                ((com.badlogic.gdx.ai.steer.behaviors.Seek<com.badlogic.gdx.math.Vector2>)
                        behavior.getBehavior()).setTarget(targetLocation);
            }

            else if (behavior.getBehavior() instanceof com.badlogic.gdx.ai.steer.behaviors.Arrive) {

                ((com.badlogic.gdx.ai.steer.behaviors.Arrive<com.badlogic.gdx.math.Vector2>)
                        behavior.getBehavior()).setTarget(targetLocation);
            }

            else if (behavior.getBehavior() instanceof com.badlogic.gdx.ai.steer.behaviors.Face) {

                ((com.badlogic.gdx.ai.steer.behaviors.Face<com.badlogic.gdx.math.Vector2>)
                        behavior.getBehavior()).setTarget(targetLocation);
            }
        }
    }

    public void setTargetLocation(GdxLocation target) {
        targetLocation.position.set(target.position);
    }

    public void update(AIContext ctx) {
        if (behavior == null) return;

        var body = owner.getRigidBody();
        var transform = owner.getTransform();
        if (body == null || transform == null) return;

        if (ctx.isPlayerVisible() && ctx.getPlayer() != null) {
            var pos = ctx.getPlayer().getTransform().position;
            targetLocation.position.set(pos.x, pos.y);
        } else if (ctx.getLastKnownPlayerPosition() != null) {
            var pos = ctx.getLastKnownPlayerPosition();
            targetLocation.position.set(pos.x, pos.y);
        } else {
            return;
        }

        steeringOutput.linear.set(0, 0);
        steeringOutput.angular = 0;

        behavior.getBehavior().calculateSteering(steeringOutput);

        applySteering(body, transform);
    }

    private void applySteering(PaooGame.Physics.RigidBody body,
                               PaooGame.Physics.Transform transform) {

        com.badlogic.gdx.math.Vector2 steering = steeringOutput.linear.cpy();

        if (steering.len() > maxForce) {
            steering.nor().scl(maxForce);
        }

        // Move the body like in the working version
        Vector2 vel = body.getVelocity();
        vel.x += steering.x;
        vel.y += steering.y;
        body.setVelocity(vel);

        if (vel.length() > 0.05f) {
            float targetAngle =
                    (float) Math.atan2(vel.y, vel.x) + (float) Math.toRadians(90);

            float diff = normalizeAngle(targetAngle - transform.rotation);
            transform.rotation += diff * rotationSpeed * PaooGame.Physics.Time.getDeltaTime();
        }
    }

    private float normalizeAngle(float angle) {
        while (angle > Math.PI) angle -= Math.PI * 2;
        while (angle < -Math.PI) angle += Math.PI * 2;
        return angle;
    }
}