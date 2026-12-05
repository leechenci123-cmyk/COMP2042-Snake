package com.comp2042.model.game;

/**
 * Difficulty tiers controlling base player speed, wall wrap-around behaviour,
 * and rival AI speed and player-avoidance tuning.
 */
public enum Difficulty {
    /** Easy tier: wrap-around borders with slower, more forgiving rival AI. */
    EASY('E', "Easy", 8.5, true, 0.75, 0.35),
    /** Normal tier: solid borders with balanced speed and AI dodge rate. */
    NORMAL('N', "Normal", 8.5, false, 0.95, 0.75),
    /** Hard tier: faster game speed, solid borders, and full AI player avoidance. */
    HARD('H', "Hard", 13.0, false, 1.0, 1.0);

    private final char code;
    private final String displayName;
    private final double playerSpeed;
    private final boolean noBorder;
    private final double enemySpeedFactor;
    private final double enemyDodgeChance;

    Difficulty(char code, String displayName, double playerSpeed, boolean noBorder,
               double enemySpeedFactor, double enemyDodgeChance) {
        this.code = code;
        this.displayName = displayName;
        this.playerSpeed = playerSpeed;
        this.noBorder = noBorder;
        this.enemySpeedFactor = enemySpeedFactor;
        this.enemyDodgeChance = enemyDodgeChance;
    }

    /**
     * Resolves a legacy single-character difficulty code ({@code 'E'}, {@code 'N'}, or {@code 'H'}).
     *
     * @param code single-character difficulty identifier
     * @return matching {@link Difficulty}, or {@link #NORMAL} if unrecognized
     */
    public static Difficulty fromCode(char code) {
        for (Difficulty difficulty : values()) {
            if (difficulty.code == code) {
                return difficulty;
            }
        }
        return NORMAL;
    }

    /**
     * Returns the legacy single-character code for this difficulty.
     *
     * @return difficulty character code
     */
    public char getCode() {
        return code;
    }

    /**
     * Returns the human-readable name shown in the UI.
     *
     * @return display name such as {@code "Easy"} or {@code "Hard"}
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns the base player tick speed (steps per second) for this difficulty.
     *
     * @return base player movement speed
     */
    public double getPlayerSpeed() {
        return playerSpeed;
    }

    /**
     * Indicates whether snakes wrap across board borders instead of dying on walls.
     *
     * @return {@code true} if wrap-around borders are enabled
     */
    public boolean isNoBorder() {
        return noBorder;
    }

    /**
     * Returns the rival AI movement speed relative to base player speed.
     *
     * @return multiplier applied to base speed for enemy updates
     */
    public double getEnemySpeedFactor() {
        return enemySpeedFactor;
    }

    /**
     * Returns the probability in {@code [0.0, 1.0]} that the rival AI avoids the player's body.
     *
     * @return player avoidance probability
     */
    public double getEnemyDodgeChance() {
        return enemyDodgeChance;
    }
}
