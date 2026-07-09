package PaooGame.Scene;

import PaooGame.DataBase.Repository;
import PaooGame.Entities.EntityDefinition;
import PaooGame.Factory.EntityType;
import PaooGame.Map.GameMap;
import PaooGame.Map.MapLoader;

import java.util.List;

public class SceneLoader
{
    private final Repository repository;
    private final MapLoader mapLoader;

    public SceneLoader(Repository repository, MapLoader mapLoader)
    {
        this.repository = repository;
        this.mapLoader = mapLoader;
    }

    public Scene load(int id)
    {
        Scene scene = new Scene();

        GameMap map = mapLoader.load(id);
        scene.setMap(map);
        scene.setId(id);

        scene.setLevelScene(repository.isLevelScene(id));
        scene.setBossLevel(repository.isBossLevel(id));

        if (scene.isBossLevel())
        {
            String boss = repository.getBossType(id);
            if (boss != null)
                scene.setBossType(EntityType.valueOf(boss));
        }

        scene.setEntityDefinitions(repository.loadEntityDefinitions(id));

        if (scene.isLevelScene() && !scene.isBossLevel())
        {
            scene.buildLevelEntities();
        }

        return scene;
    }
}