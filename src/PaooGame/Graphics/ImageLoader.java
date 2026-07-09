package PaooGame.Graphics;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import static java.lang.System.exit;

/*! \class public class ImageLoader
    \brief Clasa ce contine o metoda statica pentru incarcarea unei imagini in memorie.
 */
public class ImageLoader {
    /*! \fn  public static BufferedImage loadImage(String path)
        \brief Incarca o imagine intr-un obiect BufferedImage si returneaza o referinta catre acesta.

        \param path Calea relativa pentru localizarea fisierul imagine.
     */
    public static BufferedImage LoadImage(String path) {
        try {
            var url = ImageLoader.class.getResource("/" + path);

            if (url == null) {
                throw new RuntimeException("Image not found: " + path);
            }

            return ImageIO.read(url);

        } catch (IOException e) {
            throw new RuntimeException("Failed to load image: " + path, e);
        }
    }
}

