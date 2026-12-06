package com.comp2042.model.game;

import com.comp2042.model.coin.Coin;
import com.comp2042.model.snake.Direction;
import com.comp2042.model.snake.EnemySnake;
import com.comp2042.model.snake.Snake;
import javafx.application.Platform;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the local 2-player rules in {@link PvpMatch}.
 * Player 1 always starts in the default position: head (10, 10), body (11, 10), so moving
 * LEFT puts its next head on (9, 10).
 */
class PvpMatchTest {

    private Game game;
    private Obstacle obstacle;
    private Snake player1;
    private PvpMatch match;

    @BeforeAll
    static void initJavaFx() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        try {
            Platform.startup(latch::countDown);
        } catch (IllegalStateException alreadyStarted) {
            latch.countDown();
        }
        latch.await();
    }

    @BeforeEach
    void setUp() {
        game = new Game(20, 20, true, 'N');
        obstacle = new Obstacle(20, 20);
        player1 = new Snake(20, 20, false, obstacle);
        match = new PvpMatch();
    }

    private EnemySnake player2(Point head, List<Point> body, Direction facing) {
        return new EnemySnake(20, 20, head, body, facing, obstacle);
    }

    @Test
    void headOnCollisionIntoSameCellIsDraw() {
        EnemySnake p2 = player2(new Point(8, 10), List.of(new Point(6, 10), new Point(7, 10)), Direction.RIGHT);

        PvpMatch.Result result = match.step(player1, p2, Direction.LEFT, Direction.RIGHT, new ArrayList<>(), game);

        assertEquals(PvpMatch.Result.DRAW, result, "Both heads entering (9, 10) should be a draw");
    }

    @Test
    void swappingHeadCellsIsDraw() {
        EnemySnake p2 = player2(new Point(9, 10), List.of(new Point(7, 10), new Point(8, 10)), Direction.RIGHT);

        PvpMatch.Result result = match.step(player1, p2, Direction.LEFT, Direction.RIGHT, new ArrayList<>(), game);

        assertEquals(PvpMatch.Result.DRAW, result, "Heads passing through each other should be a draw");
    }

    @Test
    void hittingOtherSnakeBodyLosesAndWinnerKeepsLength() {
        EnemySnake p2 = player2(new Point(9, 12),
                List.of(new Point(9, 9), new Point(9, 10), new Point(9, 11)), Direction.DOWN);

        PvpMatch.Result result = match.step(player1, p2, Direction.LEFT, Direction.DOWN, new ArrayList<>(), game);

        assertEquals(PvpMatch.Result.PLAYER_2_WINS, result, "Player 1 ran into Player 2's body at (9, 10)");
        assertTrue(player1.getDead());
        assertFalse(p2.getDead());
        assertEquals(4, p2.getLength(), "The winner should not grow on the final step");
    }

    @Test
    void coinsAreRemovedAndScoredForTheRightPlayer() {
        EnemySnake p2 = player2(new Point(3, 3), List.of(new Point(1, 3), new Point(2, 3)), Direction.RIGHT);
        List<Coin> coins = new ArrayList<>(List.of(new Coin(new Point(9, 10)), new Coin(new Point(4, 3))));

        PvpMatch.Result result = match.step(player1, p2, Direction.LEFT, Direction.RIGHT, coins, game);

        assertEquals(PvpMatch.Result.ONGOING, result);
        assertEquals(5, game.getScorePoints(), "Player 1's points go to Game");
        assertEquals(5, match.getPlayer2Score(), "Player 2's points go to PvpMatch");
        assertEquals(2, match.getCoinsEatenLastStep());
        assertTrue(coins.isEmpty(), "Eaten coins should be removed from the board");

        match.reset();
        assertEquals(0, match.getPlayer2Score(), "reset() should clear Player 2's score");
    }

    @Test
    void reachingTargetScoreWinsTheMatch() {
        EnemySnake p2 = player2(new Point(3, 3), List.of(new Point(1, 3), new Point(2, 3)), Direction.RIGHT);
        game.addPoints(PvpMatch.TARGET_SCORE - 5);
        List<Coin> coins = new ArrayList<>(List.of(new Coin(new Point(9, 10))));

        PvpMatch.Result result = match.step(player1, p2, Direction.LEFT, Direction.RIGHT, coins, game);

        assertEquals(PvpMatch.Result.PLAYER_1_WINS, result, "Player 1 reaches exactly the target score");
    }
}
