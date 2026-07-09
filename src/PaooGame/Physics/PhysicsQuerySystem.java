package PaooGame.Physics;

import PaooGame.Math.Vector2;
import PaooGame.Physics.colliders.Collider;
import PaooGame.Physics.shapes.BoxShape;
import PaooGame.Physics.shapes.CircleShape;
import PaooGame.Physics.shapes.PolygonShape;

import java.util.List;

/**
 * @class PhysicsQuerySystem
 * @brief Provides raycasting and shape castign queries against physics collides
 * Suport for Ray vs Circle/Box/Polygon
 * Support for CircleCast vs Circle/Box/Polygon
 * Used for gameplay queries such as visiom, shooting and overlap checks
 */
public class PhysicsQuerySystem {
    private final float minDist = 1e-6F;
    private List<Collider> colliders;

    /**
     * @param origin    Ray origin in world space
     * @param direction Ray direction
     * @param distance  Maximum ray lenght
     * @return Closest raycastHit or null if there's no hit
     * @brief Performs a raycast against all colliders in the world
     * Finds the closest ineraction point along the ray direction
     */
    public RaycastHit raycast(Vector2 origin, Vector2 direction, float distance) {
        RaycastHit closestHit = null;
        float closestDistance = distance;
        for (Collider collider : colliders) {
            if (!collider.isEnabled()) continue;

            Vector2 shapePos = collider.getTransform().position;

            if (collider.getShape() instanceof CircleShape) {
                CircleShape shape = (CircleShape) collider.getShape();
                float radius = shape.getRadius();

                Vector2 oc = origin.copy().sub(shapePos);
                float a = direction.dot(direction);
                float b = 2.0f * oc.dot(direction);
                float c = oc.dot(oc) - radius * radius;
                float delta = b * b - 4 * a * c;

                if (delta >= 0) {
                    float t = (-b - (float) Math.sqrt(delta)) / (2.0f * a);
                    if (t > 0 && t < closestDistance) {
                        Vector2 point = origin.copy().add(direction.copy().scale(t));
                        Vector2 normal = point.sub(shapePos).normalize();
                        closestHit = new RaycastHit(point, normal, t, collider, collider.getEntity());
                        closestDistance = t;
                    }
                }

            } else if (collider.getShape() instanceof BoxShape) {
                BoxShape box = (BoxShape) collider.getShape();
                Vector2 halfExtents = box.getHalfExtents();

                float tMin = Float.NEGATIVE_INFINITY;
                float tMax = Float.POSITIVE_INFINITY;
                Vector2 normalMin = new Vector2(0, 0);

                for (int i = 0; i < 2; i++) {
                    float originCoord = (i == 0) ? origin.x - shapePos.x : origin.y - shapePos.y;
                    float dirCoord = (i == 0) ? direction.x : direction.y;
                    float extentCoord = (i == 0) ? halfExtents.x : halfExtents.y;
                    if (Math.abs(dirCoord) < minDist) {
                        if (Math.abs(originCoord) > extentCoord) {
                            tMin = Float.POSITIVE_INFINITY;
                            tMax = Float.NEGATIVE_INFINITY;
                            break;
                        }
                        continue;
                    } else {
                        float t1 = (-extentCoord - originCoord) / dirCoord;
                        float t2 = (extentCoord - originCoord) / dirCoord;

                        if (t1 > t2) {
                            float temp = t1;
                            t1 = t2;
                            t2 = temp;
                        }

                        if (t1 > tMin) {
                            tMin = t1;
                            normalMin = (i == 0) ? new Vector2(-Math.signum(dirCoord), 0) : new Vector2(0, -Math.signum(dirCoord));
                        }
                        tMax = Math.min(tMax, t2);
                    }
                }

                if (tMin < tMax && tMin > 0 && tMin < closestDistance) {
                    Vector2 point = origin.copy().add(direction.copy().scale(tMin));
                    closestHit = new RaycastHit(point, normalMin, tMin, collider, collider.getEntity());
                    closestDistance = tMin;
                }
            } else if (collider.getShape() instanceof PolygonShape) {
                PolygonShape poly = (PolygonShape) collider.getShape();
                Vector2[] verts = poly.getWorldVertices(collider.getTransform());

                for (int i = 0; i < verts.length; i++) {
                    Vector2 a = verts[i];
                    Vector2 b = verts[(i + 1) % verts.length];

                    Vector2 edge = b.copy().sub(a);
                    Vector2 normal = new Vector2(edge.y, -edge.x).normalize();
                    if (normal.dot(direction) > 0) {
                        normal = normal.scale(-1);
                    }
                    float denom = normal.dot(direction);

                    if (Math.abs(denom) < minDist) continue; // parallel

                    float t = normal.dot(a.copy().sub(origin)) / denom;

                    if (t < 0 || t > closestDistance) continue;

                    Vector2 hitPoint = origin.copy().add(direction.copy().scale(t));

                    // Check if inside segment
                    Vector2 ap = hitPoint.copy().sub(a);
                    float proj = ap.dot(edge) / edge.dot(edge);

                    if (proj >= 0 && proj <= 1) {
                        closestHit = new RaycastHit(hitPoint, normal, t, collider, collider.getEntity());
                        closestDistance = t;
                    }
                }
            }


        }

        return closestHit;
    }

