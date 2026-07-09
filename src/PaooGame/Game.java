package PaooGame;

import PaooGame.AI.IntegrationLayer.AIContextFactory;
import PaooGame.AI.IntegrationLayer.BehaviorProfile;
import PaooGame.AI.IntegrationLayer.BehaviourProfileLoader;
import PaooGame.AI.MovementLayer.*;
import PaooGame.AI.PerceptionSystem;
import PaooGame.Audio.AudioPlayer;
import PaooGame.Camera.*;
import PaooGame.DataBase.DataBaseHandler;
import PaooGame.DataBase.SQLiteRepository;
import PaooGame.Entities.*;
import PaooGame.Exceptions.Camera.CameraException;
import PaooGame.Exceptions.Database.DatabaseException;
import PaooGame.Exceptions.Factory.EntityCreationException;
import PaooGame.Exceptions.Factory.FactoryException;
import PaooGame.Exceptions.Graphics.SpriteLoadException;
import PaooGame.Exceptions.Input.CommandExecutionException;
import PaooGame.Exceptions.Input.InvalidCommandException;
import PaooGame.Exceptions.Menu.MenuException;
import PaooGame.Exceptions.Physics.PhysicsException;
import PaooGame.Exceptions.Rendering.RenderingException;
import PaooGame.Exceptions.Scene.SceneLoadException;
import PaooGame.Exceptions.Shop.InvalidPlayerException;
import PaooGame.Exceptions.Shop.ShopException;
import PaooGame.Factory.EntityFactory;
import PaooGame.Factory.EntityType;
import PaooGame.GameWindow.GameWindow;
import PaooGame.Graphics.Assets;
import PaooGame.Graphics.ParallaxBackground;
import PaooGame.Graphics.SpriteLoader;
import PaooGame.Input.*;
import PaooGame.Managers.EntityManager;
import PaooGame.Managers.AsteroidSpawner;
import PaooGame.Map.MapLoader;
import PaooGame.Math.Vector2;
import PaooGame.Menu.BossUI;
import PaooGame.Menu.LevelUI;
import PaooGame.Menu.PauseMenu;
import PaooGame.Menu.StartMenu;
import PaooGame.Menu.UpgradeMenu;
import PaooGame.Physics.PhysicsWorld;
import PaooGame.Physics.Time;
import PaooGame.SaveSystem.SaveManager;
import PaooGame.Shop.UpgradeCatalog;
import PaooGame.Physics.Transform;
import PaooGame.Progress.GameProgress;
import PaooGame.Scene.LevelRegistry;
import PaooGame.Scene.LevelTransitionMenu;
import PaooGame.Scene.Scene;
import PaooGame.Scene.SceneLoader;
import PaooGame.Scene.SceneManager;
import PaooGame.Scene.TransitionSide;
import PaooGame.Shop.*;
import PaooGame.Tiles.Tile;
import PaooGame.Tiles.TileLayer;
import java.awt.*;
import java.awt.image.BufferStrategy;
import com.badlogic.gdx.ai.steer.behaviors.*;

import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;


/**
 * @class Game
 * @brief Main class of the project. implements the core GameLoop
 * <p>
 * Implemented as a Holder singleton, the game runs at a fixed rate on a dedicated thread.
 */

public class Game implements Runnable {
    private static final boolean DEBUG_UNLOCK_BOSS_ACCESS = false;
    private GameWindow wnd;          //**< Window with the rendered scene */
    private boolean runState;     //**< State flag */
    private Thread gameThread;   //**< Update and draw thread ref */
    private SceneManager sceneManager; //**< Scene manager */
    private Graphics g;            //**< Grpahics context for rendering */
    private String title;              //**< Window title */
    private int width;              //**< Window width in pixels */
    private int height;             //**< Window height in pixels */
    private boolean inGame;             //**< Flag used to mark if the player is currently in gameplay */
    private StartMenu startMenu;          //**< Main menu shown before starting the game */
    private PauseMenu pauseMenu;          //**< Pause menu opened during gameplay */
    private Player player;             //**< Main controllable player entity */
    private KeyboardInputSource keyboardInputSource;//**< Keyboard input handler used to generate commands */
    private MouseInputHandler mouseInputHandler;  //**< Mouse input handler used for aiming and firing */
    private UpgradeService upgradeService;     //**< Service responsible for applying upgrades */
    private SellService sellService;        //**< Service responsible for selling player resources */
    private UpgradeCatalog upgradeCatalog;     //**< Catalog containing all available upgrades */
    private UpgradeMenu upgradeMenu;        //**< Shop upgrade menu */
    private ShopManager shopManager;        //**< Manager controlling shop state and interactions */
    private static volatile State state;              //**< Current high-level game state */
    private LevelRegistry levelRegistry;      //**< Registry containing level identifiers and unlock state */
    private LevelTransitionMenu levelTransitionMenu;//**< Menu shown when the player reaches a level edge */
    private TransitionSide lastTransitionSide; //**< Last edge used for a scene transition */
    private LevelUI levelUI;            //**< In-game UI displaying player stats */
    private SaveManager saveManager;
    private int lastAppliedShopTier;
    private Set<Entity> rewardedEntities;
    private GameProgress gameProgress;
    private BossUI bossUI;
    private AsteroidSpawner asteroidSpawner;
    private ParallaxBackground parallaxBackground;
    private final ChromaticAberration chromaticAberration = new ChromaticAberration();
    private final BloomShader bloomShader = new BloomShader();
    private final VignetteShader vignetteShader = new VignetteShader();
    private final ScanlineShader scanlineShader = new ScanlineShader();
    private final DistortionShader distortionShader = new DistortionShader();
    private final NebulaFogShader nebulaFogShader = new NebulaFogShader();
    private static final int OUT_OF_FUEL_PENALTY = 100;
    private static final int TIER_1_MAX_FUEL = 100;
    private static final int TIER_2_MAX_FUEL = 130;
    private static final int TIER_3_MAX_FUEL = 160;
    private static final int SHOP_HELIPAD_MIN_COL = 23;
    private static final int SHOP_HELIPAD_MAX_COL = 28;
    private static final int SHOP_HELIPAD_MIN_ROW = 7;
    private static final int SHOP_HELIPAD_MAX_ROW = 13;
    private static final float SHOP_DOCKING_RADIUS = 125.0f;
    private static final float SHOP_DOCKED_RADIUS = 6.0f;
    private static final float SHOP_DOCKING_PULL_SPEED = 420.0f;
    private static final float SHOP_UNDOCK_DISTANCE = 52.0f;
    private static final int TIER_1_MAX_HEALTH = 100;
    private static final int TIER_2_MAX_HEALTH = 130;
    private static final int TIER_3_MAX_HEALTH = 160;
    private static final int MIN_LOADING_FRAMES = 2;
    private static final String DEFAULT_LOADING_MESSAGE = "Loading...";
    private volatile String loadingMessage = DEFAULT_LOADING_MESSAGE;
    private int loadingFramesShown;
    private LoadingTask pendingLoadingTask;
    private TransitionSide pendingTransitionSide;

    @FunctionalInterface
    private interface LoadingTask
    {
        void run();
    }

    public SceneManager getSceneManager() {
        return sceneManager;
    }

    /**
     * @enum State
     * @brief Represents the main execution states of the game.
     */
    public enum State {
        MENU,
        GAME,
        PAUSE,
        TRANSITION,
        LOADING
    }

    /**
     * @brief private constructor, prevents external initialisation and default constructor
     */
    private Game() {
    }

