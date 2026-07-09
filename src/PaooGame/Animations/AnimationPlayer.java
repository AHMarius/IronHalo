package PaooGame.Animations;

import PaooGame.Physics.Time;

import java.awt.image.BufferedImage;
import java.util.List;
/**
 * @class AnimationPlayer
 * @brief Controls playback of an AnimationClip.
 * This class is responsible for advancing frames over time,
 * handling looping, playback direction, and animation state.
 */
public class AnimationPlayer {
    private AnimationClip clip;
    private int currentFrame;
    private float accumulator;
    private boolean playing;
    private boolean finished;
    private boolean reverse;

    public void setClip(AnimationClip clip) {
        this.clip = clip;
        reset();
    }

    public AnimationClip getClip() {
        return clip;
    }

    public void play() {
        playing = true;
    }

    public void stop() {
        playing = false;
    }

    public void reset() {
        currentFrame = 0;
        accumulator = 0f;
        finished = false;
    }

    public int getCurrentFrame() {
        return currentFrame;
    }

    public void setCurrentFrame(int frame) {
        currentFrame = frame;
    }

    public boolean isFinished() {
        return finished;
    }

    public void setReverse(boolean reverse) {
        if (this.reverse != reverse) {
            this.reverse = reverse;
            accumulator = 0f;
        }
    }

    public boolean isReverse() {
        return reverse;
    }
    /**
     * @brief Updates animation playback.
     * Advances frames based on elapsed time and playback state.
     * Handles looping, bounds, and direction.
     */
    public void update() {
        if (!playing || clip == null) return;

        List<BufferedImage> frames = clip.getFrames();
        if (frames == null || frames.isEmpty()) return;

        float duration = clip.getFrameDuration();
        if (duration <= 0f) return;

        accumulator += Time.getDeltaTime();

        while (accumulator >= duration) {
            accumulator -= duration;

            if (!reverse) {
                currentFrame++;
                if (currentFrame >= frames.size()) {
                    if (clip.isLoop()) {
                        currentFrame = 0;
                    } else {
                        currentFrame = Math.max(0, frames.size() - 1);
                        finished = true;
                        playing = false;
                        return;
                    }
                }
            } else {
                currentFrame--;
                if (currentFrame < 0) {
                    if (clip.isLoop()) {
                        currentFrame = Math.max(0, frames.size() - 1);
                    } else {
                        currentFrame = 0;
                        finished = true;
                        playing = false;
                        return;
                    }
                }
            }
        }
    }
    /**
     * @brief Gets the current animation frame.
     * Ensures safe access by clamping frame indices.
     * @return Current BufferedImage frame, or null if unavailable.
     */
    public BufferedImage getFrame() {
        if (clip == null) return null;

        List<BufferedImage> frames = clip.getFrames();
        if (frames == null || frames.isEmpty()) return null;

        if (currentFrame < 0) return frames.get(0);
        if (currentFrame >= frames.size()) return frames.get(frames.size() - 1);

        return frames.get(currentFrame);
    }
}