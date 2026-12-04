package com.comp2042.model;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

public class GreedyCoinStrategy implements MovementStrategy {

    private Snake rivalSnake;

    public GreedyCoinStrategy() {
    }

    public GreedyCoinStrategy(Snake rivalSnake) {
        this.rivalSnake = rivalSnake;
    }

    public void setRivalSnake(Snake rivalSnake) {
        this.rivalSnake = rivalSnake;
    }

    @Override
    public Direction nextDirection(Snake snake, List<Coin> coins, Obstacle obstacle, Game game) {
        Direction currentDir = (snake instanceof EnemySnake enemy)
                ? enemy.getCurrentDirection()
                : Direction.RIGHT;

        Point head = snake.getHead();
        List<Direction> safeDirections = new ArrayList<>();

        for (Direction candidate : Direction.values()) {
            if (currentDir.isOpposite(candidate)) {
                continue;
            }
            Point nextPos = new Point(head.x + candidate.getDx(), head.y + candidate.getDy());
            if (isSafeCell(nextPos, snake, obstacle, game)) {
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

    private boolean isSafeCell(Point pos, Snake snake, Obstacle obstacle, Game game) {
        if (pos.x < 0 || pos.x >= game.getWidth() || pos.y < 0 || pos.y >= game.getHeight()) {
            return false;
        }
        if (obstacle != null && obstacle.getObstacles().contains(pos)) {
            return false;
        }
        if (snake.getBody().contains(pos)) {
            return false;
        }
        if (rivalSnake != null && rivalSnake.occupies(pos)) {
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