    /**
     * @class Holder
     * @brief inner static class holding the instance of singleton;
     * Instance created only when the Holder is first accessed. Guarantees thread safety.
     */
    private static class Holder {
        private static final Game INSTANCE = new Game();
    }

    /**
     * @return Game instance
     * @brief Getter for singleton instance of Game.
     */
    public static Game getInstance() {
        return Holder.INSTANCE;
    }

    /**
     * @param title  Window's Title
     * @param width  Window's Width  in px
     * @param height Window's height in px
     * @brief Sets the window params before the start of the game
     * Called before the StartGame. Replaces the function of the construction which can't be accessed directly
     */
    public void init(String title, int width, int height) {
        this.title = title;
        this.width = width;
        this.height = height;
        this.runState = false;
    }

    /**
     * @brief Initialises all game subsystems required before the game loop begins.
     * <p>
     * Builds a game window, initialises the graphical assets, establishes the database connections and
     * loads the initial scene via the scene manager
     */
    private void InitGame()
    {
        try {
            wnd = new GameWindow(title, width, height);
            wnd.BuildGameWindow();
            state = State.LOADING;
            forceDrawLoadingScreen("Initializing window");
            forceDrawLoadingScreen("Loading assets");
            Assets.Init();

            AudioPlayer.register("in_game_music", "resources/audio/Oscilay.wav");
            AudioPlayer.load("in_game_music");
            AudioPlayer.playLoop("in_game_music");
            parallaxBackground = new ParallaxBackground(
                    "resources/SpriteSources/Foozle_2DS0015_Void_EnvironmentPack/Backgrounds/PNGs/Condesed/Starry background  - Layer 01 - Void.png",
                    "resources/SpriteSources/Foozle_2DS0015_Void_EnvironmentPack/Backgrounds/PNGs/Condesed/Starry background  - Layer 02 - Stars.png",
                    "resources/SpriteSources/Foozle_2DS0015_Void_EnvironmentPack/Backgrounds/PNGs/Condesed/Starry background  - Layer 03 - Stars.png"
            );

            forceDrawLoadingScreen("Connecting database");
            DataBaseHandler.getInstance().init("resources/DataBase/gameDB");
            DataBaseHandler.getInstance().connect();

            SQLiteRepository repository = new SQLiteRepository(DataBaseHandler.getInstance());
            MapLoader mapLoader = new MapLoader(repository);
            SceneLoader sceneLoader = new SceneLoader(repository, mapLoader);
            forceDrawLoadingScreen("Loading sprites");
            SpriteLoader spriteLoader = new SpriteLoader(repository);
            spriteLoader.loadAll();

            asteroidSpawner = new AsteroidSpawner(repository);
            registerEntityFactories();
            forceDrawLoadingScreen("Loading enemy AI");
            BehaviourProfileLoader behaviorProfileLoader = new BehaviourProfileLoader();

            BehaviorProfile scoutProfile = behaviorProfileLoader.load("resources/AI/scout.json");
            BehaviorProfile fighterProfile = behaviorProfileLoader.load("resources/AI/fighter.json");
            BehaviorProfile torpedoProfile = behaviorProfileLoader.load("resources/AI/torpedo.json");

            List<Entity> enemyList = EntityManager.getInstance().getEntities();
            List<Asteroid> asteroidList = new ArrayList<>();

            Transform playerTransform = new Transform();
            playerTransform.position = new Vector2(300.0f, 300.0f);
            playerTransform.scale = new Vector2(32.0f, 32.0f);
            playerTransform.rotation = 0.0f;

            player = new Player("Player", "player", playerTransform);
            player.setSprite("player");
            EntityManager.getInstance().addEntity(player);

            PerceptionSystem perceptionSystem = new PerceptionSystem(enemyList, asteroidList);

            EntityFactory.register(EntityType.PROJECTILE, (pos) -> {
                Transform t = new Transform();
                t.position = pos.copy();
                t.scale = new Vector2(8, 8);
                return new Projectile("bullet", "projectile", t);
            });

            EntityFactory.register(EntityType.SCOUT, (pos) -> {
                Transform t = new Transform();
                t.position = pos.copy();
                t.scale = new Vector2(64, 64);

                AIContextFactory contextFactory = new AIContextFactory(perceptionSystem, player);
                var owner = new SteeringAdapter(t);
                GdxLocation dynamicTarget = new GdxLocation();

                AIBehavior seekBehavior = new AIBehavior(new Seek<>(owner, dynamicTarget));
                AIBehavior hideBehavior = new AIBehavior(new Evade<com.badlogic.gdx.math.Vector2>(owner, dynamicTarget));
                AIBehavior swarmBehavior = new AIBehavior(new Pursue<com.badlogic.gdx.math.Vector2>(owner, dynamicTarget));
                AIBehavior supportBehavior = new AIBehavior(new Arrive<>(owner, dynamicTarget));
                AIBehavior kamikazeBehavior = new AIBehavior(new Seek<>(owner, dynamicTarget));

                return new ScoutEnemy(
                        t,
                        scoutProfile,
                        contextFactory,
                        seekBehavior,
                        hideBehavior,
                        swarmBehavior,
                        supportBehavior,
                        kamikazeBehavior,
                        dynamicTarget
                );
            });

            EntityFactory.register(EntityType.FIGHTER, (pos) -> {
                Transform t = new Transform();
                t.position = pos.copy();
                t.scale = new Vector2(64, 64);

                AIContextFactory contextFactory = new AIContextFactory(perceptionSystem, player);
                var owner = new SteeringAdapter(t);
                GdxLocation dynamicTarget = new GdxLocation();

                AIBehavior seekBehavior = new AIBehavior(new Seek<>(owner, dynamicTarget));
                AIBehavior hideBehavior = new AIBehavior(new Evade<com.badlogic.gdx.math.Vector2>(owner, dynamicTarget));
                AIBehavior swarmBehavior = new AIBehavior(new Pursue<com.badlogic.gdx.math.Vector2>(owner, dynamicTarget));
                AIBehavior supportBehavior = new AIBehavior(new Arrive<>(owner, dynamicTarget));
                AIBehavior kamikazeBehavior = new AIBehavior(new Seek<>(owner, dynamicTarget));

                return new FighterEnemy(
                        t,
                        fighterProfile,
                        contextFactory,
                        seekBehavior,
                        hideBehavior,
                        swarmBehavior,
                        supportBehavior,
                        kamikazeBehavior,
                        dynamicTarget
                );
            });

            EntityFactory.register(EntityType.TORPEDO, (pos) -> {
                Transform t = new Transform();
                t.position = pos.copy();
                t.scale = new Vector2(64, 64);

                AIContextFactory contextFactory = new AIContextFactory(perceptionSystem, player);
                var owner = new SteeringAdapter(t);
                GdxLocation dynamicTarget = new GdxLocation();

                AIBehavior seekBehavior = new AIBehavior(new Seek<>(owner, dynamicTarget));
                AIBehavior hideBehavior = new AIBehavior(new Evade<com.badlogic.gdx.math.Vector2>(owner, dynamicTarget));
                AIBehavior swarmBehavior = new AIBehavior(new Pursue<com.badlogic.gdx.math.Vector2>(owner, dynamicTarget));
                AIBehavior supportBehavior = new AIBehavior(new Arrive<>(owner, dynamicTarget));
                AIBehavior kamikazeBehavior = new AIBehavior(new Seek<>(owner, dynamicTarget));

                return new TorpedoEnemy(
                        t,
                        torpedoProfile,
                        contextFactory,
                        seekBehavior,
                        hideBehavior,
                        swarmBehavior,
                        supportBehavior,
                        kamikazeBehavior,
                        dynamicTarget,
                        player
                );
            });

            state = State.MENU;

            saveManager = SaveManager.getInstance(DataBaseHandler.getInstance());
            SaveManager.getInstance().applySettingsToGame();
            sceneManager = new SceneManager(sceneLoader);
            levelRegistry = new LevelRegistry();
            gameProgress = new GameProgress();
            rewardedEntities = Collections.newSetFromMap(new IdentityHashMap<>());
            lastAppliedShopTier = -1;

            startMenu = new StartMenu(
                    wnd.GetFrame(),
                    this::startNewGame,
                    () -> loadGame("slot1")
            );
            startMenu.initComponent();
            startMenu.renderComponents();

            inGame = false;

            pauseMenu = new PauseMenu(
                    wnd.GetFrame(),
                    () -> {
                        state = State.GAME;
                        pauseMenu.hide();
                        wnd.GetCanvas().requestFocus();
                    },
                    () -> saveCurrentGame("slot1"),
                    () -> {
                        state = State.MENU;
                        pauseMenu.hide();
                        startMenu.show();
                    }
            );
            pauseMenu.initComponent();

            EntityManager.getInstance().getEntities().clear();
            PhysicsWorld.getInstance().getEntities().clear();

            Camera.getInstance().setTarget(player);
            Camera.getInstance().setFollow(true);

            LightMask lm = new LightMask();
            lm.setCenter(new Vector2(width / 2.0f, height / 2.0f));
            Camera.getInstance().setLightMask(lm);

            keyboardInputSource = new KeyboardInputSource(player);
            keyboardInputSource.attachTo(wnd.GetCanvas());

            mouseInputHandler = new MouseInputHandler(player);
            mouseInputHandler.attachTo(wnd.GetCanvas());

            upgradeService = new UpgradeService();
            sellService = new SellService(15, gameProgress);
            upgradeCatalog = new UpgradeCatalog();

            upgradeMenu = new UpgradeMenu(
                    wnd.GetFrame(),
                    player,
                    upgradeService,
                    sellService,
                    upgradeCatalog
            );

            shopManager = new ShopManager(player, upgradeMenu);
            upgradeMenu.setOnCloseAction(shopManager::closeShopFromUI);
            upgradeMenu.buildUI();

            levelUI = new LevelUI(player, player, player, gameProgress);
            bossUI = new BossUI(null);
            applyShopTierIfNeeded();

            levelTransitionMenu = new LevelTransitionMenu(
                    wnd.GetFrame(),
                    levelRegistry,
                    gameProgress,
                    this::closeTransitionMenu,
                    this::loadSceneFromTransition
            );
            levelTransitionMenu.initComponent();
        } catch (DatabaseException exception) {
            System.err.println("Database initialization failed: " + exception.getMessage());
        } catch (SpriteLoadException exception) {
            System.err.println("Sprite loading failed: " + exception.getMessage());
        } catch (FactoryException exception) {
            System.err.println("Factory initialization failed: " + exception.getMessage());
        } catch (Exception exception) {
            System.err.println("Unexpected initialization error: " + exception.getMessage());
        }
    }

