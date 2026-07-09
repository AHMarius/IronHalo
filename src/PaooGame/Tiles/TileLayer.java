package PaooGame.Tiles;

/**
 * @class TileLayer
 * @brief Represents a single tile layer loaded from a tmj map file
 * Stores the raw gid array for one layer as read directly from the tmj data field
 */
public class TileLayer {
    private final String name;
    private final int width;
    private final int height;
    private final int[] data;

    public TileLayer(String name, int width, int height, int[] data) {
        this.name = name;
        this.width = width;
        this.height = height;
        this.data = data;
    }

    public int[] getData() {
        return data;
    }

    public int getRawGid(int col, int row) {
        if (col < 0 || row < 0 || col >= width || row >= height) {
            return 0;
        }

        int index = row * width + col;
        if (index < 0 || index >= data.length) {
            return 0;
        }

        return data[index];
    }
    public String getName() {
        return name;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }
}
