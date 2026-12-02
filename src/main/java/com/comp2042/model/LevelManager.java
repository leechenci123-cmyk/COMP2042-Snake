package com.comp2042.model;

import java.awt.Point;
import java.util.List;

/**
 * Manages multi-level progression, level transitions, and level-based win conditions.
 */
public class LevelManager {

    public static final int LEVEL_1_TARGET_SCORE = 50;
    public static final int LEVEL_2_TARGET_SCORE = 200;
    private static final double LEVEL_1_SPEED_MULTIPLIER = 1.0;
    private static final double LEVEL_2_SPEED_MULTIPLIER = 1.1;

    private final List<LevelConfig> levels;
    private final int startingLevelIndex;
    private int currentLevelIndex;

    /**
     * Creates a LevelManager starting at Level 1.
     */
    public LevelManager() {
        this(1);
    }

    /**
     * Creates a LevelManager starting at the specified 1-based level number.
     *
     * @param startingLevelNumber 1-based starting level (e.g. 1 or 2)
     * @throws IllegalArgumentException if the level number is out of range
     */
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

    /**
     * Returns the currently active level configuration.
     *
     * @return current {@link LevelConfig}
     */
    public LevelConfig getCurrentLevel() {
        return levels.get(currentLevelIndex);
    }

    /**
     * Returns the total number of configured playable levels.
     *
     * @return total level count
     */
    public int getTotalLevels() {
        return levels.size();
    }

    /**
     * Checks whether another level exists after the current level.
     *
     * @return {@code true} if there is a next level
     */
    public boolean hasNextLevel() {
        return currentLevelIndex < levels.size() - 1;
    }

    /**
     * Checks whether the player has reached enough points to advance to the next level.
     *
     * @param currentScorePoints current player score points
     * @return {@code true} if the player should transition to the next level
     */
    public boolean shouldAdvance(int currentScorePoints) {
        return hasNextLevel() && currentScorePoints >= getCurrentLevel().getTargetScore();
    }

    /**
     * Checks whether the player has won the game by clearing the final level's target score.
     *
     * @param currentScorePoints current player score points
     * @return {@code true} if on the final level and score meets or exceeds target
     */
    public boolean isFinalLevelWon(int currentScorePoints) {
        return !hasNextLevel() && currentScorePoints >= getCurrentLevel().getTargetScore();
    }

    /**
     * Advances to the next level if available.
     *
     * @return {@code true} if advanced, {@code false} if already on the final level
     */
    public boolean advanceToNextLevel() {
        if (!hasNextLevel()) {
            return false;
        }
        currentLevelIndex++;
        return true;
    }

    /**
     * Resets progression back to the originally selected starting level.
     */
    public void resetToStartingLevel() {
        currentLevelIndex = startingLevelIndex;
    }
}
