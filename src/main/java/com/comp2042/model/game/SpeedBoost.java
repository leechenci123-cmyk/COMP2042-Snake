package com.comp2042.model.game;

import com.comp2042.model.snake.Snake;

/**
 * Manages the player's active speed-boost ability, which doubles movement speed for
 * {@value #DURATION_MS} ms at the cost of one tail segment when the snake has at least
 * {@value #MIN_LENGTH_TO_BOOST} segments.
 */
public class SpeedBoost {

    /** Minimum total snake length required to activate a boost. */
    public static final int MIN_LENGTH_TO_BOOST = 3;
    /** Speed multiplier applied while boost is active. */
    public static final double BOOST_MULTIPLIER = 2.0;
    /** Duration of a single speed boost in milliseconds. */
    public static final long DURATION_MS = 3000L;

    private boolean active = false;
    private long endTimeMillis = 0L;

    /** Creates a new inactive {@link SpeedBoost} controller. */
    public SpeedBoost() {
    }

    /**
     * Attempts to activate speed boost using the current system clock.
     *
     * @param snake the player's snake whose tail will be shortened by one segment
     * @return {@code true} if boost was activated; {@code false} if ineligible or already active
     */
    public boolean tryActivate(Snake snake) {
        return tryActivate(snake, System.currentTimeMillis());
    }

    /**
     * Attempts to activate speed boost at a supplied timestamp for deterministic testing.
     *
     * @param snake     the player's snake
     * @param nowMillis current timestamp in milliseconds
     * @return {@code true} if boost was activated; {@code false} otherwise
     */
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

    /**
     * Checks whether an active boost has expired using the current system clock.
     *
     * @return {@code true} if the boost transitioned from active to expired on this call
     */
    public boolean update() {
        return update(System.currentTimeMillis());
    }

    /**
     * Checks whether an active boost has expired at the supplied timestamp.
     *
     * @param nowMillis current timestamp in milliseconds
     * @return {@code true} if the boost expired on this call; {@code false} otherwise
     */
    public boolean update(long nowMillis) {
        if (active && nowMillis >= endTimeMillis) {
            active = false;
            endTimeMillis = 0L;
            return true;
        }
        return false;
    }

    /**
     * Indicates whether the speed boost is currently active.
     *
     * @return {@code true} while boost is active
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Returns the current speed multiplier ({@link #BOOST_MULTIPLIER} when active, {@code 1.0} otherwise).
     *
     * @return active speed multiplier
     */
    public double getSpeedMultiplier() {
        return active ? BOOST_MULTIPLIER : 1.0;
    }

    /**
     * Immediately cancels any active speed boost and clears its timer.
     */
    public void reset() {
        active = false;
        endTimeMillis = 0L;
    }
}
