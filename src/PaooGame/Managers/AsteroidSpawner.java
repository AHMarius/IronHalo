package PaooGame.Managers;

import PaooGame.DataBase.Repository;
import PaooGame.Entities.Asteroid;
import PaooGame.Entities.EntityDefinition;
import PaooGame.Map.GameMap;
import PaooGame.Math.Vector2;
import PaooGame.Physics.PhysicsWorld;
import PaooGame.Physics.Time;
import PaooGame.Physics.Transform;
import PaooGame.Scene.LevelRegistry;
import PaooGame.Scene.Scene;
import PaooGame.Tiles.Tile;
import java.util.List;
import java.util.Random;

public class AsteroidSpawner
{
    private static final int  MAP_SHIFT_X=-80;
    private static final int  MAP_SHIFT_Y=-10;
    private static final int  SPAWN_PADDING_X=80;
    private static final int  SPAWN_HEIGHT_ABOVE_MAP=170;
    private static final int  DESPAWN_PADDING_Y=180;
    private final Repository  repository;
    private final Random      random=new Random();
    private int               sceneId=-1;
    private int               mapLeft;
    private int               mapRight;
    private int               mapTop;
    private int               mapBottom;
    private int               asteroidLevel=1;
    private float             spawnTimer;
    private float             spawnInterval=2.2f;
    private int               maxAliveAsteroids=20;
    private EntityDefinition  asteroidDefinition;
    private static final int  INITIAL_ASTEROID_COUNT=50;
    private static final int  MIN_DISTANCE_BETWEEN_ASTEROIDS=95;
    private static final int  MAX_ALIVE_ASTEROIDS=80;

    public AsteroidSpawner(Repository repository)
    {
        this.repository=repository;
    }

    public void onSceneLoaded(Scene scene,int windowWidth,int windowHeight)
    {
        spawnTimer=0.0f;
        asteroidDefinition=null;
        if(scene==null||scene.getMap()==null)
        {
            sceneId=-1;
            return;
        }
        sceneId=scene.getId();
        if(sceneId==LevelRegistry.SHOP)
            return;
        GameMap map=scene.getMap();
        int mapWidth=map.getWidth()*Tile.TILE_WIDTH;
        int mapHeight=map.getHeight()*Tile.TILE_HEIGHT;
        mapLeft=(windowWidth-mapWidth)/2+MAP_SHIFT_X;
        mapRight=mapLeft+mapWidth;
        mapTop=(windowHeight-mapHeight)/2+MAP_SHIFT_Y;
        mapBottom=mapTop+mapHeight;
        asteroidLevel=resolveAsteroidLevel(sceneId);
        spawnInterval=resolveSpawnInterval(asteroidLevel);
        maxAliveAsteroids=MAX_ALIVE_ASTEROIDS;
        if(repository!=null)
            asteroidDefinition=repository.loadAsteroidDefinition(sceneId).orElse(null);
        populateInitialAsteroidField();
    }

    private void populateInitialAsteroidField()
    {
        EntityManager entityManager=EntityManager.getInstance();
        PhysicsWorld physicsWorld=PhysicsWorld.getInstance();
        int created=0;
        int attempts=0;
        int maxAttempts=INITIAL_ASTEROID_COUNT*20;
        while(created<INITIAL_ASTEROID_COUNT&&attempts<maxAttempts)
        {
            attempts++;
            float minX=mapLeft+SPAWN_PADDING_X;
            float maxX=mapRight-SPAWN_PADDING_X;
            float x=minX+random.nextFloat()*Math.max(1.0f,maxX-minX);
            float y=mapTop-80.0f+random.nextFloat()*Math.max(1.0f,mapBottom-mapTop+80.0f);
            if(isTooCloseToExistingAsteroid(entityManager.getEntities(),x,y))
                continue;
            spawnAsteroidAt(entityManager,physicsWorld,x,y);
            created++;
        }
    }

    private boolean isTooCloseToExistingAsteroid(List<PaooGame.Entities.Entity> entities,float x,float y)
    {
        for(PaooGame.Entities.Entity entity: entities)
        {
            if(!(entity instanceof Asteroid)||!entity.isActive())
                continue;
            float dx=entity.getTransform().position.x-x;
            float dy=entity.getTransform().position.y-y;
            float distanceSquared=dx*dx+dy*dy;
            if(distanceSquared<MIN_DISTANCE_BETWEEN_ASTEROIDS*MIN_DISTANCE_BETWEEN_ASTEROIDS)
                return true;
        }
        return false;
    }

    public void update(Scene scene,EntityManager entityManager,PhysicsWorld physicsWorld)
    {
        if(scene==null||scene.getId()==LevelRegistry.SHOP||entityManager==null||physicsWorld==null)
            return;
        if(scene.getId()!=sceneId)
            return;
        spawnTimer-=Time.getDeltaTime();
        if(spawnTimer>0.0f)
            return;
        spawnTimer=spawnInterval;
        if(countAliveAsteroids(entityManager.getEntities())>=maxAliveAsteroids)
            return;
        spawnAsteroid(entityManager,physicsWorld);
    }

    private void spawnAsteroid(EntityManager entityManager,PhysicsWorld physicsWorld)
    {
        float minX=mapLeft+SPAWN_PADDING_X;
        float maxX=mapRight-SPAWN_PADDING_X;
        float x=minX+random.nextFloat()*Math.max(1.0f,maxX-minX);
        float y=mapTop-SPAWN_HEIGHT_ABOVE_MAP-random.nextFloat()*90.0f;
        spawnAsteroidAt(entityManager,physicsWorld,x,y);
    }

    private void spawnAsteroidAt(EntityManager entityManager,PhysicsWorld physicsWorld,float x,float y)
    {
        Transform transform=new Transform();
        transform.position=new Vector2(x,y);
        transform.scale=new Vector2(96,96);
        transform.rotation=random.nextFloat()*(float)Math.PI*2.0f;
        Asteroid asteroid=new Asteroid(transform,asteroidLevel,mapBottom+DESPAWN_PADDING_Y);
        applyDefinitionOverrides(asteroid);
        entityManager.addEntity(asteroid);
        physicsWorld.addEntity(asteroid);
    }

    private void applyDefinitionOverrides(Asteroid asteroid)
    {
        if(asteroid==null||asteroidDefinition==null)
            return;
        if(asteroidDefinition.getSpriteId()!=null&&!asteroidDefinition.getSpriteId().isBlank())
            asteroid.setSprite(asteroidDefinition.getSpriteId());
        if(asteroidDefinition.getHealth()>0)
            asteroid.setHealth((int)asteroidDefinition.getHealth());
        if(asteroidDefinition.getMoveSpeed()>0)
            asteroid.setFallSpeed(asteroidDefinition.getMoveSpeed());
        if(asteroidDefinition.getDamage()>=0)
            asteroid.setContactDamage(asteroidDefinition.getDamage());
        asteroid.setRewardResources(asteroidLevel);
    }

    private int countAliveAsteroids(List<PaooGame.Entities.Entity> entities)
    {
        int count=0;
        for(PaooGame.Entities.Entity entity: entities)
            if(entity instanceof Asteroid&&entity.isActive())
                count++;
        return count;
    }

    private int resolveAsteroidLevel(int sceneId)
    {
        if(sceneId==LevelRegistry.LEVEL_3||sceneId==LevelRegistry.BOSS_3)
            return 3;
        if(sceneId==LevelRegistry.LEVEL_2||sceneId==LevelRegistry.BOSS_2)
            return 2;
        return 1;
    }

    private float resolveSpawnInterval(int level)
    {
        return 0.35f;
    }
}
