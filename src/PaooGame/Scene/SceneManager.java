package PaooGame.Scene;

public class SceneManager {
    private Scene sceneCurrent;
    private final SceneLoader sceneLoader;

    public SceneManager(SceneLoader sceneLoader) {
        this.sceneLoader = sceneLoader;
    }

    public void loadScene(int id) {
        Scene scene = sceneLoader.load(id);

        scene.buildLevelEntities();

        this.sceneCurrent = scene;
    }

    public void switchScene(Scene scene) {
        this.sceneCurrent = scene;
    }

    public Scene getSceneCurrent() {
        return sceneCurrent;
    }
}