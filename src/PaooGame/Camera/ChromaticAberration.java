package PaooGame.Camera;

import java.awt.image.BufferedImage;

public class ChromaticAberration {

    private int offset = 5;
    private boolean enabled = true;

    // apply only to visible pixels
    // avoids touching transparent background pixels
    private int alphaThreshold = 8;

    public void setOffset(int offset) {
        this.offset = Math.max(0, offset);
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public void setAlphaThreshold(int alphaThreshold) {
        this.alphaThreshold = Math.max(0, Math.min(255, alphaThreshold));
    }

    public BufferedImage apply(BufferedImage src) {

        if (!enabled || src == null)
            return src;

        int w = src.getWidth();
        int h = src.getHeight();

        int[] srcPixels =
                src.getRGB(0, 0, w, h, null, 0, w);

        int[] dstPixels = new int[w * h];

        for (int y = 0; y < h; y++) {

            int yw = y * w;

            for (int x = 0; x < w; x++) {

                int center = srcPixels[yw + x];

                int a = (center >>> 24) & 0xFF;

                // preserve transparent pixels exactly
                if (a <= alphaThreshold) {
                    dstPixels[yw + x] = center;
                    continue;
                }

                int rX = Math.min(x + offset, w - 1);
                int bX = Math.max(x - offset, 0);

                int rPixel = srcPixels[yw + rX];
                int bPixel = srcPixels[yw + bX];

                int r = (rPixel >>> 16) & 0xFF;
                int g = (center >>> 8) & 0xFF;
                int b = bPixel & 0xFF;

                dstPixels[yw + x] =
                        (a << 24) |
                                (r << 16) |
                                (g << 8) |
                                b;
            }
        }

        BufferedImage dst = new BufferedImage(
                w,
                h,
                BufferedImage.TYPE_INT_ARGB
        );

        dst.setRGB(0, 0, w, h, dstPixels, 0, w);

        return dst;
    }

    public boolean isEnabled() {
        return enabled;
    }
}