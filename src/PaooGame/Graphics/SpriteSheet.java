package PaooGame.Graphics;

import java.awt.image.BufferedImage;

/**
 * @class SpriteSheet
 * @brief Holds a refrence to a spriteseet image and provides tile cropping
 */
public class SpriteSheet {
    private final BufferedImage spriteSheet; /*!< Referinta catre obiectul BufferedImage ce contine sprite sheet-ul.*/
    private final int tileWidth;   /*!< Latimea unei dale din sprite sheet.*/
    private final int tileHeight;   /*!< Inaltime unei dale din sprite sheet.*/

    public SpriteSheet(BufferedImage buffImg) {
        this(buffImg, 48, 48);
    }

    public SpriteSheet(BufferedImage buffImg, int tileWidth, int tileHeight) {
        this.spriteSheet = buffImg;
        this.tileWidth   = tileWidth;
        this.tileHeight  = tileHeight;

    }

    /**
     * @brief   Crops and returns a single tile from the spritesheet
     *
     * The tile is located by the top-left pixel
     *
     * @param x The column index of the tile within the spritesheet grid
     * @param y The row index of the tile withing the spritesheet grid
     * @return  A BufferedImage containing the cropped tile
     */
    public BufferedImage crop(int x, int y) {
        int px = x * tileWidth;
        int py = y * tileHeight;

        if (spriteSheet == null) return null;
        if (px + tileWidth > spriteSheet.getWidth()) return null;
        if (py + tileHeight > spriteSheet.getHeight()) return null;

        return spriteSheet.getSubimage(px, py, tileWidth, tileHeight);
    }
}
