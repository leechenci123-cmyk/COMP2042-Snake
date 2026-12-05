package com.comp2042.model.game;

import org.junit.jupiter.api.Test;

import java.awt.Point;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LevelManagerTest {

    @Test
    void level1ShouldAdvanceAtTargetScoreAndSwitchToLevel2() {
        LevelManager manager = new LevelManager(1);

        assertEquals(1, manager.getCurrentLevel().getLevelNumber());
        assertFalse(manager.shouldAdvance(49), "Should not advance below target score");
        assertTrue(manager.shouldAdvance(50), "Should advance once score reaches 50");
        assertFalse(manager.isFinalLevelWon(50), "Clearing Level 1 should not win the whole game");

        assertTrue(manager.advanceToNextLevel(), "Should advance from Level 1 to Level 2");
        assertEquals(2, manager.getCurrentLevel().getLevelNumber());
        assertTrue(manager.getCurrentLevel().isEnemyEnabled(), "Level 2 should enable the AI enemy");
    }

    @Test
    void level2ShouldWinAtFinalTargetScore() {
        LevelManager manager = new LevelManager(1);
        manager.advanceToNextLevel();

        assertFalse(manager.hasNextLevel(), "Level 2 should be the final level");
        assertFalse(manager.shouldAdvance(200), "Final level should not advance further");
        assertFalse(manager.isFinalLevelWon(199), "Should not win below 200 points");
        assertTrue(manager.isFinalLevelWon(200), "Should win at 200 points on Level 2");
        assertFalse(manager.advanceToNextLevel(), "Advancing past final level should return false");
    }

    @Test
    void canStartDirectlyAtLevel2AndResetToStartingLevel() {
        LevelManager managerFromLevel2 = new LevelManager(2);
        assertEquals(2, managerFromLevel2.getCurrentLevel().getLevelNumber());
        managerFromLevel2.resetToStartingLevel();
        assertEquals(2, managerFromLevel2.getCurrentLevel().getLevelNumber());

        LevelManager managerFromLevel1 = new LevelManager(1);
        managerFromLevel1.advanceToNextLevel();
        assertEquals(2, managerFromLevel1.getCurrentLevel().getLevelNumber());
        managerFromLevel1.resetToStartingLevel();
        assertEquals(1, managerFromLevel1.getCurrentLevel().getLevelNumber());
    }

    @Test
    void invalidStartingLevelThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new LevelManager(0));
        assertThrows(IllegalArgumentException.class, () -> new LevelManager(3));
    }

    @Test
    void fixedObstaclesIgnoreOutOfBoundsAndDuplicates() {
        LevelManager manager = new LevelManager(2);
        Obstacle obstacle = new Obstacle(20, 20);

        obstacle.addFixedObstacles(manager.getCurrentLevel().getFixedObstacles());
        assertEquals(4, obstacle.getObstacles().size(), "Level 2 should load 4 fixed obstacles");

        obstacle.addFixedObstacles(List.of(new Point(4, 4), new Point(-1, 5), new Point(20, 10)));
        assertEquals(4, obstacle.getObstacles().size(), "Duplicate or out-of-bounds obstacles must be ignored");
    }
}
