package PaooGame.AI.Util;

import com.badlogic.gdx.ai.steer.Proximity;
import com.badlogic.gdx.ai.steer.Steerable;
import com.badlogic.gdx.math.Vector2;

import java.util.List;

public class SimpleProximity implements Proximity<Vector2> {

    private Steerable<Vector2> owner;
    private final List<Steerable<Vector2>> neighbors;
    private final float radius;

    public SimpleProximity(Steerable<Vector2> owner,
                           List<Steerable<Vector2>> neighbors,
                           float radius) {
        this.owner = owner;
        this.neighbors = neighbors;
        this.radius = radius;
    }

    @Override
    public Steerable<Vector2> getOwner() {
        return owner;
    }

    @Override
    public void setOwner(Steerable<Vector2> owner) {
        this.owner = owner;
    }

    @Override
    public int findNeighbors(ProximityCallback<Vector2> callback) {

        int count = 0;

        for (Steerable<Vector2> s : neighbors) {

            if (s == owner) continue;

            float dst2 = owner.getPosition().dst2(s.getPosition());

            if (dst2 <= radius * radius) {
                callback.reportNeighbor(s);
                count++;
            }
        }

        return count;
    }
}