package PaooGame.AI.Util;

import com.badlogic.gdx.math.Vector2;

public class GdxVectorConverter {

    public static Vector2 toGdx(PaooGame.Math.Vector2 v) {
        return new Vector2(v.x, v.y);
    }

    public static PaooGame.Math.Vector2 fromGdx(Vector2 v) {
        return new PaooGame.Math.Vector2(v.x, v.y);
    }
}