package PaooGame.Physics.colliders;

import PaooGame.Entities.Entity;
import PaooGame.Physics.shapes.PolygonShape;
import PaooGame.Physics.shapes.Shape;

import java.awt.*;

public class PolygonCollider extends Collider {
    public PolygonCollider(Entity entity, PolygonShape cshape, boolean isTrigger) {
        super(entity, (Shape) cshape, isTrigger);
    }

    @Override
    public PolygonShape getShape() {
        return (PolygonShape) shape;
    }
}
