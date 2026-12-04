package com.comp2042.model;

public class SpeedBoost {

    public static final int MIN_LENGTH_TO_BOOST = 3;
    public static final double BOOST_MULTIPLIER = 2.0;
    public static final long DURATION_MS = 3000L;

    private boolean active = false;
    private long endTimeMillis = 0L;

    public boolean tryActivate(Snake snake) {
        return tryActivate(snake, System.currentTimeMillis());
    }

    public boolean tryActivate(Snake snake, long nowMillis) {
        if (active || snake == null || snake.getLength() < MIN_LENGTH_TO_BOOST) {
            return false;
        }
        if (!snake.shrinkTail()) {
            return false;
        }
        active = true;
        endTimeMillis = nowMillis + DURATION_MS;
        return true;
    }

    public boolean update() {
        return update(System.currentTimeMillis());
    }

    public boolean update(long nowMillis) {
        if (active && nowMillis >= endTimeMillis) {
            active = false;
            endTimeMillis = 0L;
            return true;
        }
        return false;
    }

    public boolean isActive() {
        return active;
    }

    public double getSpeedMultiplier() {
        return active ? BOOST_MULTIPLIER : 1.0;
    }

    public void reset() {
        active = false;
        endTimeMillis = 0L;
    }
}
