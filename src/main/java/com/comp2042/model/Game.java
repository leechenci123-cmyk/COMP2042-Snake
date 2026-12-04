package com.comp2042.model;

import javafx.scene.paint.Color;

public class Game {
    private static final int INITIAL_SNAKE_LENGTH = 2;
    private static final int LARGE_BOARD_THRESHOLD = 50;
    private static final double SMALL_CELL_SIZE = 10.0;
    private static final double DEFAULT_CELL_SIZE = 20.0;

    private Color color = Color.web("feffe4");
    private int width;
    private int height;
    private int score;
    private int maxScore;
    private double multiplier;
    private int scorePoints;
    private double speed;
    private boolean powerUp;
    private boolean noBorder;
    private Difficulty difficulty;

    public Game(int x, int y, boolean powerUp, char difficulty) {
        this(x, y, powerUp, Difficulty.fromCode(difficulty));
    }

    public Game(int x, int y, boolean powerUp, Difficulty difficulty) {
        this.difficulty = difficulty != null ? difficulty : Difficulty.NORMAL;
        this.speed = this.difficulty.getPlayerSpeed();
        this.noBorder = this.difficulty.isNoBorder();
        this.powerUp = powerUp;
        width = x;
        height = y;
        maxScore = x * y - INITIAL_SNAKE_LENGTH;
        if (height > LARGE_BOARD_THRESHOLD) {
            multiplier = SMALL_CELL_SIZE;
        } else {
            multiplier = DEFAULT_CELL_SIZE;
        }
    }

    public boolean gameWon() {
        return score == maxScore;
    }

    public void incScore() {
        score++;
    }

    public void decMaxScore(int num) {
        this.maxScore -= (num);
    }//directly use new obstacle number

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public void resetScore() {
        score = 0;
        scorePoints = 0;
        maxScore = width * height - INITIAL_SNAKE_LENGTH;
    }

    public Color getColor() {
        return color;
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
