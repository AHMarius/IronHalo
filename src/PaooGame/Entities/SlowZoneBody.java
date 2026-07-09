package PaooGame.Entities;

import PaooGame.Math.Vector2;
import PaooGame.Physics.PhysicsWorld;
import PaooGame.Physics.Transform;
import PaooGame.Physics.colliders.BoxCollider;
import PaooGame.Physics.colliders.Collider;
import PaooGame.Physics.shapes.BoxShape;
import PaooGame.Tiles.Tile;

import java.awt.*;

public class SlowZoneBody extends Entity {
    private static final float SPEED_CAP = 0.3f;

    public SlowZoneBody(Vector2 position) {
        super("slowzone", "tile", new Transform(position, new Vector2(1, 1), 0));
    }

    public void attach() {
        Transform t      = getTransform();
        t.freezeX        = true;
        t.freezeY        = true;
        t.freezeRotation = true;
        BoxShape    shape    = new BoxShape(new Vector2(Tile.TILE_WIDTH / 2 - 1, Tile.TILE_HEIGHT / 2 - 1));
        BoxCollider collider = new BoxCollider(this, shape, true);
        setCollider(collider);
        PhysicsWorld.getInstance().addEntity(this);
    }

    @Override
    public void onTriggerEnter(Collider other) {
        if (other.getEntity() instanceof Player) {
            other.getEntity().setSpeedMultiplier(SPEED_CAP);
        }
    }

    @Override
    public void onTriggerStay(Collider other) {
        if (other.getEntity() instanceof Player) {
            other.getEntity().setSpeedMultiplier(SPEED_CAP);
        }
    }

    @Override
    public void onTriggerExit(Collider other) {
        if (other.getEntity() instanceof Player) {
            other.getEntity().setSpeedMultiplier(1.0f);
        }
    }

    @Override
    public void update() {}

    @Override
    public void render(Graphics g) {}
}