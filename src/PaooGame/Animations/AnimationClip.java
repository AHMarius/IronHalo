package PaooGame.Animations;

import java.awt.image.BufferedImage;
import java.util.List;

/**
 * @class AnimationClip
 * @brief Represents a sequence of frames that form an animation.
 * This class stores the frames of an animation along with playback
 * properties such as frames per second (FPS) and looping behavior.
 * It is immutable after creation.
 */
public class AnimationClip {
    private final List<BufferedImage> frames;
    private final float fps;
    private final boolean loop;

    public AnimationClip(List<BufferedImage> frames, float fps, boolean loop) {
        this.frames = frames;
        this.fps = Math.max(fps, 0.01f);
        this.loop = loop;
    }

    /**
     * @return List of BufferedImage frames.
     * @brief Gets the frames of the animation.
     */
    public List<BufferedImage> getFrames() {
        return frames;
    }

    public float getFrameDuration() {
        return 1.0f / fps;
    }

    public boolean isLoop() {
        return loop;
    }
}