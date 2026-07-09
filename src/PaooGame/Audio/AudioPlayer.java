package PaooGame.Audio;

import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * @class AudioPlayer
 * @brief Static audio manager for WAV playback.
 */
public final class AudioPlayer
{
    private static final Map<String, String> registry = new HashMap<>();
    private static final Map<String, Clip> clips = new HashMap<>();

    private static float globalVolume = 1.0f;
    private static boolean muted = false;

    private AudioPlayer() {}

    /**
     * @brief Registers an audio id with a file path.
     * @param id Internal audio id.
     * @param path Path to WAV file.
     */
    public static void register(String id, String path)
    {
        if (id == null || id.isBlank() || path == null || path.isBlank())
            return;

        registry.put(id, path);
    }

    /**
     * @brief Unregisters an audio id and disposes its loaded clip if present.
     * @param id Internal audio id.
     */
    public static void unregister(String id)
    {
        if (id == null || id.isBlank())
            return;

        Clip clip = clips.remove(id);
        if (clip != null)
        {
            clip.stop();
            clip.close();
        }

        registry.remove(id);
    }

    /**
     * @brief Loads a WAV file directly.
     * @param id Internal audio id.
     * @param path Path to WAV file.
     */
    public static void load(String id, String path)
    {
        if (id == null || id.isBlank() || path == null || path.isBlank())
            return;

        disposeClip(id);

        try
        {
            AudioInputStream stream = AudioSystem.getAudioInputStream(new File(path));
            Clip clip = AudioSystem.getClip();
            clip.open(stream);
            applyVolume(clip);
            clips.put(id, clip);
        }
        catch (UnsupportedAudioFileException | IOException | LineUnavailableException exception)
        {
            exception.printStackTrace();
        }
    }

    /**
     * @brief Loads a previously registered audio id.
     * @param id Internal audio id.
     */
    public static void load(String id)
    {
        String path = registry.get(id);
        if (path == null)
            return;

        load(id, path);
    }

    /**
     * @brief Registers and loads in one call.
     * @param id Internal audio id.
     * @param path Path to WAV file.
     */
    public static void registerAndLoad(String id, String path)
    {
        register(id, path);
        load(id, path);
    }

    /**
     * @brief Plays audio once.
     */
    public static void play(String id)
    {
        Clip clip = clips.get(id);
        if (clip == null)
            return;

        clip.stop();
        clip.setFramePosition(0);
        applyVolume(clip);
        clip.start();
    }

    /**
     * @brief Loops audio forever.
     */
    public static void loop(String id)
    {
        Clip clip = clips.get(id);
        if (clip == null)
            return;

        clip.stop();
        clip.setFramePosition(0);
        applyVolume(clip);
        clip.loop(Clip.LOOP_CONTINUOUSLY);
    }

    /**
     * @brief Stops audio.
     */
    public static void stop(String id)
    {
        Clip clip = clips.get(id);
        if (clip == null)
            return;

        clip.stop();
        clip.setFramePosition(0);
    }

    /**
     * @brief Pauses audio.
     */
    public static void pause(String id)
    {
        Clip clip = clips.get(id);
        if (clip == null)
            return;

        clip.stop();
    }

    /**
     * @brief Resumes audio.
     */
    public static void resume(String id)
    {
        Clip clip = clips.get(id);
        if (clip == null)
            return;

        applyVolume(clip);
        clip.start();
    }

    /**
     * @brief Stops all audio.
     */
    public static void stopAll()
    {
        for (Clip clip : clips.values())
        {
            clip.stop();
            clip.setFramePosition(0);
        }
    }

    /**
     * @brief Sets global volume.
     * @param volume Range 0.0f .. 1.0f
     */
    public static void setGlobalVolume(float volume)
    {
        globalVolume = Math.max(0.0f, Math.min(1.0f, volume));
        for (Clip clip : clips.values())
            applyVolume(clip);
    }

    /**
     * @brief Mutes all audio.
     */
    public static void mute()
    {
        muted = true;
        for (Clip clip : clips.values())
            applyVolume(clip);
    }

    /**
     * @brief Unmutes all audio.
     */
    public static void unmute()
    {
        muted = false;
        for (Clip clip : clips.values())
            applyVolume(clip);
    }

    public static float getGlobalVolume()
    {
        return globalVolume;
    }

    public static boolean isMuted()
    {
        return muted;
    }

    public static boolean isLoaded(String id)
    {
        return clips.containsKey(id);
    }

    /**
     * @brief Releases all audio resources.
     */
    public static void dispose()
    {
        for (Clip clip : clips.values())
        {
            clip.stop();
            clip.close();
        }

        clips.clear();
        registry.clear();
    }

    private static void disposeClip(String id)
    {
        Clip old = clips.remove(id);
        if (old != null)
        {
            old.stop();
            old.close();
        }
    }

    private static void applyVolume(Clip clip)
    {
        if (clip == null || !clip.isControlSupported(FloatControl.Type.MASTER_GAIN))
            return;

        FloatControl control = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);

        if (muted)
        {
            control.setValue(control.getMinimum());
            return;
        }

        float gain;
        if (globalVolume <= 0.0f)
            gain = control.getMinimum();
        else
            gain = Math.max(control.getMinimum(), (float)(20.0 * Math.log10(globalVolume)));

        control.setValue(Math.min(gain, control.getMaximum()));
    }
    public static void playLoop(String id)
    {
        Clip clip = clips.get(id);

        if(clip == null)
            return;

        clip.stop();
        clip.setFramePosition(0);
        applyVolume(clip);
        clip.loop(Clip.LOOP_CONTINUOUSLY);
    }
}