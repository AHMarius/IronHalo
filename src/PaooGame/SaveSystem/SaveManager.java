package PaooGame.SaveSystem;

import PaooGame.Audio.AudioPlayer;
import PaooGame.DataBase.DataBaseHandler;
import PaooGame.Entities.Player;
import PaooGame.Game;
import PaooGame.Progress.GameProgress;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.ResultSet;
import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;

/**
 * Singleton save manager.
 * Stores actual save data in JSON files and keeps only save name + relative path in the database.
 */
public final class SaveManager
{
    private static volatile SaveManager instance;
    private final DataBaseHandler       dbHandler;
    private final Path                  savesDirectory;
    private JSONObject                  currentSave;


    private SaveManager(DataBaseHandler dbHandler)
    {
        this.dbHandler = dbHandler;
        this.savesDirectory = Paths.get("saves");

        try {
            Files.createDirectories(savesDirectory);
        } catch (IOException e) {
            throw new RuntimeException("Could not create saves directory", e);
        }
    }

    public static SaveManager getInstance(DataBaseHandler dbHandler) {
        if (instance == null) {
            synchronized (SaveManager.class) {
                if (instance == null) {
                    instance = new SaveManager(dbHandler);
                }
            }
        }
        return instance;
    }

    public static SaveManager getInstance() {
        if (instance == null) {
            throw new IllegalStateException("SaveManager not initialized. Call getInstance(dbHandler) first.");
        }
        return instance;
    }

    public void store(String type, String info, Object amount) {
        if (currentSave == null) {
            currentSave = new JSONObject();
        }

        JSONObject typeObject = currentSave.optJSONObject(type);
        if (typeObject == null) {
            typeObject = new JSONObject();
            currentSave.put(type, typeObject);
        }

        typeObject.put(info, amount);
    }

    public Object load(String type, String info) {
        if (currentSave == null) {
            return null;
        }

        JSONObject typeObject = currentSave.optJSONObject(type);
        if (typeObject == null) {
            return null;
        }

        return typeObject.opt(info);
    }

    public boolean save(String saveName, Player player, int lastFinishedLevel) {
        if (saveName == null || saveName.isBlank() || player == null) {
            return false;
        }

        JSONObject root = buildBaseSave(player, lastFinishedLevel, null);
        JSONObject settingsObject = new JSONObject();

        settingsObject.put("soundVolume", AudioPlayer.getGlobalVolume());
        settingsObject.put("musicVolume", AudioPlayer.getGlobalVolume()); // dacă ai separat, schimbă aici
        settingsObject.put("muted", AudioPlayer.isMuted());

        settingsObject.put("nebulaFog", Game.getInstance().isNebulaFogShaderEnabled());
        settingsObject.put("bloom", Game.getInstance().isBloomShaderEnabled());
        settingsObject.put("chromatic", Game.getInstance().isChromaticAberrationEnabled());
        settingsObject.put("scanline", Game.getInstance().isScanlineShaderEnabled());
        settingsObject.put("vignette", Game.getInstance().isVignetteShaderEnabled());
        settingsObject.put("distortion", Game.getInstance().isDistortionShaderEnabled());

        root.put("Settings", settingsObject);
        return writeSave(saveName, root);
    }
    public void loadSettings(JSONObject root)
    {
        JSONObject s = root.optJSONObject("Settings");
        if (s == null) return;

        float sound = (float) s.optDouble("soundVolume", AudioPlayer.getGlobalVolume());
        float music = (float) s.optDouble("musicVolume", AudioPlayer.getGlobalVolume());
        boolean muted = s.optBoolean("muted", AudioPlayer.isMuted());

        AudioPlayer.setGlobalVolume(sound);
        if (muted) AudioPlayer.mute();
        else AudioPlayer.unmute();

        Game game = Game.getInstance();

        game.setNebulaFogShaderEnabled(s.optBoolean("nebulaFog", game.isNebulaFogShaderEnabled()));
        game.setBloomShaderEnabled(s.optBoolean("bloom", game.isBloomShaderEnabled()));
        game.setChromaticAberrationEnabled(s.optBoolean("chromatic", game.isChromaticAberrationEnabled()));
        game.setScanlineShaderEnabled(s.optBoolean("scanline", game.isScanlineShaderEnabled()));
        game.setVignetteShaderEnabled(s.optBoolean("vignette", game.isVignetteShaderEnabled()));
        game.setDistortionShaderEnabled(s.optBoolean("distortion", game.isDistortionShaderEnabled()));
    }
    public boolean save(String saveName, Player player, GameProgress progress) {
        if (saveName == null || saveName.isBlank() || player == null || progress == null) {
            return false;
        }

        JSONObject root = buildBaseSave(
                player,
                progress.getCurrentLevelScene(),
                progress
        );

        return writeSave(saveName, root);
    }

