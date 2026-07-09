package PaooGame.Map;
import PaooGame.DataBase.Repository;
import PaooGame.Graphics.Assets;
import PaooGame.Graphics.ImageLoader;
import PaooGame.Graphics.SpriteSheet;
import PaooGame.Tiles.TileLayer;
import org.json.JSONArray;
import org.json.JSONObject;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
/**
 * @class MapLoader
 * @brief Responsible for loading GameMap objects using the Repository layer.
 */
public class MapLoader {
    private final Repository repository;
    /**
     * @brief Constructs a MapLoader with a repository dependency.
     * @param repository Repository used for loading map data
     */
    public MapLoader(Repository repository) {
        this.repository = repository;
    }
    /**
     * @brief Loads a GameMap by its ID.
     * @param id Map identifier
     * @return Loaded GameMap or null if not found
     */
    public GameMap load(int id) {
        String path = repository.loadMap(id);
        if (path == null) return null;
        try {
            return loadFromFile(path);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    /**
     * @brief Parses a TMJ file and constructs a GameMap from its contents.
     *
     * Reads all tile layers from the TMJ JSON structure. Non-tilelayer entries
     * such as object layers are skipped. GID values are read as longs to correctly
     * handle flip-encoded values that exceed the signed int range.
     *
     * @param path The relative path to the TMJ file.
     * @return The fully constructed GameMap with all tile layers populated.
     * @throws Exception If the file cannot be read or the JSON structure is invalid.
     */
    public GameMap loadFromFile(String path) throws Exception
    {
        String  content    = new String(Files.readAllBytes(Paths.get(path)));
        JSONObject root    = new JSONObject(content);

        Assets.tileRegistry.clear();

        loadTilesets(root);
        int width       = root.getInt( "width");
        int height      = root.getInt( "height");
        GameMap map     = new GameMap(width, height, path);


        JSONArray layers = root.getJSONArray("layers");
        for(int i = 0; i < layers.length(); i++)
        {
            JSONObject layer = layers.getJSONObject(i);
            if (!layer.getString("type").equals("tilelayer")) continue;
            String name     = layer.getString("name");
            int lw          = layer.getInt("width");
            int lh          = layer.getInt("height");
            JSONArray raw   = layer.getJSONArray("data");
            int[] data      = new int[raw.length()];

            for(int j = 0; j < data.length; j++)
            {
                data[j] = (int) raw.getLong(j);
            }
            map.addLayer(new TileLayer(name,lw,lh,data));
        }
        return map;
    }
    private void loadTilesets(JSONObject root)
    {
        JSONArray tilesets = root.getJSONArray("tilesets");

        for (int i = 0; i < tilesets.length(); i++)
        {
            JSONObject ts = tilesets.getJSONObject(i);

            int firstGid = ts.getInt("firstgid");

            String tsxPath =
                    "resources/textures/" + ts.getString("source");

            try
            {
                File file = new File(tsxPath);

                DocumentBuilderFactory factory =
                        DocumentBuilderFactory.newInstance();

                DocumentBuilder builder =
                        factory.newDocumentBuilder();

                Document doc = builder.parse(file);

                Element tileset = doc.getDocumentElement();

                int tileWidth =
                        Integer.parseInt(
                                tileset.getAttribute("tilewidth")
                        );

                int tileHeight =
                        Integer.parseInt(
                                tileset.getAttribute("tileheight")
                        );

                int columns =
                        Integer.parseInt(
                                tileset.getAttribute("columns")
                        );

                Element imageElement =
                        (Element) tileset.getElementsByTagName("image")
                                .item(0);

                String imageSource =
                        imageElement.getAttribute("source");

                String imageFile =
                        new File(imageSource).getName();

                String imagePath =
                        "textures/" + imageFile;

                Assets.tileRegistry.register(
                        new SpriteSheet(
                                ImageLoader.LoadImage(imagePath),
                                tileWidth,
                                tileHeight
                        ),
                        firstGid,
                        columns
                );

            }
            catch (Exception e)
            {

                e.printStackTrace();
            }
        }
    }
}
