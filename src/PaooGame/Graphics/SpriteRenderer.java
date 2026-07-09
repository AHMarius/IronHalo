package PaooGame.Graphics;

import PaooGame.Animations.AnimationComponent;
import PaooGame.Physics.Transform;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.Console;
import PaooGame.Animations.AnimationClip;
import PaooGame.Animations.AnimationPlayer;
import java.util.ArrayList;
import java.util.List;

import static PaooGame.Tiles.Tile.SCALE;

/**
 * @class SpriteRenderer
 * @brief Handles rendering of sprites and animations for an entity
 *  This class manages sprite definitions, animation states, and rendering
 * logic including movement, shooting, and death animations. It supports
 * flipping, layering, and transformation-based rendering
 */
public class SpriteRenderer
{
    private SpriteDefinition        definition;
    private AnimationComponent      animation;
    private boolean                 moving;
    private boolean                 shooting;
    private boolean                 dead;
    private BufferedImage           engineFrame;
    private int                     engineOffsetX;
    private int                     engineOffsetY;
    private final AnimationPlayer   engineIdlePlayer=new AnimationPlayer();
    private final AnimationPlayer   enginePoweringPlayer=new AnimationPlayer();
    private boolean                 customEngineEffects=false;
    private int                     engineEffectOffsetX=0;
    private int                     engineEffectOffsetY=0;

    public void setState(boolean moving, boolean shooting, boolean dead) {
        this.moving = moving;
        this.shooting = shooting;
        this.dead = dead;
    }
    /**
     * @brief Assigns a sprite by ID.
     * Loads the corresponding SpriteDefinition from the registry
     * and initializes its animation component.
     * @param id Sprite identifier.
     */
    public void setSprite(String id) {
        SpriteDefinition def = SpriteRegister.get(id);
        if (def == null) {
            return;
        }
        this.definition = def;
        this.animation = new AnimationComponent(def);
    }

    public SpriteDefinition getDefinition() {
        return definition;
    }

    public AnimationComponent getAnimation() {
        return animation;
    }

    public void setVisible(boolean v) {
        if (definition != null) {
            definition.visible = v;
        }
    }

    public boolean isVisible() {
        return definition != null && definition.visible;
    }
    public void setLayer(int layer) {
        if (definition != null) {
            definition.layer = layer;
        }
    }

    public int getLayer() {
        return definition != null ? definition.layer : 0;
    }


    public void setFlipX(boolean flip) {
        if (definition != null) {
            definition.flipX = flip;
        }
    }

    public void setFlipY(boolean flip) {
        if (definition != null) {
            definition.flipY = flip;
        }
    }
    /**
     * @brief Renders the sprite.
     * Handles animation updates and selects appropriate frames
     * based on entity state (movement, shooting, death)
     * @param g Graphics context.
     * @param transform Entity transform.
     */
    public void render(Graphics g,Transform transform)
    {
        if (definition == null || !definition.visible) return;

        Graphics2D g2 = (Graphics2D) g;

        if(animation!=null)
        {
            if (dead&&!animation.isDead())animation.triggerDeath();
            else if (!dead&&animation.isDead())animation.revive();
            animation.update(moving,shooting);
            updateEngineEffects();
        }

        int baseX = (int) transform.position.x + definition.offsetX;
        int baseY = (int) transform.position.y + definition.offsetY;

        if (dead && animation != null) {
            BufferedImage deathFrame = animation.getDeathFrame();
            if (deathFrame != null) {
                drawCentered(g2, deathFrame, baseX, baseY, transform);
            }
            return;
        }

        if(!customEngineEffects&&moving&&animation!=null)
        {
            BufferedImage moveFrame=animation.getMoveFrame();
            if(moveFrame!=null)
                drawCentered(g2,moveFrame,baseX+definition.moveOffsetX,baseY,transform);
        }

        BufferedImage base=definition.staticFrame;

        if (shooting && definition.shootReplace && animation != null) {
            BufferedImage shootFrame = animation.getShootFrame();
            if (shootFrame != null) {
                base = shootFrame;
            }
        }

        if (base != null) {
            drawCentered(g2, base, baseX, baseY, transform);
        }

        if(engineFrame!=null)
            drawCentered(g2,engineFrame,baseX+engineOffsetX,baseY+engineOffsetY,transform);
        if(customEngineEffects)
        {
            BufferedImage engineEffectFrame=moving ? enginePoweringPlayer.getFrame(): engineIdlePlayer.getFrame();
            if(engineEffectFrame!=null)
                drawCentered(g2,engineEffectFrame,baseX+definition.moveOffsetX+engineEffectOffsetX,baseY+engineEffectOffsetY,transform);
        }

        if (shooting && !definition.shootReplace && animation != null) {
            BufferedImage shootFrame = animation.getShootFrame();
            if (shootFrame != null) {
                drawCentered(g2, shootFrame,
                        baseX + definition.shootOffsetX,
                        baseY,
                        transform);
            }
        }
    }

