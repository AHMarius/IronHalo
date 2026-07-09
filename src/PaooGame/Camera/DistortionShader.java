package PaooGame.Camera;

import java.awt.image.BufferedImage;

public class DistortionShader {

    private boolean enabled = true;
    private float amplitude = 5.0f;   // pixels
    private float wavelength = 60.0f; // bigger = smoother waves
    private float phase = 0.8f;

    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public boolean isEnabled() { return enabled; }
    public void setAmplitude(float amplitude) { this.amplitude = Math.max(0f, amplitude); }
    public void setWavelength(float wavelength) { this.wavelength = Math.max(1f, wavelength); }
    public void setPhase(float phase) { this.phase = phase; }

    public BufferedImage apply(BufferedImage src) {
        if (!enabled || src == null) return src;

        int w = src.getWidth();
        int h = src.getHeight();

        int[] pixels = src.getRGB(0, 0, w, h, null, 0, w);
        int[] outPx = new int[w * h];

        for (int y = 0; y < h; y++) {
            float shift = (float)Math.sin((y / wavelength) + phase) * amplitude;

            for (int x = 0; x < w; x++) {
                int sx = clamp((int)(x + shift), 0, w - 1);
                outPx[y * w + x] = pixels[y * w + sx];
            }
        }

        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        out.setRGB(0, 0, w, h, outPx, 0, w);
        return out;
    }
    public void update()
    {
        phase+=0.06f;
    }
    private int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }
}