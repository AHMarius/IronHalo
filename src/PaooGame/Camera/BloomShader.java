package PaooGame.Camera;

import java.awt.*;
import java.awt.image.BufferedImage;

public class BloomShader {

    private boolean enabled = false;

    private float threshold = 0.72f;
    private float strength  = 0.85f;

    private int blurPasses = 1;
    private int downscale  = 128; // 2 = half resolution

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public void setThreshold(float threshold) {
        this.threshold = clamp01(threshold);
    }

    public void setStrength(float strength) {
        this.strength = Math.max(0f, strength);
    }

    public void setBlurPasses(int blurPasses) {
        this.blurPasses = Math.max(1, blurPasses);
    }

    public void setDownscale(int downscale) {
        this.downscale = Math.max(1, downscale);
    }

    public BufferedImage apply(BufferedImage src) {

        if (!enabled || src == null)
            return src;

        int w = src.getWidth();
        int h = src.getHeight();

        int smallW = Math.max(1, w / downscale);
        int smallH = Math.max(1, h / downscale);

        BufferedImage small = new BufferedImage(
                smallW,
                smallH,
                BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D g2 = small.createGraphics();

        g2.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR
        );

        g2.drawImage(src, 0, 0, smallW, smallH, null);
        g2.dispose();

        int[] pixels = small.getRGB(0, 0, smallW, smallH, null, 0, smallW);

        int threshold255 = (int)(threshold * 255.0f);

        for (int i = 0; i < pixels.length; i++) {

            int argb = pixels[i];

            int a = (argb >>> 24) & 0xFF;
            int r = (argb >>> 16) & 0xFF;
            int g = (argb >>>  8) & 0xFF;
            int b =  argb         & 0xFF;

            int lum = (r + g + b) / 3;

            if (lum < threshold255) {
                pixels[i] = (a << 24);
            }
        }

        for (int p = 0; p < blurPasses; p++) {
            pixels = blur3x3(pixels, smallW, smallH);
        }

        BufferedImage blurredSmall = new BufferedImage(
                smallW,
                smallH,
                BufferedImage.TYPE_INT_ARGB
        );

        blurredSmall.setRGB(0, 0, smallW, smallH, pixels, 0, smallW);

        BufferedImage bloomFull = new BufferedImage(
                w,
                h,
                BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D bloomG = bloomFull.createGraphics();

        bloomG.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR
        );

        bloomG.drawImage(blurredSmall, 0, 0, w, h, null);
        bloomG.dispose();

        int[] basePixels  = src.getRGB(0, 0, w, h, null, 0, w);
        int[] glowPixels  = bloomFull.getRGB(0, 0, w, h, null, 0, w);

        int[] out = new int[w * h];

        for (int i = 0; i < out.length; i++) {

            int base = basePixels[i];
            int glow = glowPixels[i];

            int a = (base >>> 24) & 0xFF;

            int br = (base >>> 16) & 0xFF;
            int bg = (base >>>  8) & 0xFF;
            int bb =  base         & 0xFF;

            int gr = (glow >>> 16) & 0xFF;
            int gg = (glow >>>  8) & 0xFF;
            int gb =  glow         & 0xFF;

            br = clamp255((int)(br + gr * strength));
            bg = clamp255((int)(bg + gg * strength));
            bb = clamp255((int)(bb + gb * strength));

            out[i] = (a << 24) | (br << 16) | (bg << 8) | bb;
        }

        BufferedImage result = new BufferedImage(
                w,
                h,
                BufferedImage.TYPE_INT_ARGB
        );

        result.setRGB(0, 0, w, h, out, 0, w);

        return result;
    }

    private int[] blur3x3(int[] src, int w, int h) {

        int[] dst = new int[w * h];

        for (int y = 1; y < h - 1; y++) {

            int yw = y * w;

            for (int x = 1; x < w - 1; x++) {

                int sumR = 0;
                int sumG = 0;
                int sumB = 0;

                for (int oy = -1; oy <= 1; oy++) {

                    int row = (y + oy) * w;

                    for (int ox = -1; ox <= 1; ox++) {

                        int argb = src[row + (x + ox)];

                        sumR += (argb >>> 16) & 0xFF;
                        sumG += (argb >>>  8) & 0xFF;
                        sumB +=  argb         & 0xFF;
                    }
                }

                int r = sumR / 9;
                int g = sumG / 9;
                int b = sumB / 9;

                dst[yw + x] =
                        (255 << 24) |
                                (r << 16) |
                                (g << 8) |
                                b;
            }
        }

        return dst;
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