package com.comp2042.model;

import java.awt.Point;
import java.util.List;

public class LevelManager {

    public static final int LEVEL_1_TARGET_SCORE = 50;
    public static final int LEVEL_2_TARGET_SCORE = 200;
    private static final double LEVEL_1_SPEED_MULTIPLIER = 1.0;
    private static final double LEVEL_2_SPEED_MULTIPLIER = 1.1;

    private final List<LevelConfig> levels;
    private final int startingLevelIndex;
    private int currentLevelIndex;

    public LevelManager() {
        this(1);
    }

    public LevelManager(int startingLevelNumber) {
        this.levels = createDefaultLevels();
        if (startingLevelNumber < 1 || startingLevelNumber > levels.size()) {
            throw new IllegalArgumentException("Invalid starting level: " + startingLevelNumber);
        }
        this.startingLevelIndex = startingLevelNumber - 1;
        this.currentLevelIndex = this.startingLevelIndex;
    }

    private static List<LevelConfig> createDefaultLevels() {
        LevelConfig level1 = new LevelConfig(
                1,
                "Level 1: Classic",
                LEVEL_1_TARGET_SCORE,
                LEVEL_1_SPEED_MULTIPLIER,
                false,
                "feffe4",
                List.of()
        );

        LevelConfig level2 = new LevelConfig(
                2,
                "Level 2: Rival Arena",
                LEVEL_2_TARGET_SCORE,
                LEVEL_2_SPEED_MULTIPLIER,
                true,
                "eaf4ff",
                List.of(
                        new Point(4, 4),
                        new Point(15, 4),
                        new Point(4, 15),
                        new Point(15, 15)
                )
        );

        return List.of(level1, level2);
    }

    public LevelConfig getCurrentLevel() {
        return levels.get(currentLevelIndex);
    }

    public int getTotalLevels() {
        return levels.size();
    }

    public boolean hasNextLevel() {
        return currentLevelIndex < levels.size() - 1;
    }

    public boolean shouldAdvance(int currentScorePoints) {
        return hasNextLevel() && currentScorePoints >= getCurrentLevel().getTargetScore();
    }

    public boolean isFinalLevelWon(int currentScorePoints) {
        return !hasNextLevel() && currentScorePoints >= getCurrentLevel().getTargetScore();
    }

    public boolean advanceToNextLevel() {
        if (!hasNextLevel()) {
            return false;
        }
        currentLevelIndex++;
        return true;
    }

    public void resetToStartingLevel() {
        currentLevelIndex = startingLevelIndex;
    }
}
