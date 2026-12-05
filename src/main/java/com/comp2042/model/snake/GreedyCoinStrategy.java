package com.comp2042.model.snake;

import com.comp2042.model.coin.Coin;
import com.comp2042.model.game.Game;
import com.comp2042.model.game.Obstacle;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * AI {@link MovementStrategy} for the Level 2 rival snake.
 * Filters out immediate hazards (walls, obstacles, self-body, and optionally the player snake)
 * and greedily picks the safe direction minimizing Manhattan distance to the nearest coin.
 */
public class GreedyCoinStrategy implements MovementStrategy {

    private Snake rivalSnake;
    private double playerAvoidanceChance = 1.0;
    private final Random random = new Random();

    /**
     * Creates a greedy AI strategy without an assigned rival snake reference.
     */
    public GreedyCoinStrategy() {
    }

    /**
     * Creates a greedy AI strategy aware of the specified rival (player) snake.
     *
     * @param rivalSnake the player snake to avoid when dodging is active
     */
    public GreedyCoinStrategy(Snake rivalSnake) {
        this.rivalSnake = rivalSnake;
    }

    /**
     * Updates the rival snake reference used during safety checks.
     *
     * @param rivalSnake the current player snake instance
     */
    public void setRivalSnake(Snake rivalSnake) {
        this.rivalSnake = rivalSnake;
    }

    /**
     * Sets the probability in {@code [0.0, 1.0]} that the AI avoids cells occupied by the player.
     *
     * @param playerAvoidanceChance avoidance probability clamped to {@code [0.0, 1.0]}
     */
    public void setPlayerAvoidanceChance(double playerAvoidanceChance) {
        this.playerAvoidanceChance = Math.max(0.0, Math.min(1.0, playerAvoidanceChance));
    }

    /**
     * Chooses the safest non-reversing direction moving closest to any active coin.
     *
     * @param snake    the AI-controlled snake
     * @param coins    active coins on the board
     * @param obstacle board obstacle container
     * @param game     current game configuration
     * @return chosen {@link Direction} for the next AI step
     */
    @Override
    public Direction nextDirection(Snake snake, List<Coin> coins, Obstacle obstacle, Game game) {
        Direction currentDir = (snake instanceof EnemySnake enemy)
                ? enemy.getCurrentDirection()
                : Direction.RIGHT;

        boolean avoidPlayer = playerAvoidanceChance >= 1.0
                || (playerAvoidanceChance > 0.0 && random.nextDouble() < playerAvoidanceChance);

        Point head = snake.getHead();
        List<Direction> safeDirections = new ArrayList<>();

        for (Direction candidate : Direction.values()) {
            if (currentDir.isOpposite(candidate)) {
                continue;
            }
            Point nextPos = new Point(head.x + candidate.getDx(), head.y + candidate.getDy());
            if (isSafeCell(nextPos, snake, obstacle, game, avoidPlayer)) {
                safeDirections.add(candidate);
            }
        }

        if (safeDirections.isEmpty()) {
            return currentDir;
        }

        if (coins == null || coins.isEmpty()) {
            return safeDirections.contains(currentDir) ? currentDir : safeDirections.get(0);
        }

        Direction bestDir = safeDirections.get(0);
        int bestDistance = Integer.MAX_VALUE;

        for (Direction candidate : safeDirections) {
            Point nextPos = new Point(head.x + candidate.getDx(), head.y + candidate.getDy());
            int minDistToAnyCoin = findClosestCoinDistance(nextPos, coins);
            if (minDistToAnyCoin < bestDistance) {
                bestDistance = minDistToAnyCoin;
                bestDir = candidate;
            }
        }

        return bestDir;
    }

    private boolean isSafeCell(Point pos, Snake snake, Obstacle obstacle, Game game, boolean avoidPlayer) {
        if (pos.x < 0 || pos.x >= game.getWidth() || pos.y < 0 || pos.y >= game.getHeight()) {
            return false;
        }
        if (obstacle != null && obstacle.getObstacles().contains(pos)) {
            return false;
        }
        if (snake.getBody().contains(pos)) {
            return false;
        }
        if (avoidPlayer && rivalSnake != null && rivalSnake.occupies(pos)) {
            return false;
        }
        return true;
    }

    private int findClosestCoinDistance(Point pos, List<Coin> coins) {
        int minDistance = Integer.MAX_VALUE;
        for (Coin coin : coins) {
            Point coinPos = coin.getPos();
            int dist = Math.abs(pos.x - coinPos.x) + Math.abs(pos.y - coinPos.y);
            if (dist < minDistance) {
                minDistance = dist;
            }
        }
        return minDistance;
    }
}
