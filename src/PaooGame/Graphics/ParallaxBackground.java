package PaooGame.Graphics;

import PaooGame.Game;

import javax.imageio.ImageIO;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class ParallaxBackground {

    private static final float SPEED_RATIO = 0.05f;

    private BufferedImage layer1;
    private BufferedImage layer2;
    private BufferedImage layer3;

    private final float layer1Speed = SPEED_RATIO;
    private final float layer2Speed = SPEED_RATIO * 2.0f;
    private final float layer3Speed = SPEED_RATIO * 3.0f;

    public ParallaxBackground(String path1, String path2, String path3) {
        try {
            layer1 = ImageIO.read(new File(path1));
            layer2 = ImageIO.read(new File(path2));
            layer3 = ImageIO.read(new File(path3));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void render(Graphics g, float cameraX) {
        drawLayer(g, layer1, cameraX, layer1Speed);
        drawLayer(g, layer2, cameraX, layer2Speed);
        drawLayer(g, layer3, cameraX, layer3Speed);
    }

    private void drawLayer(Graphics g, BufferedImage image, float cameraX, float speed) {
        if (image == null)
            return;

        int screenW = Game.getInstance().getWidth();
        int screenH = Game.getInstance().getHeight();

        int imgW = image.getWidth();
        int imgH = image.getHeight();

        float scaleX = (float) screenW / imgW;
        float scaleY = (float) screenH / imgH;
        float scale = Math.max(scaleX, scaleY);

        int drawW = Math.round(imgW * scale);
        int drawH = Math.round(imgH * scale);

        int x = -(int) (cameraX * speed) % drawW;
        if (x > 0)
            x -= drawW;

        int y = (screenH - drawH) / 2;

        for (int drawX = x; drawX < screenW; drawX += drawW) {
            g.drawImage(image, drawX, y, drawW, drawH, null);
        }
    }
}