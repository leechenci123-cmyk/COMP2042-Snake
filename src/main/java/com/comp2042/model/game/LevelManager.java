package com.comp2042.model.game;

import java.awt.Point;
import java.util.List;

/**
 * Manages progression across playable game levels, tracking the active
 * {@link LevelConfig}, advancement thresholds, final-level victory, and restarts.
 */
public class LevelManager {

    /** Score threshold required to advance from Level 1 to Level 2. */
    public static final int LEVEL_1_TARGET_SCORE = 50;
    /** Score threshold required to win Level 2. */
    public static final int LEVEL_2_TARGET_SCORE = 200;
    private static final double LEVEL_1_SPEED_MULTIPLIER = 1.0;
    private static final double LEVEL_2_SPEED_MULTIPLIER = 1.1;

    private final List<LevelConfig> levels;
    private final int startingLevelIndex;
    private int currentLevelIndex;

    /**
     * Creates a level manager starting at Level 1.
     */
    public LevelManager() {
        this(1);
    }

    /**
     * Creates a level manager starting at the specified 1-based level number.
     *
     * @param startingLevelNumber initial level number ({@code 1} to {@link #getTotalLevels()})
     * @throws IllegalArgumentException if {@code startingLevelNumber} is out of range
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
     * Returns the configuration of the currently active level.
     *
     * @return current {@link LevelConfig}
     */
    public LevelConfig getCurrentLevel() {
        return levels.get(currentLevelIndex);
    }

    /**
     * Returns the total number of configured levels.
     *
     * @return level count
     */
    public int getTotalLevels() {
        return levels.size();
    }

    /**
     * Indicates whether another level exists after the current level.
     *
     * @return {@code true} if not yet on the final level
     */
    public boolean hasNextLevel() {
        return currentLevelIndex < levels.size() - 1;
    }

    /**
     * Checks whether the current score qualifies to advance to the next level.
     *
     * @param currentScorePoints the player's accumulated score
     * @return {@code true} if a next level exists and the score meets the current target
     */
    public boolean shouldAdvance(int currentScorePoints) {
        return hasNextLevel() && currentScorePoints >= getCurrentLevel().getTargetScore();
    }

    /**
     * Checks whether the player has won the game by reaching the final level's target score.
     *
     * @param currentScorePoints the player's accumulated score
     * @return {@code true} if on the final level and score meets or exceeds its target
     */
    public boolean isFinalLevelWon(int currentScorePoints) {
        return !hasNextLevel() && currentScorePoints >= getCurrentLevel().getTargetScore();
    }

    /**
     * Advances the active level index by one if a next level exists.
     *
     * @return {@code true} if advancement succeeded; {@code false} if already on the final level
     */
    public boolean advanceToNextLevel() {
        if (!hasNextLevel()) {
            return false;
        }
        currentLevelIndex++;
        return true;
    }

    /**
     * Resets progression back to the starting level selected when this manager was created.
     */
    public void resetToStartingLevel() {
        currentLevelIndex = startingLevelIndex;
    }
}
