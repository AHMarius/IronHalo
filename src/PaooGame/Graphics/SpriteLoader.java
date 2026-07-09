package PaooGame.Graphics;

import PaooGame.Animations.AnimationClip;
import PaooGame.DataBase.Repository;
import PaooGame.DataBase.SQLiteRepository;

import java.awt.image.BufferedImage;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * @class SpriteLoader
 * @brief Loads sprite definitions from a data source.
 * This class retrieves sprite data from a repository,
 * constructs SpriteDefinition objects, and registers them into
 * the SpriteRegister for later use.
 */
public class SpriteLoader {

    private final Repository repo;

    public SpriteLoader(Repository repo) {
        this.repo = repo;
    }

    /**
     * @brief Loads all sprite definitions from the repository.
     * Iterates through all records, builds SpriteDefinition objects,
     * and registers them in the SpriteRegister
     */
    public void loadAll() {
        Optional<ResultSet> rsOpt = repo.loadAllSprites();
        if (rsOpt.isEmpty()) return;
        ResultSet rs = rsOpt.get();
        try {
            while (rs.next()) {
                String id = rs.getString("id");

                SpriteDefinition def = new SpriteDefinition();

                def.staticFrame = loadSingleFrame(rs.getString("static_path"), rs.getInt("static_w"), rs.getInt("static_h"));
                def.moveAnimation = loadClip(rs.getString("move_path"), rs.getInt("move_w"), rs.getInt("move_h"), rs.getInt("move_count"), rs.getFloat("move_speed"), rs.getBoolean("move_loop"));
                def.moveOffsetX = rs.getInt("move_offset_x");
                def.moveOffsetY = rs.getInt("move_offset_y");
                def.shootAnimation = loadClip(rs.getString("shoot_path"), rs.getInt("shoot_w"), rs.getInt("shoot_h"), rs.getInt("shoot_count"), rs.getFloat("shoot_speed"), rs.getBoolean("shoot_loop"));

                def.shootReplace = rs.getBoolean("shoot_replace");

                def.shootOffsetX = rs.getInt("shoot_offset_x");
                def.shootOffsetY = rs.getInt("shoot_offset_y");

                def.deathAnimation = loadClip(rs.getString("death_path"), rs.getInt("death_w"), rs.getInt("death_h"), rs.getInt("death_count"), rs.getFloat("death_speed"), rs.getBoolean("death_loop"));

                def.visible = rs.getBoolean("visible");
                def.layer = rs.getInt("layer");
                def.flipX = rs.getBoolean("flip_x");
                def.flipY = rs.getBoolean("flip_y");
                def.offsetX = rs.getInt("offset_x");
                def.offsetY = rs.getInt("offset_y");
                SpriteRegister.register(id, def);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            repo.closeResultSet(rs);
        }
    }

    /**
     * @param path Path to the image file.
     * @param w    Frame width.
     * @param h    Frame height.
     * @return Cropped BufferedImage or null if unavailable.
     * @brief Loads a single-frame sprite.
     * Extracts a single image  from a sprite sheet or returns null
     * if the path is  invalid
     */
    private BufferedImage loadSingleFrame(String path, int w, int h) {
        if (path == null || path.isBlank()) {
            return null;
        }
        BufferedImage image = ImageLoader.LoadImage(path);
        if (w <= 0) w = image.getWidth();
        if (h <= 0) h = image.getHeight();

        SpriteSheet sheet = new SpriteSheet(image, w, h);
        return sheet.crop(0, 0);
    }

    private AnimationClip loadClip(String path, int w, int h, int count, float speed, boolean loop) {
        if (path == null || path.isBlank() || count <= 0) {
            return null;
        }
        BufferedImage image = ImageLoader.LoadImage(path);
        if (w <= 0) w = image.getWidth();
        if (h <= 0) h = image.getHeight();
        SpriteSheet sheet = new SpriteSheet(image, w, h);
        List<BufferedImage> frames = new
         ArrayList<>();
        for (int i = 0; i < count; i++) {
            frames.add(sheet.crop(i, 0));
        }
        return new AnimationClip(frames, speed, loop);
    }
}