    private JSONObject buildBaseSave(Player player, int lastFinishedLevel, GameProgress progress) {
        JSONObject root = new JSONObject();
        root.put("lastFinishedLevel", lastFinishedLevel);

        JSONObject playerObject = new JSONObject();
        playerObject.put("health", player.getHealth());
        playerObject.put("fuel", player.getFuel());
        playerObject.put("maxHealth", player.getMaxHealth());
        playerObject.put("maxFuel", player.getMaxFuel());
        playerObject.put("credits", player.getCredits());
        playerObject.put("resources", player.getResources());

        JSONArray upgradesArray = new JSONArray();
        for (String upgrade : player.getOwnedUpgrades()) {
            upgradesArray.put(upgrade);
        }
        playerObject.put("ownedUpgrades", upgradesArray);

        root.put("Player", playerObject);

        if (progress != null) {
            JSONObject progressObject = new JSONObject();
            progressObject.put("currentLevelScene", progress.getCurrentLevelScene());
            progressObject.put("creditsEarnedInCurrentLevel", progress.getCreditsEarnedInCurrentLevel());

            JSONArray defeatedBosses = new JSONArray();
            for (Integer bossSceneId : progress.getDefeatedBossScenes()) {
                defeatedBosses.put(bossSceneId);
            }
            progressObject.put("defeatedBossScenes", defeatedBosses);

            root.put("GameProgress", progressObject);
        }

        return root;
    }

    private boolean writeSave(String saveName, JSONObject root) {
        Path savePath = savesDirectory.resolve(saveName + ".json");
        String relativePath = Paths.get("saves", saveName + ".json").toString();

        try {
            Files.writeString(savePath, root.toString(4));
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }

        if (saveExists(saveName)) {
            dbHandler.executeUpdate(
                    "UPDATE saves SET path = ? WHERE name = ?",
                    relativePath,
                    saveName
            );
        } else {
            dbHandler.executeUpdate(
                    "INSERT INTO saves(name, path) VALUES(?, ?)",
                    saveName,
                    relativePath
            );
        }

        currentSave = root;
        return true;
    }

    public Optional<JSONObject> load(String saveName) {
        if (saveName == null || saveName.isBlank()) {
            return Optional.empty();
        }

        Optional<ResultSet> rsOpt = dbHandler.executeQuery(
                "SELECT path FROM saves WHERE name = ?",
                saveName
        );

        if (rsOpt.isEmpty()) {
            return Optional.empty();
        }

        try {
            ResultSet rs = rsOpt.get();

            if (!rs.next()) {
                dbHandler.closeResultSet(rs);
                return Optional.empty();
            }

            String pathString = rs.getString("path");
            dbHandler.closeResultSet(rs);

            Path path = Paths.get(pathString);
            if (!Files.exists(path)) {
                return Optional.empty();
            }

            String jsonContent = Files.readString(path);
            JSONObject saveObject = new JSONObject(jsonContent);

            currentSave = saveObject;
            loadSettings(saveObject);
            return Optional.of(saveObject);
        } catch (Exception e) {
            e.printStackTrace();
            return Optional.empty();
        }
    }
    public void applySettingsToGame()
    {
        if (currentSave == null) return;
        loadSettings(currentSave);
    }

