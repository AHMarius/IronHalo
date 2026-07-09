package PaooGame.Graphics;

import java.util.HashMap;
import java.util.Map;

/**
 * @class SpriteRegister
 * @brief Central registry for all loaded sprite definitions.
 * This class provides a static mapping between string identifiers
 * and SpriteDefinition objects, allowing global access to sprite data.
 */
public class SpriteRegister {

    private static final Map<String, SpriteDefinition> sprites = new HashMap<>();

    public static void register(String id, SpriteDefinition def) {
        sprites.put(id, def);
    }

    public static SpriteDefinition get(String id) {
        return sprites.get(id);
    }

    public static boolean contains(String id) {
        return sprites.containsKey(id);
    }

    public static void clear() {
        sprites.clear();
    }
}