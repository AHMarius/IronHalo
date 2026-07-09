package PaooGame.Scene;

import PaooGame.Entities.Entity;
import PaooGame.Entities.EntityDefinition;
import PaooGame.Entities.SlowZoneBody;
import PaooGame.Entities.StaticBody;
import PaooGame.Factory.EntityFactory;
import PaooGame.Factory.EntityType;
import PaooGame.Graphics.Assets;
import PaooGame.Math.Vector2;
import PaooGame.Map.GameMap;
import PaooGame.Tiles.Tile;
import PaooGame.Tiles.TileLayer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Scene {

    private int id;

    private boolean levelScene;
    private boolean bossLevel;

    private EntityType bossType;
    private String globalVariant;

    private GameMap map;

    private final List<Entity> entities = new ArrayList<>();
    private List<EntityDefinition> entityDefinitions = new ArrayList<>();

    public void setMap(GameMap map) {
        this.map = map;
    }

    public GameMap getMap() {
        return map;
    }

    public List<Entity> getEntities() {
        return Collections.unmodifiableList(entities);
    }

    public void addEntity(Entity e) {
        if (e != null) entities.add(e);
    }

    public void setEntityDefinitions(List<EntityDefinition> defs) {
        this.entityDefinitions = defs != null ? defs : new ArrayList<>();
    }

    public void buildLevelEntities() {
        if (!levelScene || bossLevel) {
            return;
        }

        if (map == null) {
            return;
        }

        TileLayer spawnLayer = map.getSpawnLayer();
        if (spawnLayer == null) {
            return;
        }

        entities.clear();

        for (int y = 0; y < spawnLayer.getHeight(); y++) {
            for (int x = 0; x < spawnLayer.getWidth(); x++) {
                int rawGid = spawnLayer.getRawGid(x, y);
                int gid    = Tile.decodeGid(rawGid);

                if (gid == 0) continue;

                EntityType type;
                switch (gid) {
                    case 5:  type = EntityType.SCOUT;   break;
                    case 6:  type = EntityType.FIGHTER; break;
                    case 7:  type = EntityType.TORPEDO; break;
                    default: type = null;
                }

                if (type == null) continue;

                EntityDefinition def = findDefinition(type);
                if (def == null) {
                    continue;
                }

                Vector2 spawnPos = new Vector2(
                        x * Tile.TILE_WIDTH,
                        y * Tile.TILE_HEIGHT
                );

                Entity entity = EntityFactory.create(def, spawnPos);
                addEntity(entity);
            }
        }
    }

    public void buildTileColliders(int offsetX, int offsetY) {
        if (map == null) return;

        for (TileLayer layer : map.getRenderableLayersForLevel()) {
            for (int y = 0; y < layer.getHeight(); y++) {
                for (int x = 0; x < layer.getWidth(); x++) {
                    int rawGid     = layer.getRawGid(x, y);
                    if (rawGid == 0) continue;

                    Vector2 pos    = new Vector2(offsetX + x * Tile.TILE_WIDTH, offsetY + y * Tile.TILE_HEIGHT);

                    if (rawGid == 14741) {
                        SlowZoneBody slow = new SlowZoneBody(pos);
                        slow.attach();
                        continue;
                    }

                    Tile tile = Assets.tileRegistry.resolve(rawGid);
                    if (tile == null) continue;

                    tile.attachEntity(new StaticBody(pos));
                }
            }
        }

    }

    public boolean shouldRenderMap() {
        return !bossLevel;
    }

    public boolean shouldUseSpawnLayerOnly() {
        return levelScene && !bossLevel;
    }

    private EntityDefinition findDefinition(EntityType type) {
        for (EntityDefinition def : entityDefinitions) {
            if (def != null && def.getType() == type) {
                return def;
            }
        }
        return null;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public boolean isLevelScene() { return levelScene; }
    public void setLevelScene(boolean levelScene) { this.levelScene = levelScene; }

    public boolean isBossLevel() { return bossLevel; }
    public void setBossLevel(boolean bossLevel) { this.bossLevel = bossLevel; }

    public EntityType getBossType() { return bossType; }
    public void setBossType(EntityType bossType) { this.bossType = bossType; }

    public String getGlobalVariant() { return globalVariant; }
    public void setGlobalVariant(String globalVariant) { this.globalVariant = globalVariant; }
}