    /**
     * @param origin    Starting point of the cast
     * @param direction Movement direction of the cast
     * @param radius    Radius of the sweeping circle
     * @param distance  Maximum travel distance
     * @return Closest RaycaastHit or null
     * @brief Performs a thick raycast against all coliders in the world
     * This simulates a swept circle moving along a ray direction used for
     * -Player movement collision prediction
     * -Bullet/ projectile thickness simulation
     * -Area based ray qureies
     */
    public RaycastHit circleCast(Vector2 origin, Vector2 direction, float radius, float distance) {
        RaycastHit closestHit = null;
        float closestDistance = distance;
        Vector2 dir = direction.copy().normalize();
        for (Collider collider : colliders) {
            if (!collider.isEnabled()) continue;
            Vector2 shapePos = collider.getTransform().position;
            if (collider.getShape() instanceof CircleShape) {
                CircleShape shape = (CircleShape) collider.getShape();
                float radius2 = shape.getRadius() + radius;

                Vector2 oc = origin.copy().sub(shapePos);
                float a = dir.dot(dir);
                float b = 2.0f * oc.dot(dir);
                float c = oc.dot(oc) - radius2 * radius2;
                float delta = b * b - 4 * a * c;
                if (delta >= 0) {
                    float t = (-b - (float) Math.sqrt(delta)) / (2.0f * a);
                    if (t > 0 && t < closestDistance) {
                        Vector2 point = origin.add(dir.scale(t));
                        Vector2 normal = point.sub(shapePos).normalize();
                        closestHit = new RaycastHit(point, normal, t, collider, collider.getEntity());
                        closestDistance = t;
                    }
                }
            } else if (collider.getShape() instanceof BoxShape) {
                BoxShape box = (BoxShape) collider.getShape();
                Vector2 halfExtents = box.getHalfExtents().add(new Vector2(radius, radius));

                float tMin = Float.NEGATIVE_INFINITY;
                float tMax = Float.POSITIVE_INFINITY;
                Vector2 normalMin = new Vector2(0, 0);
                for (int i = 0; i < 2; i++) {
                    float originCoord = (i == 0) ? origin.x - shapePos.x : origin.y - shapePos.y;
                    float dirCoord = (i == 0) ? dir.x : dir.y;
                    float extentCoord = (i == 0) ? halfExtents.x : halfExtents.y;
                    if (Math.abs(dirCoord) < minDist) {
                        if (Math.abs(originCoord) > extentCoord) {
                            tMin = Float.POSITIVE_INFINITY;
                            tMax = Float.NEGATIVE_INFINITY;
                            break;
                        }
                        continue;
                    } else {
                        float t1 = (-extentCoord - originCoord) / dirCoord;
                        float t2 = (extentCoord - originCoord) / dirCoord;
                        if (t1 > t2) {
                            float temp = t1;
                            t1 = t2;
                            t2 = temp;
                        }
                        if (t1 > tMin) {
                            tMin = t1;
                            normalMin = (i == 0) ? new Vector2(-Math.signum(dirCoord), 0) : new Vector2(0, -Math.signum(dirCoord));
                        }
                        tMax = Math.min(tMax, t2);
                    }

                    if (tMin < tMax && tMin > 0 && tMin < closestDistance) {
                        Vector2 point = origin.add(dir.scale(tMin));
                        closestHit = new RaycastHit(point, normalMin, tMin, collider, collider.getEntity());
                        closestDistance = tMin;
                    }
                }
            } else if (collider.getShape() instanceof PolygonShape) {
                PolygonShape poly = (PolygonShape) collider.getShape();
                Vector2[] verts = poly.getWorldVertices(collider.getTransform());

                for (int i = 0; i < verts.length; i++) {
                    Vector2 a = verts[i];
                    Vector2 b = verts[(i + 1) % verts.length];

                    Vector2 edge = b.copy().sub(a);
                    Vector2 normal = new Vector2(edge.y, -edge.x).normalize();
                    if (normal.dot(direction) > 0) {
                        normal = normal.scale(-1);
                    }
                    Vector2 inflatedA = a.copy().add(normal.copy().scale(radius));

                    float denom = normal.dot(dir);
                    if (Math.abs(denom) < minDist) continue;

                    float t = normal.dot(inflatedA.copy().sub(origin)) / denom;

                    if (t < 0 || t > closestDistance) continue;

                    Vector2 hitPoint = origin.copy().add(dir.copy().scale(t));

                    Vector2 ap = hitPoint.copy().sub(a);
                    float proj = ap.dot(edge) / edge.dot(edge);

                    if (proj >= 0 && proj <= 1) {
                        closestHit = new RaycastHit(hitPoint, normal, t, collider, collider.getEntity());
                        closestDistance = t;
                    }
                }

                for (int i = 0; i < verts.length; i++) {
                    Vector2 center = verts[i];

                    Vector2 oc = origin.copy().sub(center);

                    float a = dir.dot(dir);
                    float b = 2.0f * oc.dot(dir);
                    float c = oc.dot(oc) - radius * radius;

                    float delta = b * b - 4 * a * c;

                    if (delta >= 0) {
                        float t = (-b - (float) Math.sqrt(delta)) / (2.0f * a);

                        if (t > 0 && t < closestDistance) {
                            Vector2 point = origin.copy().add(dir.copy().scale(t));
                            Vector2 normal = point.copy().sub(center).normalize();

                            closestHit = new RaycastHit(point, normal, t, collider, collider.getEntity());
                            closestDistance = t;
                        }
                    }
                }
            }
        }
        return closestHit;
    }
    /**
     * @param colliders List of active colliders in the world
     * @brief Updates the active collider list used for physocs queries
     */
    public void update(List<Collider> colliders) {
        this.colliders = colliders;
    }
}