    /**
     * @brief Draws an image centered at a position with transformations.
     * Applies translation, rotation, scaling, and flipping before rendering
     * @param g2 Graphics2D context.
     * @param frame Image to draw.
     * @param x Screen X position.
     * @param y Screen Y position.
     * @param transform Entity transform (rotation).
     */
    private void drawCentered(Graphics2D g2, BufferedImage frame, int x, int y,Transform transform) {
        int w = frame.getWidth();
        int h = frame.getHeight();
        double angle = transform.rotation;

        java.awt.geom.AffineTransform at = new java.awt.geom.AffineTransform();
        at.translate(x, y);
        at.rotate(angle);
        at.scale(
                definition.flipX ? -SCALE : SCALE,
                definition.flipY ? -SCALE : SCALE
        );
        at.translate(-w / 2.0, -h / 2.0);

        g2.drawImage(frame, at, null);

    }

    public boolean isDeathAnimationFinished()
    {
        return animation==null||definition==null||definition.deathAnimation == null||animation.isDeathFinished();
    }

    public void setEngineSprite(String path)
    {
        setEngineSprite(path,0,0);
    }

    public void setEngineSprite(String path,int offsetX,int offsetY)
    {
        if(path==null||path.trim().isEmpty())
        {
            engineFrame=null;
            return;
        }
        engineFrame=ImageLoader.LoadImage(path);
        engineOffsetX=offsetX;
        engineOffsetY=offsetY;
    }

    public void setEngineEffects(String idlePath,int idleFrameCount,String poweringPath,int poweringFrameCount)
    {
        AnimationClip idleClip=loadEngineClip(idlePath,idleFrameCount,15.0f);
        AnimationClip poweringClip=loadEngineClip(poweringPath,poweringFrameCount,15.0f);
        engineIdlePlayer.setClip(idleClip);
        enginePoweringPlayer.setClip(poweringClip);
        customEngineEffects=idleClip!=null&&poweringClip!=null;
        engineEffectOffsetX=0;
        engineEffectOffsetY=0;
    }

    private AnimationClip loadEngineClip(String path,int frameCount,float fps)
    {
        if(path==null||path.trim().isEmpty()||frameCount<=0)
            return null;
        BufferedImage image=ImageLoader.LoadImage(path);
        SpriteSheet sheet=new SpriteSheet(image,48,48);
        List<BufferedImage> frames=new ArrayList<>();
        for(int i=0;i<frameCount;i++)
        {
            BufferedImage frame=sheet.crop(i,0);
            if(frame!=null)
                frames.add(frame);
        }
        if(frames.isEmpty())
            return null;
        return new AnimationClip(frames,fps,true);
    }

    private void updateEngineEffects()
    {
        if(!customEngineEffects)
            return;
        if(dead)
        {
            engineIdlePlayer.stop();
            enginePoweringPlayer.stop();
            return;
        }
        if(moving)
        {
            enginePoweringPlayer.play();
            enginePoweringPlayer.update();
            engineIdlePlayer.stop();
            engineIdlePlayer.reset();
        }
        else
        {
            engineIdlePlayer.play();
            engineIdlePlayer.update();
            enginePoweringPlayer.stop();
            enginePoweringPlayer.reset();
        }
    }
}