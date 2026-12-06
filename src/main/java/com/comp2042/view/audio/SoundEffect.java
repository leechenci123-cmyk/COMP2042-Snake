package com.comp2042.view.audio;

/**
 * Sound effect presets defining playback pitch ({@code rate}) and volume
 * for reusing the bundled {@code coinSound.wav} clip across gameplay events.
 */
public enum SoundEffect {
    /** Standard coin pickup sound. */
    COIN(1.0, 0.7),
    /** Speed boost activation cue. */
    BOOST(1.45, 0.8),
    /** Rival snake elimination cue. */
    ENEMY_KILL(1.3, 0.9),
    /** Level advancement fanfare cue. */
    LEVEL_UP(1.6, 0.9),
    /** Match or final level victory cue. */
    GAME_WIN(1.8, 1.0),
    /** Low-pitched game-over cue. */
    GAME_OVER(0.55, 0.85);

    private final double rate;
    private final double volume;

    SoundEffect(double rate, double volume) {
        this.rate = rate;
        this.volume = volume;
    }

    /**
     * Returns the playback pitch rate for this sound effect.
     *
     * @return playback rate multiplier
     */
    public double getRate() {
        return rate;
    }

    /**
     * Returns the relative playback volume in {@code [0.0, 1.0]}.
     *
     * @return volume level
     */
    public double getVolume() {
        return volume;
    }
}
