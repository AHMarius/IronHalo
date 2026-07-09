package PaooGame.Physics.shapes;

import PaooGame.Math.Projection;
import PaooGame.Math.Vector2;
import PaooGame.Physics.Transform;

/**
 * @class PolygonShape
 * @brief Convex polygon physics shape used for collision detection and queries
 * Represents a polygon defined in local space and transformed into world space
 * using the entity Transform
 */
public class PolygonShape extends Shape {

    private Vector2[] vertices;

    public PolygonShape(Vector2[] vertices) {
        this.vertices = vertices;
    }

    /**
     * @brief Computes polygon vertices in world space
     * Applies rotation and translation from the Transform.
     * @param t Transform containing position and rotation
     * @return Array of world-space vertices
     */
    @Override
    public Vector2[] getWorldVertices(Transform t)
    {
        Vector2[] world = new Vector2[vertices.length];

        float cos = (float) Math.cos(t.rotation);
        float sin = (float) Math.sin(t.rotation);

        for (int i = 0; i < vertices.length; i++) {
            float x = vertices[i].x;
            float y = vertices[i].y;

            float rx = x * cos - y * sin;
            float ry = x * sin + y * cos;

            world[i] = new Vector2(
                    rx + t.position.x,
                    ry + t.position.y
            );
        }
        return world;
    }
    /**
     * @brief Projects the polygon onto a given axis
     * Used in Separating Axis Theorem collision detection.
     * @param axis Projection axis (ideally normalized)
     * @param t Transform of the shape
     * @return Projection interval
     */
    @Override
    public Projection project(Vector2 axis, Transform t) {
        Vector2[] world = getWorldVertices(t);

        float min = world[0].dot(axis);
        float max = min;
        for(int i = 1; i < world.length; i++) {
            float projection = world[i].dot(axis);

            if(projection < min) min = projection;
            if(projection > max) max = projection;
        }
        return new Projection(min, max);
    }
    /**
     * @brief Returns the farthest point in a given direction (support function)
     * @param dir Direction vector
     * @param t Transform of the shape
     * @return Farthest vertex in direction dir
     */
    @Override
    public Vector2 getSupport( Vector2 dir, Transform t ) {
        Vector2[] world = getWorldVertices(t);

        Vector2 best = world[0];
        float bestDot = best.dot(dir);
        for(int i = 1; i < world.length; i++) {
            float d = world[i].dot(dir);

            if(d > bestDot)
            {
                bestDot = d;
                best = world[i];
            }
        }
        return best;
    }

}
