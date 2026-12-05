package com.comp2042.model.game;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Immutable configuration describing a single playable level, including its
 * target score, speed multiplier, board theme color, rival AI toggle, and fixed obstacle layout.
 */
public class LevelConfig {

    private final int levelNumber;
    private final String name;
    private final int targetScore;
    private final double speedMultiplier;
    private final boolean enemyEnabled;
    private final String boardColorHex;
    private final List<Point> fixedObstacles;

    /**
     * Constructs an immutable level configuration with defensive copying of obstacle points.
     *
     * @param levelNumber     1-based level index
     * @param name            display title for the level
     * @param targetScore     score required to advance or win on this level
     * @param speedMultiplier multiplier applied to the base game speed
     * @param enemyEnabled    whether the AI rival snake spawns on this level
     * @param boardColorHex   hex RGB background color for the grid canvas
     * @param fixedObstacles  list of fixed obstacle grid coordinates
     */
    public LevelConfig(int levelNumber, String name, int targetScore, double speedMultiplier,
                       boolean enemyEnabled, String boardColorHex, List<Point> fixedObstacles) {
        this.levelNumber = levelNumber;
        this.name = name;
        this.targetScore = targetScore;
        this.speedMultiplier = speedMultiplier;
        this.enemyEnabled = enemyEnabled;
        this.boardColorHex = boardColorHex;

        List<Point> copied = new ArrayList<>();
        for (Point point : fixedObstacles) {
            copied.add(new Point(point));
        }
        this.fixedObstacles = Collections.unmodifiableList(copied);
    }

    /**
     * Returns the 1-based level number.
     *
     * @return level number
     */
    public int getLevelNumber() {
        return levelNumber;
    }

    /**
     * Returns the display name of this level.
     *
     * @return level title
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the score threshold needed to clear this level.
     *
     * @return target score points
     */
    public int getTargetScore() {
        return targetScore;
    }

    /**
     * Returns the speed multiplier for this level.
     *
     * @return level speed multiplier
     */
    public double getSpeedMultiplier() {
        return speedMultiplier;
    }

    /**
     * Indicates whether the AI rival snake is active on this level.
     *
     * @return {@code true} if rival AI is enabled
     */
    public boolean isEnemyEnabled() {
        return enemyEnabled;
    }

    /**
     * Returns the hex color string used to fill the game board background.
     *
     * @return hex RGB color code without a leading hash
     */
    public String getBoardColorHex() {
        return boardColorHex;
    }

    /**
     * Returns a defensive copy of the fixed obstacle coordinates for this level.
     *
     * @return mutable list of copied obstacle {@link Point} coordinates
     */
    public List<Point> getFixedObstacles() {
        List<Point> copy = new ArrayList<>();
        for (Point point : fixedObstacles) {
            copy.add(new Point(point));
        }
        return copy;
    }
}
