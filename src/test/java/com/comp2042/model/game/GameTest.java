package com.comp2042.model.game;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameTest {

    @Test
    void addPointsAndResetScoreManageSingleScoreState() {
        Game game = new Game(20, 20, true, Difficulty.NORMAL);
        assertEquals(0, game.getScorePoints());

        game.addPoints(15);
        game.addPoints(20);
        assertEquals(35, game.getScorePoints(), "addPoints should accumulate scorePoints");

        game.resetScore();
        assertEquals(0, game.getScorePoints(), "resetScore should restore scorePoints to 0");
    }

    @Test
    void difficultyConfigAppliesSpeedAndBorderRules() {
        Game easy = new Game(20, 20, true, Difficulty.EASY);
        Game hard = new Game(20, 20, false, Difficulty.HARD);

        assertTrue(easy.isNoBorder(), "Easy difficulty should enable wrap-around borders");
        assertFalse(hard.isNoBorder(), "Hard difficulty should use solid borders");
        assertTrue(hard.getSpeed() > easy.getSpeed(), "Hard difficulty should move faster than Easy");
    }

    @Test
    void boardHeightSelectsAppropriateCellMultiplier() {
        Game standardBoard = new Game(20, 20, true, 'N');
        Game largeBoard = new Game(60, 60, true, 'N');

        assertEquals(20.0, standardBoard.getMultiplier(), "Standard boards should use 20px cells");
        assertEquals(10.0, largeBoard.getMultiplier(), "Boards taller than 50 rows should use 10px cells");
    }
}