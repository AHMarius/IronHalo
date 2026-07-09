package PaooGame.Physics.CollisionDetector;

import PaooGame.Math.Projection;
import PaooGame.Math.Vector2;
import PaooGame.Physics.colliders.Collider;
import PaooGame.Physics.shapes.CircleShape;
import PaooGame.Physics.shapes.Shape;

import java.util.ArrayList;
import java.util.List;

/**
 * @class SATCollisionDetector
 * @brief Collisio detection system based on the Separating Axis Theorem
 * Outputs a collision info containing
 *  -collision nornals
 *  -penetration depth
 *  -aproximate contact points
 */
public class SATCollisionDetector {
    /**
     * @brief Dispatches collision test depending on shape types
     * Ensures consitent normal direction
     * Handles all combinations between circles and convex polygons
     * @param a First collider
     * @param b Second collider
     * @return CollisionInfo if collision occurs, otherwise null
     */
    public CollisionInfo test(Collider a, Collider b) {
        Shape aShape = a.getShape();
        Shape bShape = b.getShape();

        if (aShape instanceof CircleShape && bShape instanceof CircleShape) return testCircleCircle(a, b);
        if (aShape instanceof CircleShape) return testCirclePolygon(a, b);
        if (bShape instanceof CircleShape) {
            CollisionInfo info = testCirclePolygon(b, a);
            if (info != null) {
                info.normal = info.normal.copy().scale(-1);
            }
            return info;
        }
        return testPolygonPolygon(a,b);
    }
    /**
     * @brief SAT test between a circle (A) and a polygon (B)
     * Axes used:
     * - Normals of polygon edges
     * - Axis from closest polygon vertex to circle center
     * Finds minimum overlap to determine collision normal and penetration.
     * @param a Circle collider
     * @param b Polygon collider
     * @return CollisionInfo if collision occurs, otherwise null
     */
    private  CollisionInfo testCirclePolygon(Collider a, Collider b) {
        CircleShape circle = (CircleShape) a.getShape();
        Vector2 center = a.getTransform().position;
        float radius = circle.getRadius();

        Vector2[] vertices = b.getShape().getWorldVertices(b.getTransform());
        List<Vector2> axes = new ArrayList<>();

        for(int i = 0; i < vertices.length; i++){
            Vector2 p1 = vertices[i];
            Vector2 p2 = vertices[(i+1)%vertices.length];

            Vector2 edge = p2.copy().sub(p1);
            Vector2 normal = new Vector2(-edge.y, edge.x).normalize();
            axes.add(normal);
        }

        Vector2 closest = vertices[0];
        float minDist = center.copy().sub(closest).dot(center.copy().sub(closest));
        for(Vector2 v : vertices){
            float dist = center.copy().sub(v).dot(center.copy().sub(v));
            if(dist < minDist){
                minDist = dist;
                closest = v;
            }
        }

        Vector2 axisToCircle = center.copy().sub(closest);
        if(axisToCircle.length()!=0)
        {
            axes.add(axisToCircle.normalize());
        }

        float minOverlap = Float.MAX_VALUE;
        Vector2 smallestAxis = null;
        for(Vector2 axis : axes){
            Projection projPoly = project(b,axis);

            float centerProj = center.dot(axis);
            Projection projCircle = new Projection(centerProj-radius,centerProj + radius);

            if(!projPoly.overlaps(projCircle)){
                return null;
            }

            float overlap = projPoly.getOverlap(projCircle);


            if(overlap<minOverlap)
            {
                minOverlap = overlap;
                smallestAxis = axis;
            }
        }
        if (smallestAxis == null) return null;
        Vector2 direction = b.getTransform().position.copy().sub(center);
        if(direction.dot(smallestAxis) < 0)
        {
            smallestAxis = smallestAxis.copy().scale(-1);
        }
        List<Vector2> contactPoints = new ArrayList<>();
        contactPoints.add(center.copy().sub(smallestAxis.copy().scale(radius)));
        CollisionInfo info = new CollisionInfo(a,b,smallestAxis,minOverlap,contactPoints);
        return info;
    }
    /**
     * @brief Collision test between two circles
     * Uses distance between centers and compares with sum of radii.
     * Computes collision normal and penetration depth directly.
     * @param a First circle collider
     * @param b Second circle collider
     * @return CollisionInfo if collision occurs, otherwise null
     */
    private  CollisionInfo testCircleCircle(Collider a, Collider b) {
        Vector2 posA = a.getTransform().position;
        Vector2 posB = b.getTransform().position;

        float rA = ((CircleShape) a.getShape()).getRadius();
        float rB = ((CircleShape) b.getShape()).getRadius();

        Vector2 delta = posB.copy().sub(posA);
        float distSq = delta.dot(delta);
        float radiusSum = rA + rB;

        if(distSq > radiusSum*radiusSum) {
            return  null;
        }

        float dist = (float) Math.sqrt(distSq);
        Vector2 normal = (dist == 0) ? new Vector2(1,0) : delta.copy().scale(1.0f/dist);
        List<Vector2> contacts = new ArrayList<>();
        contacts.add(posA.copy().add(normal.copy().scale(rA)));
      return new CollisionInfo(a,b,normal,radiusSum-dist,contacts);
    }
    /**
     * @brief SAT test between two convex polygons
     * Uses edge normals from both polygons as separating axes.
     * Determines collision using minimum overlap axis.
     * @param a First polygon collider
     * @param b Second polygon collider
     * @return CollisionInfo if collision occurs, otherwise null
     */
    private CollisionInfo testPolygonPolygon(Collider a, Collider b) {
        List<Vector2> axes = new ArrayList<Vector2>();
        axes.addAll(getAxis(a));
        axes.addAll(getAxis(b));

        float minOverlap = Float.MAX_VALUE;
        Vector2 smallestAxis = null;
        for (Vector2 axis : axes) {
            axis = axis.copy().normalize();

            Projection projA = project(a, axis);
            Projection projB = project(b, axis);

            if(!projA.overlaps(projB)) return  null;
            float overlap = projA.getOverlap(projB);
            if (overlap < minOverlap) {
                minOverlap = overlap;
                smallestAxis = axis;
            }

        }
        if (smallestAxis == null) return null;
        Vector2 direction = b.getTransform().position.copy().sub(a.getTransform().position);
        if(direction.dot(smallestAxis) < 0) {
            smallestAxis = smallestAxis.copy().scale(-1);
        }
        List<Vector2> contacts = new ArrayList<>();

        contacts.add(
                a.getTransform().position.copy()
                        .add(smallestAxis.copy().scale(minOverlap * 0.5f))
        );
        CollisionInfo info = new CollisionInfo(
                a,
                b,
                smallestAxis,
                minOverlap,
               contacts);
        return info;
    }
    /**
     * @brief Generates separating axes from polygon edges
     * Each edge produces a perpendicular normalized axis.
     * @param col Collider with polygon shape
     * @return List of axes
     */
    public List<Vector2> getAxis(Collider col) {
        List<Vector2> axes = new ArrayList<>();
        Vector2[] vertices = col.getShape().getWorldVertices(col.getTransform());
        if(vertices == null || vertices.length == 0) return axes;
        for(int i = 0; i < vertices.length; i++){
            Vector2 p1 = vertices[i];
            Vector2 p2 = vertices[(i+1)%vertices.length];

            Vector2 edge = p2.copy().sub(p1);
            Vector2 normal = new Vector2(-edge.y, edge.x).normalize();

            axes.add(normal);
        }
        return axes;
    }
    /**
     * @brief Projects a collider onto a given axis
     * Used in SAT overlap testing.
     * @param col Collider to project
     * @param axis Projection axis
     * @return Projection interval
     */
    public Projection project(Collider col, Vector2 axis) {
        return col.getShape().project(axis, col.getTransform());
    }
}