    /**
     * @brief Starts a new game session from the main menu.
     * <p>
     * Hides the start menu and loads the shop scene as the initial scene.
     */
    private void startNewGame()
    {
        if(startMenu!=null)
            startMenu.hide();
        requestLoadingTask("Loading shop sector",()->
        {
            resetGameSession();
            loadScene(LevelRegistry.SHOP,null);
            state=State.GAME;
            shopManager.setPlayerInsideShopMap(true);
            Camera.getInstance().setTarget(player);
            Camera.getInstance().setFollow(true);
            wnd.GetCanvas().requestFocus();
        });
    }

    /**
     * @brief Entry point executed by the game thread. Drives the fixed timestep game loop;
     * <p>
     * Calls the game initialisation and then continuously the update and draw functions untill runstate is set to false
     */
    public void run() {
        InitGame();
        Time.init(60);

        while (runState) {
            if (!Time.shouldUpdate())
                continue;
            Update();
            Draw();
        }
    }

    /**
     * @brief Creates and starts a dedicated game thread
     * <p>
     * Safe on concurent start calls. No effect on multiple calls
     */
    public synchronized void StartGame() {
        if (runState) return;
        runState = true;
        gameThread = new Thread(this);
        gameThread.start();
    }

    /**
     * @brief Signals the game loop to stop and wait for the game thread to terminate.
     */
    public synchronized void StopGame() {
        if (!runState) return;
        runState = false;
        try {
            gameThread.join();
        } catch (InterruptedException ex) {
            ex.printStackTrace();
        }
    }

    /**
     * @brief Updates the state of all game elements for the current frame.
     */
    private void Update() {
        try {
            if(state==State.LOADING)
            {
                updateLoadingState();
                return;
            }
            if (state != State.GAME)
                return;
            if (player != null && player.getHealth() <= 0) {
                respawnPlayerAtShopAfterDeath();
                return;
            }
            Vector2 aimDirection = mouseInputHandler.getAimDirection(player);
            player.setAimDirection(aimDirection);
            float angle = (float) Math.atan2(aimDirection.y, aimDirection.x);
            player.getTransform().rotation = angle + (float) Math.toRadians(90);
            keyboardInputSource.setCurrentAimDirection(aimDirection);
            if (keyboardInputSource.consumeEscapePressed()) {
                if (shopManager.getState() == ShopState.SHOP_OPEN || shopManager.getState() == ShopState.DOCKED || shopManager.getState() == ShopState.MAGNET_PULL)
                    shopManager.onEscapePressed();
                else {
                    state = State.PAUSE;
                    pauseMenu.renderComponents();
                    return;
                }
            }
            if (keyboardInputSource.consumeInteractPressed())
                shopManager.onInteractPressed();
            shopManager.update();
            if (keyboardInputSource.consumeInteractPressed())
                shopManager.onInteractPressed();
            boolean transitionPressed=keyboardInputSource.consumeTransitionPressed();
            if (shopManager.isMovementLocked()) {
                pendingTransitionSide=null;
                Camera.getInstance().update();
                return;
            }
            if (asteroidSpawner != null)
                asteroidSpawner.update(sceneManager.getSceneCurrent(), EntityManager.getInstance(), PhysicsWorld.getInstance());
            List<Command> commands = keyboardInputSource.pollInputs();
            commands.addAll(mouseInputHandler.pollInputs());

            for (Command command : commands) {
                try {
                    command.execute(player);
                } catch (CommandExecutionException exception) {
                    System.err.println("Command execution failed: " + exception.getMessage());
                } catch (InvalidCommandException exception) {
                    System.err.println("Invalid command: " + exception.getMessage());
                }
            }
            if (handleOutOfFuelIfNeeded()) {
                pendingTransitionSide=null;
                return;
            }
            PhysicsWorld.getInstance().step();
            EntityManager.getInstance().update();
            updateActiveBossAI();
            processDefeatedEntities();
            Camera.getInstance().update();
            checkLevelTransition(transitionPressed);
        }
    catch(
    PhysicsException exception)

    {
        System.err.println("Physics system error: " + exception.getMessage());
    }
    catch(
    CameraException exception)

    {
        System.err.println("Camera system error: " + exception.getMessage());
    }
    catch(
    ShopException exception)

    {
        System.err.println("Shop system error: " + exception.getMessage());
    }
    catch(
    Exception exception)

    {
        System.err.println("Unexpected update error: " + exception.getMessage());
    }
}
    private void respawnPlayerAtShopAfterDeath()
    {
        if(player==null)
            return;
        int currentResources=player.getResources();
        int resourcesToKeep=currentResources/2;
        int resourcesToLose=currentResources-resourcesToKeep;
        if(resourcesToLose>0)
            player.spendResources(resourcesToLose);
        player.setHealth(player.getMaxHealth());
        player.setActive(true);
        player.setDead(false);
        if(player.getRigidBody()!=null)
            player.getRigidBody().setVelocity(new Vector2(0,0));
        loadScene(LevelRegistry.SHOP,null);
        shopManager.setPlayerInsideShopMap(true);
        //shopManager.debugForceDocked();
        applyShopTierIfNeeded();
        Camera.getInstance().setTarget(player);
        Camera.getInstance().setFollow(true);
        wnd.GetCanvas().requestFocus();
    }

