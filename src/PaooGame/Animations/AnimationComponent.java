package PaooGame.Animations;

import PaooGame.Graphics.SpriteDefinition;

import java.awt.image.BufferedImage;
/**
 * @class AnimationComponent
 * @brief Handles multiple animation states for an entity.
 * This component manages separate animation players for different
 * states such as movement, shooting, and death. It updates and
 * switches between them based on the entity's current state.
 */
public class AnimationComponent {

    private final AnimationPlayer movePlayer = new AnimationPlayer();
    private final AnimationPlayer shootPlayer = new AnimationPlayer();
    private final AnimationPlayer deathPlayer = new AnimationPlayer();

    private boolean dead;

    public AnimationComponent(SpriteDefinition def) {
        if (def.moveAnimation != null) movePlayer.setClip(def.moveAnimation);
        if (def.shootAnimation != null) shootPlayer.setClip(def.shootAnimation);
        if (def.deathAnimation != null) deathPlayer.setClip(def.deathAnimation);
    }

    /**
     * @brief Updates animations based on entity state.
     * If the entity is dead, only the death animation is updated.
     * Otherwise, movement and shooting animations are handled
     * independently.
     * @param moving True if the entity is moving.
     * @param shooting True if the entity is shooting.
     */
    public void update(boolean moving, boolean shooting) {
        if (dead) {
            deathPlayer.play();
            deathPlayer.update();
            return;
        }

        if (moving) {
            movePlayer.play();
            movePlayer.update();
        } else {
            movePlayer.stop();
            movePlayer.reset();
        }

        if (shooting) {
            shootPlayer.play();
            shootPlayer.update();
        } else {
            shootPlayer.stop();
            shootPlayer.reset();
        }
    }

    public void triggerDeath() {
        dead = true;
        deathPlayer.reset();
        deathPlayer.play();
    }

    public void revive() {
        dead = false;
        deathPlayer.stop();
        deathPlayer.reset();
    }

    public boolean isDead() {
        return dead;
    }

    public BufferedImage getMoveFrame() {
        return movePlayer.getFrame();
    }

    public BufferedImage getShootFrame() {
        return shootPlayer.getFrame();
    }

    public BufferedImage getDeathFrame() {
        return deathPlayer.getFrame();
    }

    public boolean isDeathFinished()
    {
        return deathPlayer.isFinished();
    }
}