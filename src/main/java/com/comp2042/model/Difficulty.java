package com.comp2042.model;

public enum Difficulty {
    EASY('E', "Easy", 8.5, true, 0.75, 0.35),
    NORMAL('N', "Normal", 8.5, false, 0.95, 0.75),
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

    public static Difficulty fromCode(char code) {
        for (Difficulty difficulty : values()) {
            if (difficulty.code == code) {
                return difficulty;
            }
        }
        return NORMAL;
    }

    public char getCode() {
        return code;
    }

    public String getDisplayName() {
        return displayName;
    }

    public double getPlayerSpeed() {
        return playerSpeed;
    }

    public boolean isNoBorder() {
        return noBorder;
    }

    public double getEnemySpeedFactor() {
        return enemySpeedFactor;
    }

    public double getEnemyDodgeChance() {
        return enemyDodgeChance;
    }
}