    /**
     * @brief Renders all visible game elements to the screen dor the currnet frame.
     *
     * Initialises a triple buffer strategy on the first run and after that it clears the canvas and renders each
     * tile layer of the current scene in order, it also resolves the raw gids, fliping and rotating the tile based on the flags
     * via the tile registry
     */
    private void Draw()
    {
        try
        {
            BufferStrategy bs = wnd.GetCanvas().getBufferStrategy();

            if (bs == null)
            {
                try
                {
                    wnd.GetCanvas().createBufferStrategy(3);
                }
                catch (Exception exception)
                {
                    throw new RenderingException("Failed to create buffer strategy: " + exception.getMessage());
                }
                return;
            }

            g = bs.getDrawGraphics();

            int screenW = wnd.GetWndWidth();
            int screenH = wnd.GetWndHeight();

            BufferedImage backgroundLayer = new BufferedImage(screenW, screenH, BufferedImage.TYPE_INT_ARGB);
            BufferedImage gameLayer       = new BufferedImage(screenW, screenH, BufferedImage.TYPE_INT_ARGB);
            BufferedImage uiLayer         = new BufferedImage(screenW, screenH, BufferedImage.TYPE_INT_ARGB);

            Graphics2D bgG  = backgroundLayer.createGraphics();
            Graphics2D gameG = gameLayer.createGraphics();
            Graphics2D uiG   = uiLayer.createGraphics();

            g.setColor(Color.BLACK);
            g.fillRect(0, 0, screenW, screenH);

            if (state == State.GAME)
            {
                int cameraOffsetX = (int)(screenW / 2 - Camera.getInstance().getX());

                if (parallaxBackground != null)
                {
                    parallaxBackground.render(bgG, Camera.getInstance().getX());
                }

                backgroundLayer = nebulaFogShader.apply(backgroundLayer);
                backgroundLayer = bloomShader.apply(backgroundLayer);

                gameG.translate(cameraOffsetX, 0);

                Scene scene = sceneManager.getSceneCurrent();
                if (scene != null && scene.getMap() != null)
                {
                    int mapWidth  = scene.getMap().getWidth()  * Tile.TILE_WIDTH;
                    int mapHeight = scene.getMap().getHeight() * Tile.TILE_HEIGHT;
                    int mapShiftX = -80;
                    int mapShiftY = -10;
                    int offsetX   = (screenW - mapWidth) / 2 + mapShiftX;
                    int offsetY   = (screenH - mapHeight) / 2 + mapShiftY;

                    for (TileLayer layer : scene.getMap().getLayers())
                    {
                        for (int row = 0; row < layer.getHeight(); row++)
                        {
                            for (int col = 0; col < layer.getWidth(); col++)
                            {
                                int rawGid = layer.getRawGid(col, row);
                                Tile tile = Assets.tileRegistry.resolve(rawGid);
                                if (tile != null)
                                {
                                    tile.Draw(
                                            gameG,
                                            offsetX + col * Tile.TILE_WIDTH,
                                            offsetY + row * Tile.TILE_HEIGHT,
                                            rawGid
                                    );
                                }
                            }
                        }
                    }

                    if (scene.getId() == LevelRegistry.SHOP && Assets.shopImage != null)
                    {
                        gameG.drawImage(Assets.shopImage, offsetX + 104, offsetY - 20, 400, 280, null);
                    }

                    EntityManager.getInstance().render(gameG);
                }

                gameG.translate(-cameraOffsetX, 0);
                Camera.getInstance().render(gameG);

                gameLayer = chromaticAberration.apply(gameLayer);

                drawInGameHud(uiG, screenW, screenH);
                drawTransitionPrompt(uiG, screenW, screenH);
                uiLayer = bloomShader.apply(uiLayer);
            }
            else if (state == State.LOADING)
            {
                drawLoadingFrame(g, screenW, screenH, loadingMessage);

                bgG.dispose();
                gameG.dispose();
                uiG.dispose();

                scanlineShader.update();
                distortionShader.update();

                BufferedImage finalFrame = new BufferedImage(screenW, screenH, BufferedImage.TYPE_INT_ARGB);
                Graphics2D finalG = finalFrame.createGraphics();
                finalG.drawImage(backgroundLayer, 0, 0, null);
                finalG.drawImage(gameLayer, 0, 0, null);
                finalG.drawImage(uiLayer, 0, 0, null);
                finalG.dispose();

                if (isDistortionShaderEnabled())
                    finalFrame = distortionShader.apply(finalFrame);

                if (isVignetteShaderEnabled())
                    finalFrame = vignetteShader.apply(finalFrame);

                if (isScanlineShaderEnabled())
                {
                    scanlineShader.update();
                    finalFrame = scanlineShader.apply(finalFrame);
                }

                g.drawImage(finalFrame, 0, 0, null);
                bs.show();
                return;
            }
            else
            {
                // MENU / PAUSE / TRANSITION: fundal simplu, dar trece prin post-processing
                bgG.setColor(Color.BLACK);
                bgG.fillRect(0, 0, screenW, screenH);
            }

            bgG.dispose();
            gameG.dispose();
            uiG.dispose();

            BufferedImage finalFrame = new BufferedImage(screenW, screenH, BufferedImage.TYPE_INT_ARGB);
            Graphics2D finalG = finalFrame.createGraphics();
            finalG.drawImage(backgroundLayer, 0, 0, null);
            finalG.drawImage(gameLayer, 0, 0, null);
            finalG.drawImage(uiLayer, 0, 0, null);
            finalG.dispose();

            distortionShader.update();

            if (isDistortionShaderEnabled())
                finalFrame = distortionShader.apply(finalFrame);

            if (isVignetteShaderEnabled())
                finalFrame = vignetteShader.apply(finalFrame);

            if (isScanlineShaderEnabled())
            {
                scanlineShader.update();
                finalFrame = scanlineShader.apply(finalFrame);
            }

            g.drawImage(finalFrame, 0, 0, null);
            bs.show();
        }
        catch (RenderingException exception)
        {
            System.err.println("Rendering error: " + exception.getMessage());
        }
        catch (CameraException exception)
        {
            System.err.println("Camera render error: " + exception.getMessage());
        }
        catch (SceneLoadException exception)
        {
            System.err.println("Scene error: " + exception.getMessage());
        }
        catch (Exception exception)
        {
            System.err.println("Unexpected draw error: " + exception.getMessage());
        }
        finally
        {
            if (g != null)
            {
                g.dispose();
            }
        }
    }
    /**
     * @brief Checks if the player reached the left or right edge of the current level.
     *
     * The transition menu is no longer opened automatically. The player must be at
     * the edge and press Q in the same gameplay frame to confirm the transition.
     *
     * @param transitionPressed true if Q was pressed in the current frame
     */
    private void checkLevelTransition(boolean transitionPressed)
    {
        pendingTransitionSide=null;
        if(levelTransitionMenu==null||levelTransitionMenu.isVisible())
            return;
        TransitionSide reachedSide=getReachedTransitionSide();
        pendingTransitionSide=reachedSide;
        if(reachedSide!=null&&transitionPressed)
            openTransitionMenu(reachedSide);
    }

