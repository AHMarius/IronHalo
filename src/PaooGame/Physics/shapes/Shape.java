package PaooGame.Physics.shapes;

import PaooGame.Math.Projection;
import PaooGame.Physics.Transform;
import PaooGame.Math.Vector2;

public abstract class Shape {

    public abstract Projection project(Vector2 axis, Transform t);

    public abstract Vector2[] getWorldVertices(Transform t);

    public abstract Vector2 getSupport(Vector2 dir, Transform t);
}