    public boolean loadIntoPlayer(String saveName, Player player) {
        Optional<JSONObject> saveOpt = load(saveName);
        if (saveOpt.isEmpty() || player == null) {
            return false;
        }

        JSONObject root = saveOpt.get();
        JSONObject playerObject = root.optJSONObject("Player");
        if (playerObject == null) {
            return false;
        }

        int maxHealth = playerObject.optInt("maxHealth", player.getMaxHealth());
        int maxFuel   = playerObject.optInt("maxFuel", player.getMaxFuel());

        player.setMaxHealth(maxHealth);
        player.setMaxFuel(maxFuel);
        player.setHealth(playerObject.optInt("health", player.getHealth()));
        player.setFuel(playerObject.optInt("fuel", player.getFuel()));
        player.setCredits(playerObject.optInt("credits", player.getCredits()));
        player.setResources(playerObject.optInt("resources", player.getResources()));

        JSONArray upgradesArray = playerObject.optJSONArray("ownedUpgrades");
        Set<String> upgrades = new LinkedHashSet<>();

        if (upgradesArray != null) {
            for (int i = 0; i < upgradesArray.length(); i++) {
                upgrades.add(upgradesArray.optString(i));
            }
        }

        player.setOwnedUpgrades(upgrades);
        return true;
    }

    public boolean loadGame(String saveName, Player player, GameProgress progress) {
        Optional<JSONObject> saveOpt = load(saveName);
        if (saveOpt.isEmpty() || player == null || progress == null) {
            return false;
        }

        JSONObject root = saveOpt.get();

        JSONObject playerObject = root.optJSONObject("Player");
        if (playerObject == null) {
            return false;
        }

        int maxHealth = playerObject.optInt("maxHealth", player.getMaxHealth());
        int maxFuel   = playerObject.optInt("maxFuel", player.getMaxFuel());

        player.setMaxHealth(maxHealth);
        player.setMaxFuel(maxFuel);
        player.setHealth(playerObject.optInt("health", player.getHealth()));
        player.setFuel(playerObject.optInt("fuel", player.getFuel()));
        player.setCredits(playerObject.optInt("credits", player.getCredits()));
        player.setResources(playerObject.optInt("resources", player.getResources()));

        JSONArray upgradesArray = playerObject.optJSONArray("ownedUpgrades");
        Set<String> upgrades = new LinkedHashSet<>();
        if (upgradesArray != null) {
            for (int i = 0; i < upgradesArray.length(); i++) {
                upgrades.add(upgradesArray.optString(i));
            }
        }
        player.setOwnedUpgrades(upgrades);

        JSONObject progressObject = root.optJSONObject("GameProgress");
        if (progressObject != null) {
            int currentLevelScene = progressObject.optInt("currentLevelScene", progress.getCurrentLevelScene());
            int creditsEarnedInCurrentLevel = progressObject.optInt(
                    "creditsEarnedInCurrentLevel",
                    progress.getCreditsEarnedInCurrentLevel()
            );

            Set<Integer> defeatedBossScenes = new LinkedHashSet<>();
            JSONArray defeatedBosses = progressObject.optJSONArray("defeatedBossScenes");
            if (defeatedBosses != null) {
                for (int i = 0; i < defeatedBosses.length(); i++) {
                    defeatedBossScenes.add(defeatedBosses.optInt(i));
                }
            }

            progress.restoreProgress(
                    currentLevelScene,
                    creditsEarnedInCurrentLevel,
                    defeatedBossScenes
            );
        }

        return true;
    }

    public void newGame() {
        dbHandler.executeUpdate("DELETE FROM saves");
        currentSave = null;
    }

    public boolean saveExists(String saveName) {
        Optional<ResultSet> rsOpt = dbHandler.executeQuery(
                "SELECT name FROM saves WHERE name = ?",
                saveName
        );

        if (rsOpt.isEmpty()) {
            return false;
        }

        try {
            ResultSet rs = rsOpt.get();
            boolean exists = rs.next();
            dbHandler.closeResultSet(rs);
            return exists;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public Optional<JSONObject> getCurrentSave() {
        return Optional.ofNullable(currentSave);
    }

    public void clearCurrentSave()
    {
        currentSave=null;
    }
}