    /**
     * @brief Detects the map edge currently reached by the player.
     * @return LEFT, RIGHT, or null if the player is not on a transition edge.
     */
    private TransitionSide getReachedTransitionSide()
    {
        Scene scene=sceneManager.getSceneCurrent();
        if(scene==null||scene.getMap()==null||player==null||player.getTransform()==null)
            return null;
        int mapShiftX=-80;
        int mapWidth=scene.getMap().getWidth()*Tile.TILE_WIDTH;
        int offsetX=(wnd.GetWndWidth()-mapWidth)/2+mapShiftX;
        int edgeDistance=-80;
        int playerX=(int)player.getTransform().position.x;
        int playerWidth=32;
        if(playerX<=offsetX+edgeDistance)
            return TransitionSide.LEFT;
        if(playerX+playerWidth>=offsetX+mapWidth-edgeDistance)
            return TransitionSide.RIGHT;
        return null;
    }

    /**
     * @brief Opens the level transition menu for a specific map edge.
     * @param side The side of the map reached by the player.
     */
    private void openTransitionMenu(TransitionSide side)
    {
        Scene scene=sceneManager.getSceneCurrent();
        if(scene==null)
            return;
        pendingTransitionSide=null;
        lastTransitionSide=side;
        state=State.TRANSITION;
        levelTransitionMenu.showForEdge(scene.getId(),side);
    }

    /**
     * @brief Closes the transition menu and resumes gameplay.
     *
     * The player is pushed away from the edge to avoid immediately reopening
     * the transition menu after closing it.
     */
    private void closeTransitionMenu()
    {
        if(levelTransitionMenu!=null)
            levelTransitionMenu.hide();
        pendingTransitionSide=null;
        pushPlayerAwayFromEdge(lastTransitionSide);
        state=State.GAME;
        wnd.GetCanvas().requestFocus();
    }

    /**
     * @brief Loads a scene selected from the transition menu.
     * @param targetSceneId The identifier of the scene selected by the player.
     */
    private void loadSceneFromTransition(int targetSceneId)
    {
        TransitionSide entrySide=lastTransitionSide;
        if(levelTransitionMenu!=null)
            levelTransitionMenu.hide();
        pendingTransitionSide=null;
        requestLoadingTask("Loading sector",()->
        {
            loadScene(targetSceneId,entrySide);
            state=State.GAME;
            wnd.GetCanvas().requestFocus();
        });
    }

    /**
     * @brief Loads a scene and prepares the player position for the new map.
     * @param sceneId The identifier of the scene that will be loaded.
     * @param entrySide The side from which the player enters the new scene.
     */
    private void loadScene(int sceneId, TransitionSide entrySide)
    {
        try
        {
            PhysicsWorld.getInstance().clearWorld();
            rewardedEntities.clear();

            sceneManager.loadScene(sceneId);
            nebulaFogShader.setFogThemeForScene(sceneId);
            gameProgress.enterScene(sceneId);

            if(DEBUG_UNLOCK_BOSS_ACCESS && GameProgress.isLevelScene(sceneId))
                gameProgress.debugCompleteCurrentLevelCreditRequirement();

            Scene scene = sceneManager.getSceneCurrent();
            if(scene == null)
                throw new SceneLoadException("Scene failed to load.");

            EntityManager.getInstance().setEntities(new ArrayList<>(scene.getEntities()));
            applyEnemySkinsForScene(sceneId);
            EntityManager.getInstance().addEntity(player);
            PhysicsWorld.getInstance().addInitialEntity(player);

            shopManager.setPlayerInsideShopMap(sceneId == LevelRegistry.SHOP);
            int mapShiftX = -80;
            int mapShiftY = -10;
            int mapWidth  = scene.getMap().getWidth()  * Tile.TILE_WIDTH;
            int mapHeight = scene.getMap().getHeight() * Tile.TILE_HEIGHT;
            int offsetX   = (wnd.GetWndWidth()  - mapWidth)  / 2 + mapShiftX;
            int offsetY   = (wnd.GetWndHeight() - mapHeight) / 2 + mapShiftY;

            if (scene.isLevelScene() && !scene.isBossLevel()) {
                scene.buildTileColliders(offsetX, offsetY);
            }

            if(sceneId == LevelRegistry.SHOP)
            {
                configureShopDockingStation(scene);
                applyShopTierIfNeeded();
            }
            else
            {
                shopManager.setDockingStation(null);
            }

            if(asteroidSpawner != null)
                asteroidSpawner.onSceneLoaded(scene, width, height);

            placePlayerAfterSceneLoad(entrySide);
            spawnBossForCurrentScene();
        }
        catch (SceneLoadException exception)
        {
            System.err.println("Scene loading failed: " + exception.getMessage());
        }
        catch (FactoryException exception)
        {
            System.err.println("Factory error: " + exception.getMessage());
        }
        catch (PhysicsException exception)
        {
            System.err.println("Physics world error: " + exception.getMessage());
        }
        catch (Exception exception)
        {
            System.err.println("Unexpected scene load error: " + exception.getMessage());
        }
    }

    private void configureShopDockingStation(Scene scene)
    {
        if(scene==null||scene.getMap()==null||shopManager==null)
            return;
        int mapShiftX=-80;
        int mapShiftY=-10;
        int mapWidth=scene.getMap().getWidth()*Tile.TILE_WIDTH;
        int mapHeight=scene.getMap().getHeight()*Tile.TILE_HEIGHT;
        int offsetX=(wnd.GetWndWidth()-mapWidth)/2+mapShiftX;
        int offsetY=(wnd.GetWndHeight()-mapHeight)/2+mapShiftY;
        float centerX=offsetX+(SHOP_HELIPAD_MIN_COL+SHOP_HELIPAD_MAX_COL+1)*Tile.TILE_WIDTH/2.0f;
        float centerY=offsetY+(SHOP_HELIPAD_MIN_ROW+SHOP_HELIPAD_MAX_ROW+1)*Tile.TILE_HEIGHT/2.0f;
        shopManager.setDockingStation(new Docking(new Vector2(centerX,centerY),SHOP_DOCKING_RADIUS,SHOP_DOCKED_RADIUS,SHOP_DOCKING_PULL_SPEED,SHOP_UNDOCK_DISTANCE));
    }

