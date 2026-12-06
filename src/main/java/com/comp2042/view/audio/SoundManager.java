package com.comp2042.view.audio;

import javafx.scene.media.AudioClip;

import java.net.URL;

/**
 * Singleton audio manager responsible for playing pitch-shifted {@link SoundEffect}
 * cues from the bundled {@code coinSound.wav} resource and managing global mute state.
 */
public class SoundManager {

    private static final String COIN_SOUND_RESOURCE = "/resources/views/res/coinSound.wav";

    private static SoundManager instance;

    private AudioClip coinClip;
    private boolean muted = false;

    private SoundManager() {
        loadCoinClip();
    }

    /**
     * Returns the single shared {@link SoundManager} instance, creating it lazily on first access.
     *
     * @return singleton {@link SoundManager}
     */
    public static SoundManager getInstance() {
        if (instance == null) {
            instance = new SoundManager();
        }
        return instance;
    }

    private void loadCoinClip() {
        try {
            URL resource = getClass().getResource(COIN_SOUND_RESOURCE);
            if (resource != null) {
                coinClip = new AudioClip(resource.toExternalForm());
            }
        } catch (RuntimeException ignored) {
            coinClip = null;
        }
    }

    /**
     * Plays the requested sound effect preset if audio is not muted and the clip loaded successfully.
     *
     * @param effect the {@link SoundEffect} preset to play
     */
    public void play(SoundEffect effect) {
        if (muted || effect == null || coinClip == null) {
            return;
        }
        try {
            coinClip.play(effect.getVolume(), 0.0, effect.getRate(), 0.0, 1);
        } catch (RuntimeException ignored) {
        }
    }

    /**
     * Returns whether global audio output is currently muted.
     *
     * @return {@code true} if muted
     */
    public boolean isMuted() {
        return muted;
    }

    /**
     * Sets the global mute state.
     *
     * @param muted {@code true} to silence audio; {@code false} to enable playback
     */
    public void setMuted(boolean muted) {
        this.muted = muted;
    }

    /**
     * Toggles the global mute state and returns the resulting value.
     *
     * @return {@code true} if audio is now muted; {@code false} if unmuted
     */
    public boolean toggleMute() {
        this.muted = !this.muted;
        return this.muted;
    }
}
