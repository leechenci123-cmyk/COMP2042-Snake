package com.comp2042.view;

public enum SoundEffect {
    COIN(1.0, 0.7),
    BOOST(1.45, 0.8),
    ENEMY_KILL(1.3, 0.9),
    LEVEL_UP(1.6, 0.9),
    GAME_WIN(1.8, 1.0),
    GAME_OVER(0.55, 0.85);

    private final double rate;
    private final double volume;

    SoundEffect(double rate, double volume) {
        this.rate = rate;
        this.volume = volume;
    }

    public double getRate() {
        return rate;
    }

    public double getVolume() {
        return volume;
    }
}