    /**
     * @brief Places the player inside the newly loaded scene.
     * @param entrySide The side used to enter the current scene.
     */
    private void placePlayerAfterSceneLoad(TransitionSide entrySide)
    {
        Scene scene=sceneManager.getSceneCurrent();

        if(scene==null||scene.getMap()==null||player==null||player.getTransform()==null)
            return;
        int mapShiftX=-80;
        int mapShiftY=-10;

        int mapWidth=scene.getMap().getWidth()*Tile.TILE_WIDTH;
        int mapHeight=scene.getMap().getHeight()*Tile.TILE_HEIGHT;

        int offsetX=(wnd.GetWndWidth()-mapWidth)/2+mapShiftX;
        int offsetY=(wnd.GetWndHeight()-mapHeight)/2+mapShiftY;

        int spawnDistanceFromEdge=35;

        float x=offsetX+spawnDistanceFromEdge;

        if(entrySide==TransitionSide.LEFT)
            x=offsetX+mapWidth-spawnDistanceFromEdge-32;

        float y=offsetY+mapHeight/2.0f + 100;

        player.getTransform().position=new Vector2(x,y);
        player.getRigidBody().setVelocity(new Vector2(0,0));
    }

    /**
     * @brief Moves the player away from the current map edge.
     *
     * Used after cancelling a transition menu so that the player does not
     * instantly trigger the same transition again.
     *
     * @param side The edge from which the player should be moved away.
     */
    private void pushPlayerAwayFromEdge(TransitionSide side)
    {
        Scene scene=sceneManager.getSceneCurrent();

        if(scene==null||scene.getMap()==null||player==null||player.getTransform()==null)
            return;
        int mapShiftX=-80;

        int mapWidth=scene.getMap().getWidth()*Tile.TILE_WIDTH;
        int offsetX=(wnd.GetWndWidth()-mapWidth)/2+mapShiftX;

        if(side==TransitionSide.LEFT)
            player.getTransform().position.x=offsetX+70;
        else if(side==TransitionSide.RIGHT)
            player.getTransform().position.x=offsetX+mapWidth-110;

        player.getRigidBody().setVelocity(new Vector2(0,0));
    }

    public int getHeight() {
        return height;
    }
    public int getWidth() {
        return width;
    }

    private void registerEntityFactories()
    {
        EntityFactory.register(EntityType.PROJECTILE,(pos) ->
        {
            Transform t=new Transform();
            t.position=pos.copy();
            t.scale=new Vector2(8,8);
            t.rotation=0.0f;
            return new Projectile("bullet","projectile",t);
        });

        EntityFactory.register(EntityType.ASTEROID,(pos) ->
        {
            Scene scene=sceneManager!=null ? sceneManager.getSceneCurrent(): null;
            int sceneId=scene!=null ? scene.getId(): LevelRegistry.LEVEL_1;
            int level=1;
            if(sceneId==LevelRegistry.LEVEL_3||sceneId==LevelRegistry.BOSS_3)level=3;
            else if(sceneId==LevelRegistry.LEVEL_2||sceneId==LevelRegistry.BOSS_2)level=2;
            return new Asteroid(createTransform(pos,96,96),level,height+180.0f);
        });

        EntityFactory.register(EntityType.BOSS_1,(pos) -> new HaloCruiserBoss(createTransform(pos,96,96)));
        EntityFactory.register(EntityType.BOSS_2,(pos) -> new FractureDreadnoughtBoss(createTransform(pos,112,112)));
        EntityFactory.register(EntityType.BOSS_3,(pos) -> new VoidCruiserBoss(createTransform(pos,128,128)));
        EntityFactory.register(EntityType.BOSS,(pos) -> new HaloCruiserBoss(createTransform(pos,96,96)));
    }

    private Transform createTransform(Vector2 position,int width,int height)
    {
        Transform t=new Transform();
        t.position=position.copy();
        t.scale=new Vector2(width,height);
        t.rotation=0.0f;
        return t;
    }

    private void spawnBossForCurrentScene()
    {
        Scene scene=sceneManager.getSceneCurrent();
        if(scene==null||scene.getMap()==null||!GameProgress.isBossScene(scene.getId()))
            return;
        if(gameProgress.isBossDefeated(scene.getId()))
            return;
        int mapShiftX=-80;
        int mapShiftY=-10;
        int mapWidth=scene.getMap().getWidth()*Tile.TILE_WIDTH;
        int mapHeight=scene.getMap().getHeight()*Tile.TILE_HEIGHT;
        int offsetX=(wnd.GetWndWidth()-mapWidth)/2+mapShiftX;
        int offsetY=(wnd.GetWndHeight()-mapHeight)/2+mapShiftY;
        float bossX=offsetX+mapWidth/2.0f;
        float bossY=offsetY+mapHeight/2.0f;
        EntityType type;
        switch (scene.getId())
        {
            case LevelRegistry.BOSS_1:
                type=EntityType.BOSS_1;
                break;
            case LevelRegistry.BOSS_2:
                type=EntityType.BOSS_2;
                break;
            case LevelRegistry.BOSS_3:
                type=EntityType.BOSS_3;
                break;
            default:
                return;
        }
        Entity boss=EntityFactory.create(type,bossX,bossY);
        if(boss instanceof Boss)
        {
            Boss bossEntity=(Boss)boss;
            bossEntity.setArenaBounds(offsetX,offsetY,offsetX+mapWidth,offsetY+mapHeight);
        }
        EntityManager.getInstance().addEntity(boss);
        PhysicsWorld.getInstance().addInitialEntity(boss);
    }

    private void applyArenaBoundsToBoss(Boss boss)
    {
        if(boss==null||sceneManager==null||wnd==null)
            return;
        Scene scene=sceneManager.getSceneCurrent();
        if(scene==null||scene.getMap()==null)
            return;
        int mapShiftX=-80;
        int mapShiftY=-10;
        int mapWidth=scene.getMap().getWidth()*Tile.TILE_WIDTH;
        int mapHeight=scene.getMap().getHeight()*Tile.TILE_HEIGHT;
        int offsetX=(wnd.GetWndWidth()-mapWidth)/2+mapShiftX;
        int offsetY=(wnd.GetWndHeight()-mapHeight)/2+mapShiftY;
        boss.setArenaBounds(offsetX,offsetY,offsetX+mapWidth,offsetY+mapHeight);
    }

    private void updateActiveBossAI()
    {
        Boss boss=findBossInEntities();
        if(boss!=null&&boss.isActive())
        {
            applyArenaBoundsToBoss(boss);
            boss.updateAI(player,EntityManager.getInstance(),PhysicsWorld.getInstance());
        }
    }

    private void processDefeatedEntities()
    {
        if(player==null)
            return;
        Scene scene=sceneManager.getSceneCurrent();
        List<Entity> snapshot=new ArrayList<>(EntityManager.getInstance().getEntities());
        for(Entity entity: snapshot)
        {
            if(entity==player||rewardedEntities.contains(entity))
                continue;
            if(entity instanceof Asteroid)
            {
                Asteroid asteroid=(Asteroid)entity;
                if(asteroid.getKilled()&&asteroid.shouldRewardPlayer())
                {
                    asteroid.markRewardClaimed();
                    rewardedEntities.add(entity);
                    player.addResources(asteroid.getRewardResources());
                }
                continue;
            }
            if(entity instanceof Boss)
            {
                Boss boss=(Boss)entity;
                if (boss.getKilled() && !boss.isRewardClaimed())
                {
                    boss.markRewardClaimed();
                    rewardedEntities.add(entity);
                    player.addCredits(boss.getRewardCredits());
                    player.addResources(boss.getRewardResources());
                    if(scene!=null&&GameProgress.isBossScene(scene.getId()))
                    {
                        gameProgress.markBossDefeated(scene.getId());
                        levelRegistry.unlock(LevelRegistry.SHOP);
                        applyShopTierIfNeeded();
                    }
                }
                continue;
            }

            if(entity instanceof Enemy&&entity instanceof Damageable&&((Damageable)entity).getKilled())
            {
                rewardedEntities.add(entity);
            }
        }
    }

