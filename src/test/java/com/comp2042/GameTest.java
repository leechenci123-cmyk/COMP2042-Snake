package com.comp2042;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameTest {

    @Test
    void decMaxScoreReducesWinTargetByExactObstacleCount() {
        Game game = new Game(4, 4, true, 'N'); // 初始 maxScore = 14
        game.decMaxScore(4);                   // 预期新 maxScore = 10

        for (int i = 0; i < 9; i++) {
            game.incScore();
        }
        assertFalse(game.gameWon(), "吃到第 9 个时不应该赢");

        game.incScore(); // 第 10 个
        assertTrue(game.gameWon(), "吃到第 10 个时应该正好获胜");
    }
}