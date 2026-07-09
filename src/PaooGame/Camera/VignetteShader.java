package PaooGame.Camera;

import java.awt.image.BufferedImage;

public class VignetteShader {

    private boolean enabled = false;
    private float strength = 0.25f; // 0..1
    private float radius   = 1f; // 0..1 (smaller = darker edges sooner)
    private float softness = 0.30f; // 0..1

    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public boolean isEnabled() { return enabled; }
    public void setStrength(float strength) { this.strength = clamp01(strength); }
    public void setRadius(float radius) { this.radius = clamp01(radius); }
    public void setSoftness(float softness) { this.softness = clamp01(softness); }

    public BufferedImage apply(BufferedImage src) {
        if (!enabled || src == null) return src;

        int w = src.getWidth();
        int h = src.getHeight();

        int[] pixels = src.getRGB(0, 0, w, h, null, 0, w);

        float cx = w * 0.5f;
        float cy = h * 0.5f;
        float maxDist = (float)Math.sqrt(cx * cx + cy * cy);

        float inner = radius * maxDist;
        float outer = inner + softness * maxDist;
        if (outer <= inner) outer = inner + 1f;

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int idx = y * w + x;
                int argb = pixels[idx];

                int a = (argb >>> 24) & 0xFF;
                int r = (argb >>> 16) & 0xFF;
                int g = (argb >>>  8) & 0xFF;
                int b =  argb         & 0xFF;

                float dx = x - cx;
                float dy = y - cy;
                float dist = (float)Math.sqrt(dx * dx + dy * dy);

                float t = clamp01((dist - inner) / (outer - inner));
                float factor = 1.0f - strength * t * t;

                r = clamp255((int)(r * factor));
                g = clamp255((int)(g * factor));
                b = clamp255((int)(b * factor));

                pixels[idx] = (a << 24) | (r << 16) | (g << 8) | b;
            }
        }

        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        out.setRGB(0, 0, w, h, pixels, 0, w);
        return out;
    }

    private int clamp255(int v) {
        return Math.max(0, Math.min(255, v));
    }

    private float clamp01(float v) {
        return Math.max(0f, Math.min(1f, v));
    }
}