    private void applyShopTierIfNeeded()
    {
        if(upgradeCatalog==null||upgradeMenu==null||gameProgress==null||player==null)
            return;
        int tier=gameProgress.getShopTier();
        if(tier==lastAppliedShopTier)
            return;
        upgradeCatalog.setTier(tier);
        applyDefaultFuelCapacityForTier(tier);
        applyDefaultHealthCapacityForTier(tier);
        if(lastAppliedShopTier!=-1)
            upgradeMenu.rebuildUI();
        lastAppliedShopTier=tier;
    }

    private void applyDefaultFuelCapacityForTier(int tier)
    {
        int targetMaxFuel=getDefaultMaxFuelForTier(tier);
        if(player.getMaxFuel()<targetMaxFuel)
            player.setMaxFuel(targetMaxFuel);
    }

    private int getDefaultMaxFuelForTier(int tier)
    {
        switch(tier)
        {
            case 2:
                return TIER_2_MAX_FUEL;
            case 3:
                return TIER_3_MAX_FUEL;
            case 1:
            default:
                return TIER_1_MAX_FUEL;
        }
    }

    private void applyDefaultHealthCapacityForTier(int tier)
    {
        int targetMaxHealth=getDefaultMaxHealthForTier(tier);
        if(player.getMaxHealth()<targetMaxHealth)
        {
            int bonus=targetMaxHealth-player.getMaxHealth();
            player.setMaxHealth(targetMaxHealth);
            player.setHealth(player.getHealth()+bonus);
        }
    }
    public int getCurrentMapWidthPx() {
        Scene scene = sceneManager.getSceneCurrent();
        if (scene == null || scene.getMap() == null) return 0;
        return scene.getMap().getWidth() * Tile.TILE_WIDTH;
    }
    private int getDefaultMaxHealthForTier(int tier)
    {
        switch(tier)
        {
            case 2:
                return TIER_2_MAX_HEALTH;
            case 3:
                return TIER_3_MAX_HEALTH;
            case 1:
            default:
                return TIER_1_MAX_HEALTH;
        }
    }

    private boolean handleOutOfFuelIfNeeded()
    {
        if(player==null||player.getFuel()>0)
            return false;
        Scene scene=sceneManager.getSceneCurrent();
        if(scene!=null&&scene.getId()==LevelRegistry.SHOP)
            return false;
        if(player.getRigidBody()!=null)
            player.getRigidBody().setVelocity(new Vector2(0,0));
        loadScene(LevelRegistry.SHOP,null);
        shopManager.setPlayerInsideShopMap(true);
        //shopManager.debugForceDocked();
        applyShopTierIfNeeded();
        chargeOutOfFuelRefill();
        Camera.getInstance().setTarget(player);
        Camera.getInstance().setFollow(true);
        wnd.GetCanvas().requestFocus();
        return true;
    }

    private void chargeOutOfFuelRefill()
    {
        int missingFuel=Math.max(0,player.getMaxFuel()-player.getFuel());
        int totalCost=missingFuel*FuelBoost.DEFAULT_COST_PER_UNIT+OUT_OF_FUEL_PENALTY;
        int charged=Math.min(player.getCredits(),totalCost);
        if(charged>0)
            player.spendCredits(charged);
        player.setFuel(player.getMaxFuel());
    }

    private Boss findBossInEntities()
    {
        for(Entity entity: EntityManager.getInstance().getEntities())
            if(entity instanceof Boss)
                return (Boss)entity;
        return null;
    }

    private Boss findActiveBoss()
    {
        Boss boss=findBossInEntities();
        return boss!=null&&!boss.getKilled() ? boss: null;
    }

    private void drawInGameHud(Graphics2D hudG, int screenW, int screenH)
    {
        try {
            Scene scene = sceneManager.getSceneCurrent();
            Boss activeBoss = findActiveBoss();

            if (levelUI != null) {
                levelUI.setObjectiveText(buildObjectiveText(scene, activeBoss));
                levelUI.update();
                levelUI.render(hudG, screenW, screenH);
            }

            if (bossUI != null) {
                bossUI.setBossRef(activeBoss);
                bossUI.update();
                bossUI.render(hudG, screenW, screenH);
            }
        } catch (MenuException exception) {
            System.err.println("HUD render error: " + exception.getMessage());
        }
    }

    private String buildObjectiveText(Scene scene, Boss activeBoss)
    {
        if(scene==null)
            return "Objective: Explore the sector";
        switch(scene.getId())
        {
            case LevelRegistry.SHOP:
                return "Objective: Buy upgrades and sell resources";
            case LevelRegistry.LEVEL_1:
            case LevelRegistry.LEVEL_2:
            case LevelRegistry.LEVEL_3:
                int required=gameProgress.getRequiredCreditsForLevel(scene.getId());
                String bossName=gameProgress.getBossNameForLevel(scene.getId());
                int earned=gameProgress.getCreditsEarnedInCurrentLevel();
                if(earned<required)
                    return "Objective: Earn "+required+" credits to unlock "+bossName+" ("+earned+"/"+required+")";
                return "Objective: Reach the right edge to fight "+bossName;
            case LevelRegistry.BOSS_1:
            case LevelRegistry.BOSS_2:
            case LevelRegistry.BOSS_3:
                if(activeBoss!=null)
                    return "Objective: Defeat "+activeBoss.getName();
                return "Objective: Boss defeated - you can return to the shop!";
            default:
                return "Objective: Explore the sector";
        }
    }
    private void saveCurrentGame(String saveName)
    {
        if(saveName == null || saveName.isBlank() || player == null || gameProgress == null || saveManager == null)
            return;

        saveManager.save(saveName, player, gameProgress);
    }

    private void loadGame(String saveName)
    {
        if(saveName==null||saveName.isBlank()||player==null||gameProgress==null||saveManager==null)
            return;
        if(startMenu!=null)
            startMenu.hide();
        requestLoadingTask("Loading saved game",()->loadGameInternal(saveName));
    }

    private void loadGameInternal(String saveName)
    {
        boolean loaded=saveManager.loadGame(saveName,player,gameProgress);
        if(!loaded)
        {
            state=State.MENU;
            if(startMenu!=null)
                startMenu.show();
            return;
        }
        int sceneId=gameProgress.getCurrentLevelScene();
        if(startMenu!=null)
            startMenu.hide();
        if(pauseMenu!=null)
            pauseMenu.hide();
        if(levelTransitionMenu!=null)
            levelTransitionMenu.hide();
        loadScene(sceneId,null);
        applyShopTierIfNeeded();
        state=State.GAME;
        shopManager.setPlayerInsideShopMap(sceneId==LevelRegistry.SHOP);
        Camera.getInstance().setTarget(player);
        Camera.getInstance().setFollow(true);
        wnd.GetCanvas().requestFocus();
    }

    private void resetGameSession()
    {
        if(saveManager!=null)
            saveManager.clearCurrentSave();
        if(levelTransitionMenu!=null)
            levelTransitionMenu.hide();
        if(pauseMenu!=null)
            pauseMenu.hide();
        if(upgradeMenu!=null)
            upgradeMenu.hide();
        if(gameProgress!=null)
            gameProgress.reset();
        if(levelRegistry!=null)
            levelRegistry.reset();
        if(rewardedEntities!=null)
            rewardedEntities.clear();
        lastAppliedShopTier=-1;
        if(player!=null)
            player.resetForNewGame();
        if(shopManager!=null)
        {
            shopManager.setPlayerInsideShopMap(false);
            shopManager.setDockingStation(null);
        }

        if(upgradeCatalog!=null)
            upgradeCatalog.setTier(1);
        if(upgradeMenu!=null)
            upgradeMenu.rebuildUI();
        EntityManager.getInstance().getEntities().clear();
        PhysicsWorld.getInstance().clearWorld();
    }

