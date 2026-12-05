package com.comp2042.model;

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

    public Game(int x, int y, boolean powerUp, char difficulty) {
        this(x, y, powerUp, Difficulty.fromCode(difficulty));
    }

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

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public void resetScore() {
        scorePoints = 0;
    }

    public double getMultiplier() {
        return multiplier;
    }

    public void addPoints(int n) {
        scorePoints += n;
    }

    public int getScorePoints() {
        return scorePoints;
    }

    public boolean isPowerUp() {
        return powerUp;
    }

    public double getSpeed() {
        return speed;
    }

    public boolean isNoBorder() {
        return noBorder;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }
}
