package PaooGame.Camera;

import java.awt.image.BufferedImage;

public class ScanlineShader {

    private boolean enabled = true;

    private float intensity = 0.15f; // 0..1
    private float frequency = 0.3f;  // scanline density
    private float phase = 0.0f;

    // control animation speed
    private float speed = 2.4f;

    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public boolean isEnabled() { return enabled; }
    public void setIntensity(float intensity) { this.intensity = clamp01(intensity); }
    public void setFrequency(float frequency) { this.frequency = Math.max(0.01f, frequency); }
    public void setSpeed(float speed) { this.speed = speed; }

    public void setPhase(float phase) { this.phase = phase; }

    public void update() {
        // smooth animation (60 FPS friendly)
        phase += 0.03f * speed;
    }

    public BufferedImage apply(BufferedImage src) {
        if (!enabled || src == null) return src;

        int w = src.getWidth();
        int h = src.getHeight();

        int[] pixels = src.getRGB(0, 0, w, h, null, 0, w);

        for (int y = 0; y < h; y++) {

            // animated wave (THIS is what gives motion)
            float wave = (float)Math.sin(y * frequency + phase);

            // normalize to 0..1
            float line = 0.5f + 0.5f * wave;

            float factor = 1.0f - intensity * line;

            for (int x = 0; x < w; x++) {

                int idx = y * w + x;
                int argb = pixels[idx];

                int a = (argb >>> 24) & 0xFF;
                int r = (argb >>> 16) & 0xFF;
                int g = (argb >>>  8) & 0xFF;
                int b =  argb & 0xFF;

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