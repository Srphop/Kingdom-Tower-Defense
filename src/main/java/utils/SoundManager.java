package utils;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;

/**
 * Loads and plays the sound effects and the music.
 */
public class SoundManager {
    /** The music of the main menu. */
    public static final String MENU_MUSIC = "bgm_menu";
    /** The music during the game. */
    public static final String GAME_MUSIC = "bgm_game";
    /** The music when the boss appears. */
    public static final String BOSS_MUSIC = "bgm_boss";

    private static final int COPIES = 4;
    private static final double DEFAULT_MUSIC_VOLUME = 0.6;
    private static final double DEFAULT_EFFECT_VOLUME = 0.7;
    private static final double SHOOT_VOLUME = 0.8;
    private static final double DIE_VOLUME = 0.5;
    private static final double MUSIC_LEVEL = 0.5;
    private static final double SILENT_VOLUME = 0.0001;
    private static final double DECIBEL_FACTOR = 20;
    private static final HashMap<String, Clip[]> CLIPS = new HashMap<String, Clip[]>();
    private static final HashMap<String, Integer> NEXT_INDEX = new HashMap<String, Integer>();
    private static final HashMap<String, Clip> MUSIC_CLIPS = new HashMap<String, Clip>();

    private static boolean isEnabled;
    private static double musicVolume = DEFAULT_MUSIC_VOLUME;
    private static double effectVolume = DEFAULT_EFFECT_VOLUME;
    private static String currentMusic = "";

    /**
     * Turns all sound on or off.
     *
     * @param isOn true to turn sound on
     */
    public static void setEnabled(boolean isOn) {
        isEnabled = isOn;
    }

    /**
     * Plays a sound effect. Up to four copies of one sound can play at once.
     *
     * @param name the sound file name without .wav
     */
    public static void play(String name) {
        if (!isEnabled || effectVolume <= 0) {
            return;
        }
        Clip clip = getNextClip(name);
        if (clip != null) {
            clip.stop();
            setVolume(clip, effectVolume * getBaseVolume(name));
            clip.setFramePosition(0);
            clip.start();
        }
    }

    private static Clip getNextClip(String name) {
        if (!CLIPS.containsKey(name)) {
            Clip[] list = new Clip[COPIES];
            for (int i = 0; i < COPIES; i++) {
                list[i] = loadClip(name);
            }
            CLIPS.put(name, list);
            NEXT_INDEX.put(name, 0);
        }
        int index = NEXT_INDEX.get(name);
        NEXT_INDEX.put(name, (index + 1) % COPIES);
        return CLIPS.get(name)[index];
    }

    private static double getBaseVolume(String name) {
        double base = 1.0;
        if (name.startsWith("shoot")) {
            base = SHOOT_VOLUME;
        } else if ("enemy_die".equals(name)) {
            base = DIE_VOLUME;
        }
        return base;
    }

    private static Clip loadClip(String name) {
        Clip clip = null;
        try {
            InputStream input = ClassLoader.getSystemResourceAsStream("sounds/" + name + ".wav");
            AudioInputStream audio = AudioSystem.getAudioInputStream(new BufferedInputStream(input));
            Clip opened = AudioSystem.getClip();
            opened.open(audio);
            clip = opened;
        } catch (IOException | UnsupportedAudioFileException | LineUnavailableException | IllegalArgumentException e) {
            System.out.println("Cannot load sound: " + name);
        }
        return clip;
    }

    private static void setVolume(Clip clip, double volume) {
        if (!clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            return;
        }
        FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
        float db;
        if (volume <= SILENT_VOLUME) {
            db = gain.getMinimum();
        } else {
            db = (float) (DECIBEL_FACTOR * Math.log10(volume));
        }
        db = Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), db));
        gain.setValue(db);
    }

    private static Clip getMusicClip(String name) {
        if (!MUSIC_CLIPS.containsKey(name)) {
            MUSIC_CLIPS.put(name, loadClip(name));
        }
        return MUSIC_CLIPS.get(name);
    }

    /**
     * Loads all music before the game starts.
     */
    public static void preloadMusic() {
        if (isEnabled) {
            getMusicClip(MENU_MUSIC);
            getMusicClip(GAME_MUSIC);
            getMusicClip(BOSS_MUSIC);
        }
    }

    /**
     * Plays a music track on loop.
     *
     * @param name the sound file name without .wav
     */
    public static void playMusic(String name) {
        if (!isEnabled || name.equals(currentMusic)) {
            return;
        }
        stopCurrentMusic();
        currentMusic = name;
        Clip clip = getMusicClip(name);
        if (clip != null) {
            setVolume(clip, musicVolume * MUSIC_LEVEL);
            clip.setFramePosition(0);
            clip.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }

    private static void stopCurrentMusic() {
        Clip clip = MUSIC_CLIPS.get(currentMusic);
        if (clip != null) {
            clip.stop();
        }
    }

    /**
     * Stops the music.
     */
    public static void stopMusic() {
        stopCurrentMusic();
        currentMusic = "";
    }

    /**
     * Changes the music volume.
     *
     * @param volume the volume from 0 to 1
     */
    public static void setMusicVolume(double volume) {
        musicVolume = clamp(volume);
        Clip clip = MUSIC_CLIPS.get(currentMusic);
        if (clip != null) {
            setVolume(clip, musicVolume * MUSIC_LEVEL);
        }
    }

    /**
     * Changes the sound effect volume.
     *
     * @param volume the volume from 0 to 1
     */
    public static void setEffectVolume(double volume) {
        effectVolume = clamp(volume);
    }

    private static double clamp(double volume) {
        return Math.max(0, Math.min(1, volume));
    }

    /**
     * Returns the music volume.
     *
     * @return the volume from 0 to 1
     */
    public static double getMusicVolume() {
        return musicVolume;
    }

    /**
     * Returns the sound effect volume.
     *
     * @return the volume from 0 to 1
     */
    public static double getEffectVolume() {
        return effectVolume;
    }
}
