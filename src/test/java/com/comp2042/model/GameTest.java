package com.comp2042.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameTest {

    @Test
    void decMaxScoreReducesWinTargetByExactObstacleCount() {
        // Arrange: 4x4 board -> initial maxScore is 4 * 4 - 2 = 14
        Game game = new Game(4, 4, true, 'N');

        // Act: deduct 4 cells for new obstacles -> expected maxScore = 10
        game.decMaxScore(4);

        // Assert: not won at 9, won at 10
        for (int i = 0; i < 9; i++) {
            game.incScore();
        }
        assertFalse(game.gameWon(), "Game should not be won after 9 coins");

        game.incScore();
        assertTrue(game.gameWon(), "Game should be won after 10 coins");
    }

    @Test
    void resetScoreRestoresOriginalMaxScore() {
        // Arrange: 4x4 board (initial maxScore = 14), reduced to 10 by obstacles
        Game game = new Game(4, 4, true, 'N');
        game.decMaxScore(4);
        game.incScore();

        // Act: reset score for a new game
        game.resetScore();

        // Assert: maxScore should be restored to 14 (not left at 10)
        for (int i = 0; i < 13; i++) {
            game.incScore();
        }
        assertFalse(game.gameWon(), "Game should not be won after 13 coins following reset");

        game.incScore();
        assertTrue(game.gameWon(), "Game should be won after 14 coins following reset");
    }
}