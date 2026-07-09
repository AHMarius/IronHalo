package PaooGame.Graphics;

import PaooGame.Tiles.TileRegistry;
import java.awt.image.*;
import java.awt.*;

/**
 * @class Assets
 * @brief Centralised registry for all graphical assets used in the game.
 *
 * Resposible for loading and registring all tilesets into the TileRegistry
 * at the start. The registry is used throughout the game to resolve tile
 * gids to their coresponding img.
 */
public class Assets
{
    public static TileRegistry tileRegistry;
    public static BufferedImage shopImage;
    /**
     * @brief Initialises all graphical assets and registers all tilesets
     *
     * Must be called once at the game initalisation before rendering.
     * Each tileset is registred with its corespondint firstGID and column count as defined in the
     * TMJ file.
     */
    public static void Init()
    {
        tileRegistry = new TileRegistry();

        shopImage = ImageLoader.LoadImage("textures/shop.png");
    }
}
