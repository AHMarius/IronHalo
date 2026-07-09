package PaooGame.Entities;

import PaooGame.Math.Vector2;
import PaooGame.Physics.Transform;
import PaooGame.Tiles.Tile;

import java.awt.*;

public class StaticBody extends Entity {
    public StaticBody(Vector2 position) {
        super("static", "tile", new Transform(position, new Vector2(1, 1), 0));
    }

    @Override
    public void update() {}

    @Override
    public void render(Graphics g) {
  //      if (transform == null) return;
  //      g.setColor(Color.CYAN);
   //     g.drawRect(
   //             (int) transform.position.x,
   //             (int) transform.position.y,
   //             Tile.TILE_WIDTH,
    //            Tile.TILE_HEIGHT
    //    );
    }
}