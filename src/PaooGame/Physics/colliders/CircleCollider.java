package PaooGame.Physics.colliders;

import PaooGame.Entities.Entity;
import PaooGame.Physics.shapes.CircleShape;
import PaooGame.Physics.shapes.Shape;
import java.awt.*;

public class CircleCollider extends Collider {
    public CircleCollider(Entity entity, CircleShape cshape, boolean isTrigger) {
        super(entity, (Shape) cshape, isTrigger);
    }
    @Override
    public CircleShape getShape()
    {
        return (CircleShape) shape;
    }
}
