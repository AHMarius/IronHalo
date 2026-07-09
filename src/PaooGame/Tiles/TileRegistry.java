package PaooGame.Tiles;

import PaooGame.Graphics.SpriteSheet;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @class TileRegistry
 * @brief Resolves TMJ global tile ids to Tile instances using registered tilesets.
 */
public class TileRegistry {

    private static class TilesetEntry {
        final SpriteSheet sheet;
        final int firstGid;
        final int columns;

        TilesetEntry(SpriteSheet sheet, int firstGid, int columns) {
            this.sheet = sheet;
            this.firstGid = firstGid;
            this.columns = columns;
        }
    }

    private final List<TilesetEntry> tilesets = new ArrayList<>();
    private final Map<Integer, Tile> cache = new HashMap<>();

    public void clear() {
        tilesets.clear();
        cache.clear();
    }

    public void register(SpriteSheet sheet, int firstGid, int columns) {
        if (!tilesets.isEmpty() && firstGid <= tilesets.get(tilesets.size() - 1).firstGid) {
            throw new IllegalArgumentException(
                    "Tilesets must be registered in ascending firstGid order. Got " + firstGid
            );
        }
        tilesets.add(new TilesetEntry(sheet, firstGid, columns));
    }

    public Tile resolve(int rawGid) {
        int gid = Tile.decodeGid(rawGid);
        if (gid == 0) return null;

        Tile cached = cache.get(gid);
        if (cached != null) return cached;

        TilesetEntry entry = findTileset(gid);
        if (entry == null) return null;

        int localIndex = gid - entry.firstGid;
        if (localIndex < 0) return null;

        int col = localIndex % entry.columns;
        int row = localIndex / entry.columns;

        BufferedImage img = entry.sheet.crop(col, row);
        Tile tile = new Tile(img, gid, false);
        cache.put(gid, tile);
        return tile;
    }

    private TilesetEntry findTileset(int gid) {
        for (int i = tilesets.size() - 1; i >= 0; i--) {
            if (gid >= tilesets.get(i).firstGid) {
                return tilesets.get(i);
            }
        }
        return null;
    }
}