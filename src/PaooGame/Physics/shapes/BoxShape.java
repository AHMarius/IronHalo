package PaooGame.Physics.shapes;

import PaooGame.Math.Projection;
import PaooGame.Math.Vector2;
import PaooGame.Physics.Transform;

/**
 * @class BoxShape
 * @brief Axis-aligned rectangle shape defined by half extents, supporting rotation via transform.
 * Used in SAT collision detection, raycasts, and physics queries.
 */
public class BoxShape extends Shape {
    Vector2 halfExtent;

    public BoxShape(Vector2 halfExtent) {
        this.halfExtent = halfExtent;
    }

    /**
     * @param t Transform containing position and rotation
     * @return Array of 4 world-space vertices
     * @brief Computes world-space vertices of the box.
     * Applies rotation and translation from the transform.
     */
    @Override
    public Vector2[] getWorldVertices(Transform t) {
        float cos = (float) Math.cos(t.rotation);
        float sin = (float) Math.sin(t.rotation);
        Vector2[] vertices = new Vector2[4];

        Vector2[] local = new Vector2[]{new Vector2(-halfExtent.x, -halfExtent.y), new Vector2(halfExtent.x, -halfExtent.y), new Vector2(halfExtent.x, halfExtent.y), new Vector2(-halfExtent.x, halfExtent.y),};
        for (int i = 0; i < 4; i++) {
            float x = local[i].x;
            float y = local[i].y;

            float rx = x * cos - y * sin;
            float ry = x * sin + y * cos;

            vertices[i] = new Vector2(rx + t.position.x, ry + t.position.y);
        }
        return vertices;
    }

    /**
     * @param axis Direction to project onto
     * @param t    Transform of the box
     * @return Projection interval (min/max)
     * @brief Projects the box onto a given axis.
     */
    @Override
    public Projection project(Vector2 axis, Transform t) {
        Vector2[] vertices = getWorldVertices(t);

        float min = vertices[0].dot(axis);
        float max = min;
        for (int i = 1; i < 4; i++) {
            float projection = vertices[i].dot(axis);

            if (projection < min) min = projection;
            if (projection > max) max = projection;
        }
        return new Projection(min, max);
    }

    /**
     * @param dir Direction vector
     * @param t   Transform of the box
     * @return Vertex farthest along direction
     * @brief Returns the farthest point in a given direction (support function).
     */
    @Override
    public Vector2 getSupport(Vector2 dir, Transform t) {
        Vector2[] vertices = getWorldVertices(t);

        Vector2 best = vertices[0];
        float bestDot = best.dot(dir);
        for (int i = 1; i < 4; i++) {
            float dot = vertices[i].dot(dir);

            if (dot > bestDot) {
                bestDot = dot;
                best = vertices[i];
            }
        }
        return best;
    }

    public Vector2 getHalfExtents() {
        return halfExtent;
    }
}
