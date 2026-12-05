package com.comp2042.model.game;

/**
 * Holds board dimensions, cell scaling, active {@link Difficulty} settings,
 * power-up toggle, and the primary player score for a game session.
 */
public class Game {
    private static final int LARGE_BOARD_THRESHOLD = 50;
    private static final double SMALL_CELL_SIZE = 10.0;
    private static final double DEFAULT_CELL_SIZE = 20.0;

    private final int width;
    private final int height;
    private final double multiplier;
    private int scorePoints;
    private final double speed;
    private final boolean powerUp;
    private final boolean noBorder;
    private final Difficulty difficulty;

    /**
     * Creates a game configuration using a legacy single-character difficulty code.
     *
     * @param x          board width in grid cells
     * @param y          board height in grid cells
     * @param powerUp    whether special power-up coins can spawn
     * @param difficulty difficulty character code ({@code 'E'}, {@code 'N'}, or {@code 'H'})
     */
    public Game(int x, int y, boolean powerUp, char difficulty) {
        this(x, y, powerUp, Difficulty.fromCode(difficulty));
    }

    /**
     * Creates a game configuration with an explicit {@link Difficulty} tier.
     *
     * @param x          board width in grid cells
     * @param y          board height in grid cells
     * @param powerUp    whether special power-up coins can spawn
     * @param difficulty difficulty tier (defaults to {@link Difficulty#NORMAL} if {@code null})
     */
    public Game(int x, int y, boolean powerUp, Difficulty difficulty) {
        this.difficulty = difficulty != null ? difficulty : Difficulty.NORMAL;
        this.speed = this.difficulty.getPlayerSpeed();
        this.noBorder = this.difficulty.isNoBorder();
        this.powerUp = powerUp;
        this.width = x;
        this.height = y;
        if (height > LARGE_BOARD_THRESHOLD) {
            this.multiplier = SMALL_CELL_SIZE;
        } else {
            this.multiplier = DEFAULT_CELL_SIZE;
        }
    }

    /**
     * Returns the board width in grid cells.
     *
     * @return grid width
     */
    public int getWidth() {
        return width;
    }

    /**
     * Returns the board height in grid cells.
     *
     * @return grid height
     */
    public int getHeight() {
        return height;
    }

    /**
     * Resets the accumulated player score back to zero.
     */
    public void resetScore() {
        scorePoints = 0;
    }

    /**
     * Returns the base pixel size per grid cell before fullscreen scaling.
     *
     * @return cell size in pixels
     */
    public double getMultiplier() {
        return multiplier;
    }

    /**
     * Adds points to the player's current score.
     *
     * @param n number of points to add
     */
    public void addPoints(int n) {
        scorePoints += n;
    }

    /**
     * Returns the player's current score.
     *
     * @return accumulated score points
     */
    public int getScorePoints() {
        return scorePoints;
    }

    /**
     * Indicates whether special power-up coins are enabled for this session.
     *
     * @return {@code true} if power-ups are enabled
     */
    public boolean isPowerUp() {
        return powerUp;
    }

    /**
     * Returns the base tick speed derived from the selected {@link Difficulty}.
     *
     * @return base steps per second
     */
    public double getSpeed() {
        return speed;
    }

    /**
     * Indicates whether snakes wrap across board borders by default.
     *
     * @return {@code true} if border wrap-around is enabled
     */
    public boolean isNoBorder() {
        return noBorder;
    }

    /**
     * Returns the active {@link Difficulty} tier for this game session.
     *
     * @return active {@link Difficulty}
     */
    public Difficulty getDifficulty() {
        return difficulty;
    }
}
