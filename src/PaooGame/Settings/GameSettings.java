package PaooGame.Settings;
/**
 * Stores global runtime options changed from the Settings menu.
 */
public final class GameSettings
{
    private static final GameSettings INSTANCE=new GameSettings();
    private boolean shadersEnabled=true;
    private GameSettings()
    {
    }

    public static GameSettings getInstance()
    {
        return INSTANCE;
    }

    public boolean areShadersEnabled()
    {
        return shadersEnabled;
    }

    public void setShadersEnabled(boolean shadersEnabled)
    {
        this.shadersEnabled=shadersEnabled;
    }
}