package com.comp2042.model;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Immutable configuration describing a single playable game level.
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
     * Creates a new immutable level configuration.
     *
     * @param levelNumber     1-based level number
     * @param name            display name of the level
     * @param targetScore     score points required to clear or win this level
     * @param speedMultiplier multiplier applied to the base game speed
     * @param enemyEnabled    whether the AI enemy snake is active in this level
     * @param boardColorHex   hex RGB color string for the board background
     * @param fixedObstacles  predefined obstacle coordinates for this level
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

    public int getLevelNumber() {
        return levelNumber;
    }

    public String getName() {
        return name;
    }

    public int getTargetScore() {
        return targetScore;
    }

    public double getSpeedMultiplier() {
        return speedMultiplier;
    }

    public boolean isEnemyEnabled() {
        return enemyEnabled;
    }

    public String getBoardColorHex() {
        return boardColorHex;
    }

    /**
     * Returns defensive copies of this level's fixed obstacle coordinates.
     *
     * @return list of obstacle points
     */
    public List<Point> getFixedObstacles() {
        List<Point> copy = new ArrayList<>();
        for (Point point : fixedObstacles) {
            copy.add(new Point(point));
        }
        return copy;
    }
}
