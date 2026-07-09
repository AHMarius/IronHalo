package PaooGame.Progress;

import PaooGame.Exceptions.Gameplay.InvalidEntityStateException;
import PaooGame.Scene.LevelRegistry;
import java.util.HashSet;
import java.util.Set;

public class GameProgress
{
    public static final int     BOSS_1_REQUIRED_CREDITS      = 250;
    public static final int     BOSS_2_REQUIRED_CREDITS      = 650;
    public static final int     BOSS_3_REQUIRED_CREDITS      = 1200;
    private final Set<Integer>  defeatedBossScenes           = new HashSet<>();
    private int                 creditsEarnedInCurrentLevel;
    private int                 currentLevelScene;

    public  GameProgress()
    {
        currentLevelScene=LevelRegistry.LEVEL_1;
        creditsEarnedInCurrentLevel=0;
    }

    public void reset()
    {
        defeatedBossScenes.clear();
        currentLevelScene=LevelRegistry.LEVEL_1;
        creditsEarnedInCurrentLevel=0;
    }

    public void enterScene(int sceneId)
    {
        if(!isLevelScene(sceneId))
            return;
        if(sceneId!=currentLevelScene)
        {
            currentLevelScene=sceneId;
            creditsEarnedInCurrentLevel=0;
        }
    }

    public void addCreditsEarnedInLevel(int amount)
    {
        if(amount<0)
            throw new InvalidEntityStateException("Credit amount must be positive!");
        creditsEarnedInCurrentLevel+=amount;
    }

    public int getCreditsEarnedInCurrentLevel()
    {
        return creditsEarnedInCurrentLevel;
    }

    public int getCurrentLevelScene()
    {
        return currentLevelScene;
    }

    public int getShopTier()
    {
        if(isBossDefeated(LevelRegistry.BOSS_2))
            return 3;
        if(isBossDefeated(LevelRegistry.BOSS_1))
            return 2;
        return 1;
    }

    public boolean isBossDefeated(int bossSceneId)
    {
        return defeatedBossScenes.contains(bossSceneId);
    }

    public void markBossDefeated(int bossSceneId)
    {
        if(!isBossScene(bossSceneId))
            throw new InvalidEntityStateException("Scene "+bossSceneId+" is not a boss scene!");
        defeatedBossScenes.add(bossSceneId);
        creditsEarnedInCurrentLevel=0;
    }

    public boolean canEnterBossFromLevel(int levelSceneId)
    {
        int bossScene=getBossSceneForLevel(levelSceneId);
        if(bossScene==-1||isBossDefeated(bossScene))
            return false;
        return creditsEarnedInCurrentLevel>=getRequiredCreditsForLevel(levelSceneId);
    }

    public int getRequiredCreditsForLevel(int levelSceneId)
    {
        switch(levelSceneId)
        {
            case LevelRegistry.LEVEL_1:
                return BOSS_1_REQUIRED_CREDITS;
            case LevelRegistry.LEVEL_2:
                return BOSS_2_REQUIRED_CREDITS;
            case LevelRegistry.LEVEL_3:
                return BOSS_3_REQUIRED_CREDITS;
            default:
                return 0;
        }
    }

    public int getNextLevelFromShop()
    {
        if(!isBossDefeated(LevelRegistry.BOSS_1))
            return LevelRegistry.LEVEL_1;
        if(!isBossDefeated(LevelRegistry.BOSS_2))
            return LevelRegistry.LEVEL_2;
        if(!isBossDefeated(LevelRegistry.BOSS_3))
            return LevelRegistry.LEVEL_3;
        return -1;
    }

    public int getBossSceneForLevel(int levelSceneId)
    {
        switch(levelSceneId)
        {
            case LevelRegistry.LEVEL_1:
                return LevelRegistry.BOSS_1;
            case LevelRegistry.LEVEL_2:
                return LevelRegistry.BOSS_2;
            case LevelRegistry.LEVEL_3:
                return LevelRegistry.BOSS_3;
            default:
                return -1;
        }
    }

    public int getLevelSceneForBoss(int bossSceneId)
    {
        switch (bossSceneId)
        {
            case LevelRegistry.BOSS_1:
                return LevelRegistry.LEVEL_1;
            case LevelRegistry.BOSS_2:
                return LevelRegistry.LEVEL_2;
            case LevelRegistry.BOSS_3:
                return LevelRegistry.LEVEL_3;
            default:
                return -1;
        }
    }

    public String getBossNameForScene(int bossSceneId)
    {
        switch (bossSceneId)
        {
            case LevelRegistry.BOSS_1:
                return "Halo Cruiser";
            case LevelRegistry.BOSS_2:
                return "Fracture Dreadnought";
            case LevelRegistry.BOSS_3:
                return "Void Cruiser";
            default:
                return "Not a Boss";
        }
    }

    public String getBossNameForLevel(int levelSceneId)
    {
        return getBossNameForScene(getBossSceneForLevel(levelSceneId));
    }

    public static boolean isLevelScene(int sceneId)
    {
        return sceneId==LevelRegistry.LEVEL_1||sceneId==LevelRegistry.LEVEL_2||sceneId==LevelRegistry.LEVEL_3;
    }

    public static boolean isBossScene(int sceneId)
    {
        return sceneId==LevelRegistry.BOSS_1||sceneId==LevelRegistry.BOSS_2||sceneId==LevelRegistry.BOSS_3;
    }

    public void debugCompleteCurrentLevelCreditRequirement()
    {
        int requiredCredits=getRequiredCreditsForLevel(currentLevelScene);
        if(requiredCredits>0)
            creditsEarnedInCurrentLevel=requiredCredits;
    }
    public Set<Integer> getDefeatedBossScenes() {
        return new HashSet<>(defeatedBossScenes);
    }

    public void restoreProgress(int currentLevelScene, int creditsEarnedInCurrentLevel, Set<Integer> defeatedBossScenes) {
        this.currentLevelScene = currentLevelScene;
        this.creditsEarnedInCurrentLevel = creditsEarnedInCurrentLevel;
        this.defeatedBossScenes.clear();
        if (defeatedBossScenes != null) {
            this.defeatedBossScenes.addAll(defeatedBossScenes);
        }
    }
    public int getCurrentSceneId()
    {
        return currentLevelScene;
    }
}
