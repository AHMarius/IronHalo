package PaooGame.Tiles;

import PaooGame.Entities.Entity;
import PaooGame.Managers.EntityManager;
import PaooGame.Math.Vector2;
import PaooGame.Physics.PhysicsWorld;
import PaooGame.Physics.Transform;
import PaooGame.Physics.colliders.BoxCollider;
import PaooGame.Physics.shapes.BoxShape;

import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * @class Tile
 * @brief Represents a singel renderable tile identified by its tmj global id
 *
 * Each Tile instance holds a cropped image from a tileset spritesheet and it's assoicated GID. Rendering
 * supports all Tiled flip and rotation flags encoded in the upper three bits of the raw gid
 */
public class Tile
{
    public  static final         int           BASE_TILE_WIDTH  = 16;
    public  static final         int           BASE_TILE_HEIGHT = 16;
    public  static final         int           SCALE            = 2;
    public  static final         int           TILE_WIDTH       = BASE_TILE_WIDTH * SCALE;
    public  static final         int           TILE_HEIGHT      = BASE_TILE_HEIGHT * SCALE;
    private static final         long          FLIP_H           = 0x80000000L;
    private static final         long          FLIP_V           = 0x40000000L;
    private static final         long          FLIP_D           = 0x20000000L;
    /** @brief Mask to strip all flip bits from the raw GID, yielding the clean tile index */
    private static final         long          GID_MASK         = ~(FLIP_H | FLIP_V | FLIP_D);
    private final                BufferedImage image;
    private final                int           gid;
    private final                boolean       solid;
    private                      Entity        attachedEntity;

    /**
     * @brief Constructsd a Tile with the given image, GID, and solidity flag;
     * @param img   Cropped BufferedImage for this tile.
     * @param gid   Clean GID, without the flip flags
     * @param solid True if it should be treated as a solid for collision
     */
    public Tile(BufferedImage img, int gid, boolean solid) {
        this.image = img;
        this.gid   = gid;
        this.solid = solid;
    }

    /**
     * @brief   Strips the flip flags from the raw gid and returns a clean tile index
     * @param   rawGid The raw gid from the TMJ data array
     * @return  Clean tile index with all flip bits removed
     */
    public static int decodeGid(int rawGid) {
        return (int) (Integer.toUnsignedLong(rawGid) & GID_MASK);
    }

    /**
     * @brief Renders the tile at the given position using flip and rotation flags
     * Applies the transformations to the tile before drawing
     * @param g         The graphics context to draw into
     * @param x         The x coordinate in screen space
     * @param y         The y coordinate in screen space
     * @param rawGid    The raw gid
     */
    public void Draw(Graphics g, int x, int y, int rawGid) {
        long    raw   = Integer.toUnsignedLong(rawGid);
        boolean flipH = (raw & 0x80000000L) != 0;
        boolean flipV = (raw & 0x40000000L) != 0;
        boolean flipD = (raw & 0x20000000L) != 0;

        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(x + TILE_WIDTH / 2.0, y + TILE_HEIGHT / 2.0);
        if (flipD && flipH) {
            g2.rotate(Math.toRadians(90));
        } else if (flipD && flipV) {
            g2.rotate(Math.toRadians(-90));
        } else if (flipD) {
            g2.shear(-1, 0);
            g2.scale(1, -1);
        } else {
            if (flipH) g2.scale(-1, 1);
            if (flipV) g2.scale(1, -1);
        }

        g2.drawImage(image, -TILE_WIDTH / 2, -TILE_HEIGHT / 2, TILE_WIDTH, TILE_HEIGHT, null);
        g2.dispose();
    }

    /**
     * @brief Attaches an entity to this tile as a static physics body
     * Freezes all degrees of freedom on the entity's transform, assigns a
     * box collider matching the tile dimensions, then registers the entity
     * with the physics world
     * @param entity Entity to attach
     */
    public void attachEntity(Entity entity)
    {
        if(entity==null)return;
        this.attachedEntity=entity;
        Transform t=entity.getTransform();
        t.freezeX=true;
        t.freezeY=true;
        t.freezeRotation=true;
        BoxShape shape=new BoxShape(new Vector2(TILE_WIDTH/2-1,TILE_HEIGHT/2-1));
        BoxCollider collider=new BoxCollider(entity,shape,false);
        entity.setCollider(collider);
        PhysicsWorld.getInstance().addEntity(entity);
    }

    public Entity getAttachedEntity() {
        return attachedEntity;
    }

    public boolean isSolid() {
        return solid;
    }

    public int getGid() {
        return gid;
    }
}