package com.comp2042.view;

import javafx.scene.media.AudioClip;

import java.net.URL;

public class SoundManager {

    private static final String COIN_SOUND_RESOURCE = "/resources/views/res/coinSound.wav";

    private static SoundManager instance;

    private AudioClip coinClip;
    private boolean muted = false;

    private SoundManager() {
        loadCoinClip();
    }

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

    public void play(SoundEffect effect) {
        if (muted || effect == null || coinClip == null) {
            return;
        }
        try {
            coinClip.play(effect.getVolume(), 0.0, effect.getRate(), 0.0, 1);
        } catch (RuntimeException ignored) {
        }
    }

    public boolean isMuted() {
        return muted;
    }

    public void setMuted(boolean muted) {
        this.muted = muted;
    }

    public boolean toggleMute() {
        this.muted = !this.muted;
        return this.muted;
    }
}
