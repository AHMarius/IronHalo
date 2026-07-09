package PaooGame.Map;

import PaooGame.Tiles.Tile;
import PaooGame.Tiles.TileLayer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @class GameMap
 * @brief Represents the tile-based map of the game world.
 */
public class GameMap {
    private int width;
    private int height;
    private final String path;
    private final List<TileLayer> layers = new ArrayList<>();

    public GameMap(int width, int height, String path) {
        this.width = width;
        this.height = height;
        this.path = path;
    }

    public void addLayer(TileLayer layer) {
        if (layer != null) {
            layers.add(layer);
        }
    }

    public List<TileLayer> getLayers() {
        return Collections.unmodifiableList(layers);
    }

    public int getLayerCount() {
        return layers.size();
    }

    public TileLayer getLayer(int index) {
        if (index < 0 || index >= layers.size()) {
            return null;
        }
        return layers.get(index);
    }

    public TileLayer getSpawnLayer() {
        return getLayer(0);
    }

    public List<TileLayer> getRenderableLayersForLevel() {
        if (layers.size() <= 1) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(layers.subList(1, layers.size()));
    }

    public int getRawGid(int layerIndex, int x, int y) {
        TileLayer layer = getLayer(layerIndex);
        if (layer == null) {
            return 0;
        }

        if (x < 0 || y < 0 || x >= layer.getWidth() || y >= layer.getHeight()) {
            return 0;
        }

        return layer.getRawGid(x, y);
    }

    public List<int[]> findTilesByGid(int layerIndex, int gid) {
        List<int[]> positions = new ArrayList<>();
        TileLayer layer = getLayer(layerIndex);
        if (layer == null) {
            return positions;
        }

        int[] data = layer.getData();
        for (int y = 0; y < layer.getHeight(); y++) {
            for (int x = 0; x < layer.getWidth(); x++) {
                int index = y * layer.getWidth() + x;
                if (index >= 0 && index < data.length && Tile.decodeGid(data[index]) == gid) {
                    positions.add(new int[]{x, y});
                }
            }
        }

        return positions;
    }

    public List<int[]> getAllNonZeroTiles(int layerIndex) {
        List<int[]> result = new ArrayList<>();
        TileLayer layer = getLayer(layerIndex);
        if (layer == null) {
            return result;
        }

        int[] data = layer.getData();
        for (int y = 0; y < layer.getHeight(); y++) {
            for (int x = 0; x < layer.getWidth(); x++) {
                int index = y * layer.getWidth() + x;
                if (index >= 0 && index < data.length && data[index] != 0) {
                    result.add(new int[]{x, y});
                }
            }
        }

        return result;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public String getPath() {
        return path;
    }
}