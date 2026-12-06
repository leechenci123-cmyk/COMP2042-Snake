package com.comp2042.model.game;

import com.comp2042.model.coin.Coin;
import com.comp2042.model.snake.Direction;
import com.comp2042.model.snake.Snake;

import java.awt.Point;
import java.util.List;

/**
 * Holds the rules of the local 2-player PvP mode: moving both snakes one step,
 * resolving collisions between them, awarding coin points, and deciding the winner.
 * <p>
 * This class only uses model objects (no JavaFX view or sound), so the match rules
 * can be unit tested. Player 1's score is kept in {@link Game}; Player 2's score is kept here.
 */
public class PvpMatch {

    /** Score a player must reach to win the match. */
    public static final int TARGET_SCORE = 200;
    /** Starting length of Player 2's snake, equal to Player 1's starting length. */
    public static final int INITIAL_LENGTH = 2;

    /** Outcome of a single PvP step. */
    public enum Result {
        /** Both snakes are alive and nobody has reached the target score. */
        ONGOING,
        /** Player 1 won (Player 2 crashed, or Player 1 reached the target score). */
        PLAYER_1_WINS,
        /** Player 2 won (Player 1 crashed, or Player 2 reached the target score). */
        PLAYER_2_WINS,
        /** Head-on collision, both snakes crashed, or both reached the target together. */
        DRAW
    }

    private int player2Score = 0;
    private int coinsEatenLastStep = 0;

    /** Creates a new match with Player 2's score at zero. */
    public PvpMatch() {
    }

    /**
     * Moves both snakes one step and applies the PvP rules.
     * <ol>
     *     <li>A head-on collision (same next cell, or swapping cells) is a draw.</li>
     *     <li>A snake whose next head cell is on the other snake dies; otherwise it moves.</li>
     *     <li>If one snake died, the other wins; if both died, it is a draw.</li>
     *     <li>Surviving snakes eat coins; points go to {@code game} (Player 1) or this match (Player 2).</li>
     *     <li>Reaching {@link #TARGET_SCORE} wins; both reaching it on the same step is a draw.</li>
     * </ol>
     *
     * @param player1    Player 1's snake
     * @param player2    Player 2's snake
     * @param player1Dir direction chosen for Player 1 this step
     * @param player2Dir direction chosen for Player 2 this step
     * @param coins      active coins on the board; eaten coins are removed from this list
     * @param game       game state holding Player 1's score
     * @return the {@link Result} after this step
     */
    public Result step(Snake player1, Snake player2, Direction player1Dir, Direction player2Dir,
                       List<Coin> coins, Game game) {
        coinsEatenLastStep = 0;

        Point p1Next = player1.peekNextHead(player1Dir);
        Point p2Next = player2.peekNextHead(player2Dir);

        boolean headOn = p1Next.equals(p2Next)
                || (p1Next.equals(player2.getHead()) && p2Next.equals(player1.getHead()));
        if (headOn) {
            player1.face(player1Dir);
            player2.face(player2Dir);
            return Result.DRAW;
        }

        boolean p1HitsP2 = player2.occupies(p1Next);
        boolean p2HitsP1 = player1.occupies(p2Next);
        moveOrCrash(player1, player1Dir, p1HitsP2);
        moveOrCrash(player2, player2Dir, p2HitsP1);

        if (player1.getDead() && player2.getDead()) {
            return Result.DRAW;
        }
        if (player1.getDead()) {
            trimTailIfNotOnCoin(player2, coins);
            return Result.PLAYER_2_WINS;
        }
        if (player2.getDead()) {
            trimTailIfNotOnCoin(player1, coins);
            return Result.PLAYER_1_WINS;
        }

        Coin p1Eaten = player1.ateCoin(coins);
        if (p1Eaten != null) {
            coins.remove(p1Eaten);
            game.addPoints(p1Eaten.getPoints());
            coinsEatenLastStep++;
        }
        Coin p2Eaten = player2.ateCoin(coins);
        if (p2Eaten != null) {
            coins.remove(p2Eaten);
            player2Score += p2Eaten.getPoints();
            coinsEatenLastStep++;
        }

        return resultFromScores(game.getScorePoints());
    }

    private void moveOrCrash(Snake snake, Direction dir, boolean hitsOtherSnake) {
        if (hitsOtherSnake) {
            snake.face(dir);
            snake.kill();
        } else {
            snake.move(dir);
        }
    }

    /**
     * Keeps the winner's length correct on the final step. {@link Snake#move(Direction)} adds a
     * head segment, and {@link Snake#ateCoin(List)} normally removes the tail, but it is not
     * called once the match has ended.
     */
    private void trimTailIfNotOnCoin(Snake snake, List<Coin> coins) {
        for (Coin coin : coins) {
            if (snake.getHead().equals(coin.getPos())) {
                return;
            }
        }
        snake.shrinkTail();
    }

    private Result resultFromScores(int player1Score) {
        boolean p1Reached = player1Score >= TARGET_SCORE;
        boolean p2Reached = player2Score >= TARGET_SCORE;
        if (p1Reached && p2Reached) {
            return Result.DRAW;
        }
        if (p1Reached) {
            return Result.PLAYER_1_WINS;
        }
        if (p2Reached) {
            return Result.PLAYER_2_WINS;
        }
        return Result.ONGOING;
    }

    /**
     * Returns Player 2's current score.
     *
     * @return Player 2's score
     */
    public int getPlayer2Score() {
        return player2Score;
    }

    /**
     * Returns how many coins were eaten during the most recent {@link #step}, so the
     * controller can play one coin sound per coin.
     *
     * @return number of coins eaten in the last step (0, 1 or 2)
     */
    public int getCoinsEatenLastStep() {
        return coinsEatenLastStep;
    }

    /**
     * Clears Player 2's score for a new match.
     */
    public void reset() {
        player2Score = 0;
        coinsEatenLastStep = 0;
    }
}
