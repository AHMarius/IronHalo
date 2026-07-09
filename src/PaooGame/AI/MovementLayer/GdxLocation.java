package PaooGame.AI.MovementLayer;

import com.badlogic.gdx.ai.steer.Steerable;
import com.badlogic.gdx.ai.steer.SteeringAcceleration;
import com.badlogic.gdx.ai.steer.SteeringBehavior;
import com.badlogic.gdx.ai.utils.Location;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

public class GdxLocation implements Steerable<Vector2> {

    public  final Vector2 position        = new Vector2();
    private final Vector2 linearVelocity  = new Vector2();
    private       float   orientation     = 0f;
    private       boolean tagged          = false;

    @Override public Vector2 getPosition()                          { return position; }
    @Override public float   getOrientation()                       { return orientation; }
    @Override public void    setOrientation(float o)                { this.orientation = o; }
    @Override public Vector2 getLinearVelocity()                    { return linearVelocity; }
    @Override public float   getAngularVelocity()                   { return 0f; }
    @Override public float   getBoundingRadius()                    { return 0f; }
    @Override public boolean isTagged()                             { return tagged; }
    @Override public void    setTagged(boolean t)                   { this.tagged = t; }
    @Override public float   getZeroLinearSpeedThreshold()          { return 0.001f; }
    @Override public void    setZeroLinearSpeedThreshold(float v)   {}
    @Override public float   getMaxLinearSpeed()                    { return 0f; }
    @Override public void    setMaxLinearSpeed(float v)             {}
    @Override public float   getMaxLinearAcceleration()             { return 0f; }
    @Override public void    setMaxLinearAcceleration(float v)      {}
    @Override public float   getMaxAngularSpeed()                   { return 0f; }
    @Override public void    setMaxAngularSpeed(float v)            {}
    @Override public float   getMaxAngularAcceleration()            { return 0f; }
    @Override public void    setMaxAngularAcceleration(float v)     {}
    @Override public float   vectorToAngle(Vector2 v)               { return MathUtils.atan2(-v.x, v.y); }
    @Override public Vector2 angleToVector(Vector2 v, float a)      {
        v.x = -MathUtils.sin(a);
        v.y =  MathUtils.cos(a);
        return v;
    }
    @Override public Location<Vector2> newLocation()                { return new GdxLocation(); }

}