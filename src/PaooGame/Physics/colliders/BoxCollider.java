package PaooGame.Physics.colliders;

import PaooGame.Entities.Entity;
import PaooGame.Physics.shapes.BoxShape;
import PaooGame.Physics.shapes.Shape;
import java.awt.*;

public class BoxCollider extends Collider {
    public BoxCollider(Entity entity, BoxShape bshape, boolean isTrigger) {
        super(entity, (Shape) bshape, isTrigger);
    }
    @Override
    public BoxShape getShape()
    {
        return (BoxShape) shape;
    }
}
