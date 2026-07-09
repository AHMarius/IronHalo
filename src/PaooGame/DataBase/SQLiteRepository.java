package PaooGame.DataBase;

import PaooGame.Entities.Entity;
import PaooGame.Entities.EntityDefinition;
import PaooGame.Exceptions.Database.*;
import PaooGame.Factory.EntityType;
import PaooGame.Map.GameMap;
import PaooGame.Scene.Scene;
import PaooGame.Factory.EntityFactory;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * @class SQLiteRepository
 * @brief SQLite-backed implementation of the Repository interface.
 * <p>
 * Handles scenes, maps and etity loading using the DataBaseHandler
 * All queries are delegated to the handler which manages the connection.
 */
public class SQLiteRepository implements Repository {
    /**
     * @brief The database handler used to execute all queries.
     */
    private final DataBaseHandler dbHandler;

    public SQLiteRepository(DataBaseHandler dbHandler) {
        this.dbHandler = dbHandler;
    }

    /**
     * @brief Saves a scene along with its associated map and entities
     *
     * Inserts a new scene record, saves the map path if present, then
     * inserts all entities associated with the scene using the scene's ID
     *
     * @param scene The scene to save
     */
    @Override
    public void saveScene(Scene scene)
            throws DatabaseNotConnectedException, ScenePersistenceException
    {
        if (scene == null) {
            throw new ScenePersistenceException("Scene cannot be null.");
        }

        if (!dbHandler.isConnected()) {
            throw new DatabaseNotConnectedException("Database is not connected.");
        }

        int sceneId = dbHandler.executeUpdate("INSERT INTO scene DEFAULT VALUES");
        if (sceneId < 0) {
            throw new ScenePersistenceException("Failed to insert scene.");
        }

        GameMap map = scene.getMap();
        if (map != null) {
            int mapRows = dbHandler.executeUpdate(
                    "INSERT INTO map(width,height) VALUES(?,?)",
                    map.getWidth(),
                    map.getHeight()
            );

            if (mapRows < 0) {
                throw new ScenePersistenceException("Failed to insert scene map.");
            }
        }

        for (Entity e : scene.getEntities()) {
            int entityRows = dbHandler.executeUpdate(
                    "INSERT INTO entity(scene_id,type,x,y) VALUES (?,?,?,?)",
                    1,
                    e.getClass().getSimpleName(),
                    e.getPosition().x,
                    e.getPosition().y
            );

            if (entityRows < 0) {
                throw new ScenePersistenceException(
                        "Failed to insert entity: " + e.getClass().getSimpleName()
                );
            }
        }
    }

    /**
     * @brief Loads the file path of the map associated with the given ID
     *
     * @param  id The map identifier
     * @return The relative file path to the TMJ map file. (null if not found)
     */
    @Override
    public String loadMap(int id)
            throws DatabaseNotConnectedException, QueryExecutionException, ResultSetProcessingException
    {
        if (!dbHandler.isConnected()) {
            throw new DatabaseNotConnectedException("Database is not connected.");
        }

        Optional<ResultSet> rsOpt = dbHandler.executeQuery(
                "SELECT path FROM map WHERE id = ?",
                id
        );

        if (rsOpt.isEmpty()) {
            throw new QueryExecutionException("Query returned no result set.");
        }

        ResultSet rs = rsOpt.get();
        try {
            if (rs.next()) {
                return rs.getString("path");
            }
            return null;
        } catch (SQLException exception) {
            throw new ResultSetProcessingException(
                    "Failed to process map result set: " + exception.getMessage()
            );
        } finally {
            dbHandler.closeResultSet(rs);
        }
    }

    @Override
    public Optional<ResultSet> loadAllSprites()
            throws DatabaseNotConnectedException, QueryExecutionException
    {
        if (!dbHandler.isConnected()) {
            throw new DatabaseNotConnectedException("Database is not connected.");
        }

        Optional<ResultSet> rs = dbHandler.executeQuery("SELECT * FROM sprite");
        if (rs.isEmpty()) {
            throw new QueryExecutionException("Failed to load sprite list.");
        }
        return rs;
    }
    @Override
    public void closeResultSet(java.sql.ResultSet rs) {
        dbHandler.closeResultSet(rs);
    }
    @Override
    public boolean isLevelScene(int sceneId)
            throws DatabaseNotConnectedException, QueryExecutionException, ResultSetProcessingException
    {
        if (!dbHandler.isConnected()) {
            throw new DatabaseNotConnectedException("Database is not connected.");
        }

        Optional<ResultSet> rsOpt = dbHandler.executeQuery(
                "SELECT level_scene FROM scene WHERE id = ?",
                sceneId
        );

        if (rsOpt.isEmpty()) {
            throw new QueryExecutionException("Query returned no result set.");
        }

        ResultSet rs = rsOpt.get();
        try {
            return rs.next() && rs.getInt("level_scene") == 1;
        } catch (SQLException exception) {
            throw new ResultSetProcessingException(
                    "Failed to process level scene result set: " + exception.getMessage()
            );
        } finally {
            dbHandler.closeResultSet(rs);
        }
    }
    @Override
    public boolean isBossLevel(int sceneId)
            throws DatabaseNotConnectedException, QueryExecutionException, ResultSetProcessingException
    {
        if (!dbHandler.isConnected()) {
            throw new DatabaseNotConnectedException("Database is not connected.");
        }

        Optional<ResultSet> rsOpt = dbHandler.executeQuery(
                "SELECT boss_level FROM scene WHERE id = ?",
                sceneId
        );

        if (rsOpt.isEmpty()) {
            throw new QueryExecutionException("Query returned no result set.");
        }

        ResultSet rs = rsOpt.get();
        try {
            return rs.next() && rs.getInt("boss_level") == 1;
        } catch (SQLException exception) {
            throw new ResultSetProcessingException(
                    "Failed to process boss level result set: " + exception.getMessage()
            );
        } finally {
            dbHandler.closeResultSet(rs);
        }
    }

