package PaooGame.Camera;

import PaooGame.Scene.LevelRegistry;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

public class NebulaFogShader {

    private boolean enabled = true;

    private float strength = 0.12f;
    private float noiseScale = 0.055f;
    private float edgeBoost = 0.55f;

    private int downscale = 1024; // 2 = half, 4 = quarter, 8 = very fast

    private Color fogColor = new Color(130, 70, 255, 15);

    private int cachedW = -1;
    private int cachedH = -1;
    private int smallW = 1;
    private int smallH = 1;

    private BufferedImage resultImage;
    private BufferedImage fogOverlay;

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public void setStrength(float strength) {
        this.strength = clamp01(strength);
    }

    public void setNoiseScale(float noiseScale) {
        this.noiseScale = Math.max(0.001f, noiseScale);
    }

    public void setEdgeBoost(float edgeBoost) {
        this.edgeBoost = clamp01(edgeBoost);
    }

    public void setDownscale(int downscale) {
        this.downscale = Math.max(1, downscale);
        this.cachedW = -1;
    }

    public void setFogColor(Color fogColor) {
        if (fogColor != null) {
            this.fogColor = fogColor;
        }
    }

    public void setFogThemeForScene(int sceneId) {
        switch (sceneId) {
            case LevelRegistry.LEVEL_1:
            case LevelRegistry.BOSS_1:
                fogColor = new Color(110, 70, 45, 15);   // iron rust
                break;

            case LevelRegistry.LEVEL_2:
            case LevelRegistry.BOSS_2:
                fogColor = new Color(230, 230, 235, 15);  // platinum
                break;

            case LevelRegistry.LEVEL_3:
            case LevelRegistry.BOSS_3:
                fogColor = new Color(95, 0, 160, 15);     // void purple
                break;

            default:
                fogColor = new Color(130, 70, 255, 15);
                break;
        }
    }

    public BufferedImage apply(BufferedImage src) {
        if (!enabled || src == null) {
            return src;
        }

        int w = src.getWidth();
        int h = src.getHeight();

        ensureCapacity(w, h);

        Graphics2D outG = resultImage.createGraphics();
        outG.setComposite(AlphaComposite.Src);
        outG.drawImage(src, 0, 0, null);

        Graphics2D fogG = fogOverlay.createGraphics();
        fogG.setComposite(AlphaComposite.Src);
        fogG.setColor(new Color(0, 0, 0, 0));
        fogG.fillRect(0, 0, smallW, smallH);

        int fr = fogColor.getRed();
        int fg = fogColor.getGreen();
        int fb = fogColor.getBlue();
        int fa = fogColor.getAlpha();

        float cx = smallW * 0.5f;
        float cy = smallH * 0.5f;
        float maxDist = (float) Math.sqrt(cx * cx + cy * cy);

        int[] fogPixels = new int[smallW * smallH];

        for (int y = 0; y < smallH; y++) {
            int yw = y * smallW;

            for (int x = 0; x < smallW; x++) {
                float dx = x - cx;
                float dy = y - cy;

                float dist = (float) Math.sqrt(dx * dx + dy * dy) / maxDist;
                float edge = clamp01(dist * edgeBoost);

                float n = noise(x, y) * 0.65f + 0.35f;

                float fogMix = strength * (0.45f + 0.55f * n + edge * 0.40f);

                int a = clamp255((int) (fa * fogMix));
                int r = clamp255((int) (fr * fogMix));
                int g = clamp255((int) (fg * fogMix));
                int b = clamp255((int) (fb * fogMix));

                fogPixels[yw + x] = (a << 24) | (r << 16) | (g << 8) | b;
            }
        }

        fogOverlay.setRGB(0, 0, smallW, smallH, fogPixels, 0, smallW);

        fogG.setComposite(AlphaComposite.SrcOver);
        fogG.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR
        );
        fogG.drawImage(fogOverlay, 0, 0, w, h, null);

        fogG.dispose();
        outG.dispose();

        return resultImage;
    }

    private void ensureCapacity(int w, int h) {
        if (w == cachedW && h == cachedH && resultImage != null && fogOverlay != null) {
            return;
        }

        cachedW = w;
        cachedH = h;

        smallW = Math.max(1, w / downscale);
        smallH = Math.max(1, h / downscale);

        resultImage = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        fogOverlay = new BufferedImage(smallW, smallH, BufferedImage.TYPE_INT_ARGB);
    }

    private float noise(int x, int y) {
        int sx = (int) (x * noiseScale * 1024.0f);
        int sy = (int) (y * noiseScale * 1024.0f);

        int n = sx * 374761393 + sy * 668265263;
        n = (n ^ (n >>> 13)) * 1274126177;
        n ^= (n >>> 16);

        return (n & 0x7fffffff) / (float) 0x7fffffff;
    }

    private int clamp255(int v) {
        return Math.max(0, Math.min(255, v));
    }

    private float clamp01(float v) {
        return Math.max(0f, Math.min(1f, v));
    }

    public boolean isEnabled() {
        return enabled;
    }
}