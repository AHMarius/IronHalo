package PaooGame.Camera;

import PaooGame.Exceptions.Lighting.GraphicsContextException;
import PaooGame.Exceptions.Lighting.LightMaskInvalidRadiusException;
import PaooGame.Exceptions.Lighting.LightMaskNotInitializedException;
import PaooGame.Exceptions.Lighting.LightMaskOutOfBoundsException;
import PaooGame.Exceptions.Lighting.LightMaskRenderException;
import PaooGame.Game;
import PaooGame.Math.Vector2;
import PaooGame.Scene.LevelRegistry;
import PaooGame.Scene.Scene;

import java.awt.*;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;

/**
 * @class LightMask
 * @brief Renders a radial lighting mask centered on a point.
 * This class creates a screen-space overlay that simulates a light
 * source by drawing a radial gradient: transparent at the center
 * and dark toward the edges.
 */
public class LightMask {


    private Vector2 center;
    private int radius = 650;
    private boolean enabled = true;

    public void setCenter(Vector2 center) {
        if (center == null) {
            throw new LightMaskNotInitializedException("Light mask center cannot be null.");
        }

        if (Float.isNaN(center.x) || Float.isNaN(center.y)
                || Float.isInfinite(center.x) || Float.isInfinite(center.y)) {
            throw new LightMaskOutOfBoundsException("Light mask center contains invalid coordinates.");
        }

        this.center = center;
    }

    public void setRadius(int radius) {
        if (radius <= 0) {
            throw new LightMaskInvalidRadiusException("Light mask radius must be positive.");
        }

        this.radius = radius;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * @brief Renders the light mask overlay.
     * Creates a radial gradient centered at the light position,
     * with transparency at the center and darkness at the edges.
     * The result is drawn over the entire screen.
     *
     * @param g Graphics context.
     */
    public void render(Graphics g) {

        if (!enabled) {
            return;
        }

        if (g == null) {
            throw new GraphicsContextException("Graphics context is null.");
        }

        if (center == null) {
            throw new LightMaskNotInitializedException("Light mask center was not initialized.");
        }

        try {

            radius = 670;

            Scene scene = Game.getInstance()
                    .getSceneManager()
                    .getSceneCurrent();

            if (scene != null && scene.getId() == LevelRegistry.SHOP) {
                radius = 3700;
            }

            int w = Game.getInstance().getWidth();
            int h = Game.getInstance().getHeight();

            if (w <= 0 || h <= 0) {
                throw new LightMaskRenderException("Invalid screen dimensions.");
            }

            BufferedImage mask = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);

            Graphics2D g2 = mask.createGraphics();

            if (g2 == null) {
                throw new GraphicsContextException("Failed to create Graphics2D context.");
            }

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            RadialGradientPaint paint = new RadialGradientPaint(
                    new Point2D.Float(center.x, center.y),
                    radius,
                    new float[]{0.0f, 1.0f},
                    new Color[]{
                            new Color(0, 0, 0, 0),
                            new Color(0, 0, 0, 220)
                    }
            );

            g2.setPaint(paint);
            g2.fillRect(0, 0, w, h);
            g2.setPaint(new Color(0, 0, 0, 220));
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_ATOP));

            g2.dispose();

            g.drawImage(mask, 0, 0, null);

        } catch (LightMaskInvalidRadiusException
                 | LightMaskNotInitializedException
                 | LightMaskOutOfBoundsException
                 | GraphicsContextException e) {

            throw e;

        } catch (Exception e) {

            throw new LightMaskRenderException(
                    "Failed to render light mask: " + e.getMessage()
            );
        }
    }
}