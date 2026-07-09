package PaooGame.Camera;

import PaooGame.Entities.Entity;
import PaooGame.Exceptions.Camera.*;
import PaooGame.Math.Vector2;
import PaooGame.Physics.Transform;
import PaooGame.Game;

import java.awt.*;

/**
 * @class Camera
 * @brief Handles view transformation and target following.
 * This class implements a singleton camera that follows a target entity
 * with smoothing. It also supports a fixed vertical position and optional
 * lighting effects via a LightMask.
 */
public class Camera {

    private static Camera instance;

    private float x;
    private float targetX;

    private float smoothing = 0.08f;
    private float fixedY = 0;

    private Entity target;
    private boolean followTarget = true;

    private Camera() {
        if (instance != null) {
            throw new CameraSingletonViolationException("Camera instance already exists.");
        }
    }

    private LightMask lightMask;

    public static Camera getInstance() {
        if (instance == null) instance = new Camera();
        return instance;
    }

    public void setTarget(Entity target) {
        if (target == null) {
            throw new CameraTargetNullException("Camera target cannot be null.");
        }
        this.target = target;
    }

    public void setFollow(boolean followTarget) {
        this.followTarget = followTarget;
    }

    public void setFixedY(float y) {
        if (Float.isNaN(y) || Float.isInfinite(y)) {
            throw new InvalidCameraStateException("Fixed Y value is invalid.");
        }
        this.fixedY = y;
    }

    public void setLightMask(LightMask lightMask) {
        this.lightMask = lightMask;
    }

    /**
     * @brief Updates the camera position and lighting.
     * Smoothly interpolates toward the target's position if following is enabled.
     * Updates the light mask position relative to the target.
     */
    public void update() {

        if (followTarget) {
            if (target == null) {
                throw new CameraTargetNullException("Camera target is required when follow mode is enabled.");
            }
            Transform t = target.getTransform();
            if (t == null) {
                throw new CameraTransformException("Target transform is null.");
            }
            targetX = t.position.x;
        }
        if (Float.isNaN(x) || Float.isNaN(targetX) || Float.isInfinite(x) || Float.isInfinite(targetX)) {
            throw new InvalidCameraStateException("Camera position state is invalid.");
        }

        x += (targetX - x) * smoothing;

        if (lightMask != null && target != null) {
            int w = Game.getInstance().getWidth();
            int h = Game.getInstance().getHeight();
            if (w <= 0 || h <= 0) {
                throw new CameraProjectionException("Invalid screen dimensions for camera projection.");
            }
            Transform t = target.getTransform();
            if (t == null) {
                throw new CameraTransformException("Target transform is null.");
            }
            float sx = worldToScreenX(t.position.x, w);
            float sy = t.position.y;
            lightMask.setCenter(new Vector2(sx, sy));
        }
    }

    /**
     * @param g Graphics context.
     * @brief Renders camera-related effects.
     * Currently used to render the light mask overlay.
     */
    public void render(Graphics g) {
        if (g == null) {
            throw new InvalidCameraStateException("Graphics context cannot be null.");
        }
        if (lightMask != null) {
            lightMask.render(g);
        }
    }
    public void setSmoothing(float smoothing) {
        if (Float.isNaN(smoothing) || Float.isInfinite(smoothing) || smoothing < 0f || smoothing > 1f) {
            throw new CameraSmoothingException("Camera smoothing must be in the interval [0, 1].");
        }
        this.smoothing = smoothing;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return fixedY;
    }
    public float worldToScreenX(float wx, int screenWidth) {
        if (screenWidth <= 0) {
            throw new CameraProjectionException("Screen width must be positive.");
        }
        return wx - x + screenWidth * 0.5f;
    }

    public float worldToScreenY(float wy, int screenHeight) {
        if (screenHeight <= 0) {
            throw new CameraProjectionException("Screen height must be positive.");
        }
        return wy - fixedY + screenHeight * 0.5f;
    }
   /**
     * @brief Converts screen coordinates to world space.
     * @param sx Screen X coordinate.
     * @param sy Screen Y coordinate.
     * @param screenWidth Screen width.
     * @param screenHeight Screen height.
     * @return Corresponding world position as a Vector2.
     */
   public Vector2 screenToWorld(float sx, float sy, int screenWidth, int screenHeight) {
       if (screenWidth <= 0 || screenHeight <= 0) {
           throw new CameraProjectionException("Screen dimensions must be positive.");
       }

       float wx = sx + x - screenWidth * 0.5f;
       float wy = sy + fixedY - screenHeight * 0.5f;
       return new Vector2(wx, wy);
   }
}