    @Override
    public String getBossType(int sceneId)
            throws DatabaseNotConnectedException, QueryExecutionException, ResultSetProcessingException
    {
        if (!dbHandler.isConnected()) {
            throw new DatabaseNotConnectedException("Database is not connected.");
        }

        Optional<ResultSet> rsOpt = dbHandler.executeQuery(
                "SELECT boss_type FROM scene WHERE id = ?",
                sceneId
        );

        if (rsOpt.isEmpty()) {
            throw new QueryExecutionException("Query returned no result set.");
        }

        ResultSet rs = rsOpt.get();
        try {
            if (rs.next()) {
                return rs.getString("boss_type");
            }
            return null;
        } catch (SQLException exception) {
            throw new ResultSetProcessingException(
                    "Failed to process boss type result set: " + exception.getMessage()
            );
        } finally {
            dbHandler.closeResultSet(rs);
        }
    }

    @Override
    public List<EntityDefinition> loadEntityDefinitions(int sceneId)
            throws DatabaseNotConnectedException,
            QueryExecutionException,
            ResultSetProcessingException
    {
        if (!dbHandler.isConnected()) {
            throw new DatabaseNotConnectedException("Database is not connected.");
        }

        List<EntityDefinition> defs = new ArrayList<>();

        Optional<ResultSet> rsOpt = dbHandler.executeQuery(
                "SELECT * FROM entity WHERE scene_id = ?",
                sceneId
        );

        if (rsOpt.isEmpty()) {
            throw new QueryExecutionException("Query returned no result set.");
        }

        ResultSet rs = rsOpt.get();
        try {
            while (rs.next()) {
                EntityDefinition def = new EntityDefinition();

                def.setType(EntityType.valueOf(rs.getString("type").toUpperCase()));
                def.setBoss(rs.getInt("boss") == 1);
                def.setHealth(rs.getInt("health"));
                def.setMoveSpeed(rs.getFloat("move_speed"));
                def.setDamage(rs.getInt("damage"));
                def.setSpriteId(rs.getString("sprite_id"));

                defs.add(def);
            }

            return defs;
        } catch (SQLException exception) {
            throw new ResultSetProcessingException(
                    "Failed to process entity definitions: " + exception.getMessage()
            );
        } catch (IllegalArgumentException exception) {
            throw new EntityMappingException(
                    "Invalid entity type in database: " + exception.getMessage()
            );
        } finally {
            dbHandler.closeResultSet(rs);
        }
    }


    @Override
    public Optional<EntityDefinition> loadAsteroidDefinition(int sceneId)
            throws DatabaseNotConnectedException,
            QueryExecutionException,
            ResultSetProcessingException
    {
        if (!dbHandler.isConnected()) {
            throw new DatabaseNotConnectedException("Database is not connected.");
        }

        Optional<ResultSet> rsOpt = dbHandler.executeQuery(
                "SELECT * FROM entity WHERE scene_id = ? AND asteroid = 1 AND UPPER(type) = 'ASTEROID' LIMIT 1",
                sceneId
        );

        if (rsOpt.isEmpty()) {
            throw new QueryExecutionException("Query returned no result set.");
        }

        ResultSet rs = rsOpt.get();
        try {
            if (!rs.next()) {
                return Optional.empty();
            }

            EntityDefinition def = new EntityDefinition();
            def.setType(EntityType.valueOf(rs.getString("type").toUpperCase()));
            def.setBoss(rs.getInt("boss") == 1);
            def.setHealth(rs.getInt("health"));
            def.setMoveSpeed(rs.getFloat("move_speed"));
            def.setDamage(rs.getInt("damage"));
            def.setSpriteId(rs.getString("sprite_id"));

            return Optional.of(def);
        } catch (SQLException exception) {
            throw new ResultSetProcessingException(
                    "Failed to process asteroid definition: " + exception.getMessage()
            );
        } catch (IllegalArgumentException exception) {
            throw new EntityMappingException(
                    "Invalid asteroid entity type: " + exception.getMessage()
            );
        } finally {
            dbHandler.closeResultSet(rs);
        }
    }
}
