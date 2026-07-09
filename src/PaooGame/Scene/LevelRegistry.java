package PaooGame.Scene;

import java.util.HashSet;
import java.util.Set;

/**
 * @class LevelRegistry
 * @brief Stores scene identifiers and keeps track of unlocked levels.
 *
 * The class centralizes the ids used for the shop, normal levels and boss levels,
 * while also providing helper methods for unlocking and naming scenes.
 */
public class LevelRegistry
{
    public static final int    SHOP=0;
    public static final int    LEVEL_1=1;
    public static final int    LEVEL_2=2;
    public static final int    LEVEL_3=3;
    public static final int    BOSS_1=4;
    public static final int    BOSS_2=5;
    public static final int    BOSS_3=6;
    private final Set<Integer> unlockedScenes;


    /**
     * @brief Constructs the registry and unlocks the initial available scenes.
     */
    public LevelRegistry()
    {
        unlockedScenes=new HashSet<>();
        unlock(SHOP);
        unlock(LEVEL_1);
    }


    /**
     * @brief Unlocks a scene so it can be accessed later.
     * @param sceneId The identifier of the scene that should be unlocked.
     */
    public void unlock(int sceneId)
    {
        unlockedScenes.add(sceneId);
    }

    /**
     * @brief Checks whether a scene is currently unlocked.
     * @param sceneId The identifier of the scene that will be checked.
     * @return True if the scene is unlocked.
     */
    public boolean isUnlocked(int sceneId)
    {
        return unlockedScenes.contains(sceneId);
    }

    /**
     * @brief Returns a readable name for a scene id.
     * @param sceneId The identifier of the scene.
     * @return The display name of the scene, or "Unknown" for invalid ids.
     */
    public String getSceneName(int sceneId)
    {
        switch(sceneId)
        {
            case SHOP:
                return "Shop";
            case LEVEL_1:
                return "Level 1";
            case LEVEL_2:
                return "Level 2";
            case LEVEL_3:
                return "Level 3";
            case BOSS_1:
                return "Boss 1";
            case BOSS_2:
                return "Boss 2";
            case BOSS_3:
                return "Boss 3";
            default:
                return "Unknown";
        }
    }

    public void reset()
    {
        unlockedScenes.clear();
        unlock(SHOP);
        unlock(LEVEL_1);
    }
}