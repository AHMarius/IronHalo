package PaooGame.DataBase;

import PaooGame.Entities.Entity;
import PaooGame.Entities.EntityDefinition;
import PaooGame.Scene.Scene;

import java.sql.ResultSet;
import java.util.List;
import java.util.Optional;

public interface Repository {
    void saveScene(Scene scene);
    String loadMap(int id);
    public Optional<ResultSet> loadAllSprites();
    public void closeResultSet(java.sql.ResultSet rs);
    public boolean isLevelScene(int sceneId);
    public String getBossType(int sceneID);
    public boolean isBossLevel(int sceneID);
    List<EntityDefinition> loadEntityDefinitions(int sceneId);
    Optional<EntityDefinition> loadAsteroidDefinition(int sceneId);
}
