package PaooGame.Physics.shapes;

import PaooGame.Math.Projection;
import PaooGame.Math.Vector2;
import PaooGame.Physics.Transform;

/**
 * @class CircleShape
 * @brief Circular collision shape defined by a radius.
 * Used in SAT projections, raycasts, and circle-based collision detection.
 * The circle is positioned via its Transform position.
 */
public class CircleShape extends Shape {
    float radius;

    public CircleShape(float radius, Vector2 center) {
        this.radius = radius;
    }

    /**
     * @param axis Axis to project onto
     * @param t    Transform of the circle
     * @return Projection interval (min/max)
     * @brief Projects the circle onto an axis (SAT support).
     * Circle projection is always symmetric around its center projection.
     */
    @Override
    public Projection project(Vector2 axis, Transform t) {
        Vector2 n = axis.copy().normalize();

        float centerProjection = t.position.dot(n);
        return new Projection(centerProjection - radius, centerProjection + radius);
    }

    /**
     * @param t Transform of the circle
     * @return Empty vertex array
     * @brief Circle has no vertices; returns empty array.
     * Kept for compatibility with polygon-based systems.
     */
    @Override
    public Vector2[] getWorldVertices(Transform t) {
        return new Vector2[0];
    }

    @Override
    public Vector2 getSupport(Vector2 dir, Transform t) {
        Vector2 n = dir.copy().normalize();
        return t.position.copy().add(n.scale(radius));
    }

    public float getRadius() {
        return radius;
    }
}