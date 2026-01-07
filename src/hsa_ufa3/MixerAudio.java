package hsa_ufa3;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import javax.sound.sampled.*;
import javax.swing.JFrame;

/**
 * MixerAudio is the audio player class. It handles playing, looping, pausing, and stopping audio clips
 * used for music and sound effects. This version refactors the original implementation to encapsulate clip data,
 * improve exception handling and logging, reduce repeated code, and validate inputs.
 *
 * <p>
 * Program: ICS Culminating 2022 - Geometry Dash<br>
 * Created by: Peter Meijer<br>
 * Improved by: Miller Downey (with additional improvements)<br>
 * Refactored by: [Your Name]
 * </p>
 */
public class MixerAudio {

    private static final Logger logger = Logger.getLogger(MixerAudio.class.getName());

    // Helper class to encapsulate a Clip and its associated frame position.
    private static class AudioClipData {
        Clip clip;
        int framePosition;

        AudioClipData(Clip clip) {
            this.clip = clip;
            this.framePosition = 0;
        }
    }

    private final List<AudioClipData> clipDataList;
    private final JFrame myFrame;

    // Constants for file loading paths.
    private static final String[] CONTENT_ROOTS = {"", "src/", "./", "./src/"};
    private static final String SRC_PREFIX = "scr/";  // Fallback prefix for path correction

    /**
     * Constructs a MixerAudio instance with the specified JFrame for error reporting.
     *
     * @param frame the JFrame used for error reporting; must not be null.
     */
    public MixerAudio(JFrame frame) {
        if (frame == null) {
            throw new IllegalArgumentException("Frame cannot be null");
        }
        this.clipDataList = new ArrayList<>();
        this.myFrame = frame;
    }

    /**
     * Attempts to load an audio clip from the specified path by trying multiple content roots.
     * If the clip is successfully loaded, it is added to the internal list.
     *
     * @param path the relative path to the audio file.
     * @return the loaded Clip.
     * @throws RuntimeException if the audio clip cannot be loaded.
     */
    public Clip load(String path) {
        if (path == null) {
            throw new IllegalArgumentException("Path cannot be null");
        }
        Clip clip = tryLoadFromRoots(path, CONTENT_ROOTS);
        if (clip == null && path.startsWith("scr/")) {
            String tempPath = path.substring("scr/".length());
            clip = tryLoadFromRoots(tempPath, new String[]{""});
        }
        if (clip == null) {
            String errorMessage = "Unable to load audio: " + path;
            logger.severe(errorMessage);
            new FatalError(errorMessage, myFrame);
        }
        return clip;
    }

    /**
     * Helper method to attempt to load a Clip using the given array of root prefixes.
     *
     * @param path  the audio file path.
     * @param roots an array of root prefixes to try.
     * @return the loaded Clip, or null if unsuccessful.
     */
    private Clip tryLoadFromRoots(String path, String[] roots) {
        for (String root : roots) {
            try {
                File file = new File(root + path);
                if (!file.exists() || !file.isFile()) {
                    continue;
                }
                AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(file);
                Clip clip = AudioSystem.getClip();
                clip.open(audioInputStream);
                // Add the loaded clip to our list.
                clipDataList.add(new AudioClipData(clip));
                logger.info("Loaded audio clip from: " + file.getPath());
                return clip;
            } catch (Exception e) {
                logger.fine("Failed to load clip from " + root + path + ": " + e.getMessage());
            }
        }
        return null;
    }

    /**
     * Helper method to look up the AudioClipData for a given Clip.
     *
     * @param clip the Clip to search for.
     * @return the associated AudioClipData, or null if not found.
     */
    private AudioClipData getAudioClipData(Clip clip) {
        if (clip == null) {
            throw new IllegalArgumentException("Clip cannot be null");
        }
        for (AudioClipData data : clipDataList) {
            if (data.clip.equals(clip)) {
                return data;
            }
        }
        return null;
    }

    /**
     * Plays the given clip from the beginning if it's not already running.
     *
     * @param clip the Clip to play.
     */
    public void play(Clip clip) {
        AudioClipData data = getAudioClipData(clip);
        if (data != null) {
            if (!data.clip.isRunning()) {
                data.clip.setFramePosition(0);
                data.clip.start();
            }
        } else {
            logger.warning("Clip not found in MixerAudio.play()");
        }
    }

    /**
     * Plays the given clip from the beginning, looping it the specified number of times if count > 1.
     *
     * @param clip  the Clip to play.
     * @param count the number of times to loop the clip.
     */
    public void play(Clip clip, int count) {
        AudioClipData data = getAudioClipData(clip);
        if (data != null) {
            if (!data.clip.isRunning()) {
                data.clip.setFramePosition(0);
                data.clip.start();
            }
            if (count > 1) {
                loop(data.clip, count);
            }
        } else {
            logger.warning("Clip not found in MixerAudio.play(clip, count)");
        }
    }

    /**
     * Rewinds the given clip to the beginning and starts playback.
     *
     * @param clip the Clip to rewind.
     */
    public void rewind(Clip clip) {
        AudioClipData data = getAudioClipData(clip);
        if (data != null) {
            data.clip.setFramePosition(0);
            data.clip.start();
        } else {
            logger.warning("Clip not found in MixerAudio.rewind()");
        }
    }

    /**
     * Loops the given clip continuously.
     *
     * @param clip the Clip to loop.
     */
    public void loopContinuously(Clip clip) {
        AudioClipData data = getAudioClipData(clip);
        if (data != null) {
            data.clip.loop(Clip.LOOP_CONTINUOUSLY);
        } else {
            logger.warning("Clip not found in MixerAudio.loopContinuously()");
        }
    }

    /**
     * Loops the given clip for the specified number of times.
     *
     * @param clip  the Clip to loop.
     * @param count the number of times to loop.
     */
    public void loop(Clip clip, int count) {
        AudioClipData data = getAudioClipData(clip);
        if (data != null) {
            data.clip.loop(count);
        } else {
            logger.warning("Clip not found in MixerAudio.loop(clip, count)");
        }
    }

    /**
     * Stops the playback of the given clip.
     *
     * @param clip the Clip to stop.
     */
    public void stop(Clip clip) {
        AudioClipData data = getAudioClipData(clip);
        if (data != null) {
            data.clip.stop();
        } else {
            logger.warning("Clip not found in MixerAudio.stop()");
        }
    }

    /**
     * Pauses the given clip by storing its current frame position and stopping playback.
     *
     * @param clip the Clip to pause.
     */
    public void pause(Clip clip) {
        AudioClipData data = getAudioClipData(clip);
        if (data != null) {
            data.framePosition = data.clip.getFramePosition();
            data.clip.stop();
        } else {
            logger.warning("Clip not found in MixerAudio.pause()");
        }
    }

    /**
     * Resumes playback of the given clip from the frame position stored during pause.
     *
     * @param clip the Clip to resume.
     */
    public void resume(Clip clip) {
        AudioClipData data = getAudioClipData(clip);
        if (data != null) {
            data.clip.setFramePosition(data.framePosition);
            data.clip.start();
        } else {
            logger.warning("Clip not found in MixerAudio.resume()");
        }
    }

    /**
     * Removes the given clip from the internal list.
     *
     * @param clip the Clip to remove.
     */
    public void remove(Clip clip) {
        AudioClipData data = getAudioClipData(clip);
        if (data != null) {
            clipDataList.remove(data);
        } else {
            logger.warning("Clip not found in MixerAudio.remove()");
        }
    }
}