    private int getEnemySkinTierForScene(int sceneId)
    {
        switch(sceneId)
        {
            case LevelRegistry.LEVEL_3:
            case LevelRegistry.BOSS_3:
                return 3;
            case LevelRegistry.LEVEL_2:
            case LevelRegistry.BOSS_2:
                return 2;
            case LevelRegistry.LEVEL_1:
            case LevelRegistry.BOSS_1:
            default:
                return 1;
        }
    }

    private void applyEnemySkinsForScene(int sceneId)
    {
        int tier=getEnemySkinTierForScene(sceneId);
        for(Entity entity: EntityManager.getInstance().getEntities())
            if(entity instanceof EnemySkin)
                ((EnemySkin)entity).applySkinTier(tier);
    }
    public LevelRegistry getLevelRegistry(){
        return  levelRegistry;
    }

    private synchronized void requestLoadingTask(String message, LoadingTask task)
    {
        if(task==null)
            return;
        loadingMessage=message!=null ? message: DEFAULT_LOADING_MESSAGE;
        pendingLoadingTask=task;
        loadingFramesShown=0;
        state=State.LOADING;
    }

    private void updateLoadingState()
    {
        LoadingTask taskToRun=null;
        synchronized(this)
        {
            if(pendingLoadingTask==null)
                return;
            if(loadingFramesShown<MIN_LOADING_FRAMES)
            {
                loadingFramesShown++;
                return;
            }
            taskToRun=pendingLoadingTask;
            pendingLoadingTask=null;
        }
        forceDrawLoadingScreen(loadingMessage);
        try{
            taskToRun.run();
        }catch (Exception exception)
        {
            System.err.println("Loading task failed: "+exception.getMessage());
            exception.printStackTrace();
            state=State.MENU;
            if(startMenu!=null)
                startMenu.show();
        }
    }

    private void forceDrawLoadingScreen(String message)
    {
        if(wnd == null||wnd.GetCanvas()==null)
            return;
        try
        {
            Canvas canvas=wnd.GetCanvas();
            if(!canvas.isDisplayable())
                return;
            BufferStrategy bs=canvas.getBufferStrategy();
            if(bs==null)
            {
                canvas.createBufferStrategy(3);
                bs=canvas.getBufferStrategy();
            }
            Graphics loadingGraphics=bs.getDrawGraphics();
            drawLoadingFrame(loadingGraphics,wnd.GetWndWidth(),wnd.GetWndHeight(),message);
            loadingGraphics.dispose();
            bs.show();
            Toolkit.getDefaultToolkit().sync();
        } catch(Exception ignored) {
        }
    }

    private void drawLoadingFrame(Graphics graphics,int screenW,int screenH,String message)
    {
        if(graphics==null)
            return;
        Graphics2D g2=(Graphics2D) graphics.create();
        g2.setColor(new Color(5,8,18));
        g2.fillRect(0,0,screenW,screenH);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial",Font.BOLD,42));
        String title="IRONHALO";
        FontMetrics titleMetrics=g2.getFontMetrics();
        int titleX=(screenW-titleMetrics.stringWidth(title))/2;
        int titleY=screenH/2-70;
        g2.drawString(title,titleX,titleY);
        g2.setFont(new Font("Arial",Font.PLAIN,22));
        String dots="";
        int dotCount=(int)((System.currentTimeMillis()/350)%4);
        for(int i=0;i< dotCount;i++)
            dots += ".";
        String text=(message==null? DEFAULT_LOADING_MESSAGE: message)+dots;
        FontMetrics textMetrics=g2.getFontMetrics();
        int textX=(screenW-textMetrics.stringWidth(text))/2;
        int textY=screenH/2;
        g2.drawString(text,textX,textY);
        int barWidth=360;
        int barHeight=14;
        int barX=(screenW-barWidth)/2;
        int barY=screenH/2+45;
        g2.setColor(new Color(255,255,255,60));
        g2.drawRoundRect(barX,barY,barWidth,barHeight,12,12);
        int movingWidth=90;
        int movingX=barX+(int)((System.currentTimeMillis()/8)%(barWidth-movingWidth));
        g2.setColor(new Color(255,255,255,180));
        g2.fillRoundRect(movingX,barY+2,movingWidth,barHeight-3,12,12);
        g2.dispose();
    }

    public boolean isNebulaFogShaderEnabled() {
        return nebulaFogShader.isEnabled();
    }

    public void setNebulaFogShaderEnabled(boolean enabled) {
        nebulaFogShader.setEnabled(enabled);
    }

    public boolean isBloomShaderEnabled() {
        return bloomShader.isEnabled();
    }

    public void setBloomShaderEnabled(boolean enabled) {
        bloomShader.setEnabled(enabled);
    }

    public boolean isChromaticAberrationEnabled() {
        return chromaticAberration.isEnabled();
    }

    public void setChromaticAberrationEnabled(boolean enabled) {
        chromaticAberration.setEnabled(enabled);
    }

    public boolean isScanlineShaderEnabled() {
        return scanlineShader.isEnabled();
    }

    public void setScanlineShaderEnabled(boolean enabled) {
        scanlineShader.setEnabled(enabled);
    }

    public boolean isVignetteShaderEnabled() {
        return vignetteShader.isEnabled();
    }

    public void setVignetteShaderEnabled(boolean enabled) {
        vignetteShader.setEnabled(enabled);
    }

    public boolean isDistortionShaderEnabled() {
        return distortionShader.isEnabled();
    }

    public void setDistortionShaderEnabled(boolean enabled) {
        distortionShader.setEnabled(enabled);
    }

    private void drawTransitionPrompt(Graphics2D hudG, int screenW, int screenH)
    {
        if(pendingTransitionSide==null)
            return;
        String message=pendingTransitionSide==TransitionSide.LEFT
                ? "Press Q to travel left"
                : "Press Q to travel right";
        Font oldFont=hudG.getFont();
        Color oldColor=hudG.getColor();
        Composite oldComposite=hudG.getComposite();
        Font font=new Font("Arial",Font.BOLD,18);
        hudG.setFont(font);
        FontMetrics metrics=hudG.getFontMetrics();
        int paddingX=18;
        int paddingY=12;
        int boxWidth=metrics.stringWidth(message)+paddingX*2;
        int boxHeight=metrics.getHeight()+paddingY*2;
        int x=(screenW-boxWidth)/2;
        int y=screenH-120;
        hudG.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,0.78f));
        hudG.setColor(new Color(8,12,24));
        hudG.fillRoundRect(x,y,boxWidth,boxHeight,18,18);
        hudG.setComposite(AlphaComposite.SrcOver);
        hudG.setColor(new Color(90,210,255));
        hudG.drawRoundRect(x,y,boxWidth,boxHeight,18,18);
        hudG.setColor(Color.WHITE);
        hudG.drawString(message,x+paddingX,y+paddingY+metrics.getAscent());
        hudG.setComposite(oldComposite);
        hudG.setColor(oldColor);
        hudG.setFont(oldFont);
    }
}

