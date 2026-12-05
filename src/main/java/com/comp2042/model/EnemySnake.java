package com.comp2042.model;

import javafx.scene.effect.ColorAdjust;

import java.awt.Point;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class EnemySnake extends Snake {

    public static final int INITIAL_LENGTH = 2;
    public static final long RESPAWN_DELAY_MS = 5000L;

    private Direction currentDirection;
    private long respawnAtMillis = 0L;

    public EnemySnake(int width, int height, Point startHead, List<Point> startBody,
                      Direction startDirection, Obstacle obstacle) {
        super(width, height, startHead, startBody, false, obstacle);
        this.currentDirection = startDirection;
        setSnakeDir(startDirection.getRotationAngle());
        applyEnemySpriteTint();
    }

    private void applyEnemySpriteTint() {
        ColorAdjust tint = new ColorAdjust();
        tint.setHue(-0.68);
        tint.setSaturation(0.25);
        getImageViewHead().setEffect(tint);
        getImageViewBody().setEffect(tint);
        getImageViewTurn().setEffect(tint);
        getImageViewTail().setEffect(tint);
    }

    public static EnemySnake spawnSafely(int width, int height, Obstacle obstacle, Snake player, List<Coin> coins) {
        return spawnSafely(width, height, obstacle, player, coins, INITIAL_LENGTH);
    }

    public static EnemySnake spawnSafely(int width, int height, Obstacle obstacle, Snake player,
                                         List<Coin> coins, int initialLength) {
        int length = Math.max(2, initialLength);
        SpawnLayout layout = findSafeSpawn(width, height, obstacle, player, coins, length);
        if (layout == null) {
            return null;
        }
        return new EnemySnake(width, height, layout.head, layout.body, layout.direction, obstacle);
    }

    @Override
    public void move(Direction dir) {
        if (dir != null) {
            this.currentDirection = dir;
        }
        super.move(this.currentDirection);
    }

    public Direction getCurrentDirection() {
        return currentDirection;
    }

    public void markDead() {
        markDead(System.currentTimeMillis());
    }

    public void markDead(long nowMillis) {
        kill();
        respawnAtMillis = nowMillis + RESPAWN_DELAY_MS;
    }

    public boolean tryRespawn(Obstacle obstacle, Snake player, List<Coin> coins) {
        return tryRespawn(System.currentTimeMillis(), obstacle, player, coins);
    }

    public boolean tryRespawn(long nowMillis, Obstacle obstacle, Snake player, List<Coin> coins) {
        if (!getDead() || nowMillis < respawnAtMillis) {
            return false;
        }
        SpawnLayout layout = findSafeSpawn(getBoardWidth(), getBoardHeight(), obstacle, player, coins, INITIAL_LENGTH);
        if (layout == null) {
            return false;
        }
        resetSegments(layout.head, layout.body);
        this.currentDirection = layout.direction;
        setSnakeDir(layout.direction.getRotationAngle());
        revive();
        respawnAtMillis = 0L;
        return true;
    }

    public List<Point> collectDropPositions(Obstacle obstacle, Snake player, List<Coin> existingCoins) {
        Set<Point> uniquePositions = new LinkedHashSet<>();
        uniquePositions.addAll(getBody());
        uniquePositions.add(getHead());

        List<Point> drops = new ArrayList<>();
        for (Point p : uniquePositions) {
            if (isValidDropPosition(p, obstacle, player, existingCoins)) {
                drops.add(new Point(p));
            }
        }
        return drops;
    }

    private boolean isValidDropPosition(Point p, Obstacle obstacle, Snake player, List<Coin> existingCoins) {
        if (p.x < 0 || p.x >= getBoardWidth() || p.y < 0 || p.y >= getBoardHeight()) {
            return false;
        }
        if (obstacle != null && obstacle.getObstacles().contains(p)) {
            return false;
        }
        if (player != null && player.occupies(p)) {
            return false;
        }
        if (existingCoins != null) {
            for (Coin coin : existingCoins) {
                if (coin.getPos().equals(p)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static SpawnLayout findSafeSpawn(int width, int height, Obstacle obstacle, Snake player,
                                             List<Coin> coins, int initialLength) {
        List<SpawnLayout> preferred = List.of(
                buildHorizontalLayout(1, 1, Direction.RIGHT, initialLength),
                buildHorizontalLayout(width - 2, 1, Direction.LEFT, initialLength),
                buildHorizontalLayout(1, height - 2, Direction.RIGHT, initialLength),
                buildHorizontalLayout(width - 2, height - 2, Direction.LEFT, initialLength)
        );

        SpawnLayout best = null;
        int bestDistance = -1;
        for (SpawnLayout candidate : preferred) {
            if (isLayoutSafe(candidate, width, height, obstacle, player, coins)) {
                int dist = player == null ? 0 : manhattanDistance(candidate.head, player.getHead());
                if (dist > bestDistance) {
                    bestDistance = dist;
                    best = candidate;
                }
            }
        }
        if (best != null) {
            return best;
        }

        for (int y = 0; y < height; y++) {
            for (int x = 0; x <= width - initialLength; x++) {
                SpawnLayout candidate = buildHorizontalLayout(x, y, Direction.RIGHT, initialLength);
                if (isLayoutSafe(candidate, width, height, obstacle, player, coins)) {
                    return candidate;
                }
            }
        }
        return null;
    }

    private static SpawnLayout buildHorizontalLayout(int tailX, int y, Direction dir, int initialLength) {
        List<Point> body = new ArrayList<>();
        int step = dir == Direction.RIGHT ? 1 : -1;
        for (int i = 0; i < initialLength - 1; i++) {
            body.add(new Point(tailX + i * step, y));
        }
        Point head = new Point(tailX + (initialLength - 1) * step, y);
        return new SpawnLayout(head, body, dir);
    }

    private static boolean isLayoutSafe(SpawnLayout layout, int width, int height,
                                        Obstacle obstacle, Snake player, List<Coin> coins) {
        List<Point> allCells = new ArrayList<>(layout.body);
        allCells.add(layout.head);

        for (Point p : allCells) {
            if (p.x < 0 || p.x >= width || p.y < 0 || p.y >= height) {
                return false;
            }
            if (obstacle != null && obstacle.getObstacles().contains(p)) {
                return false;
            }
            if (player != null && player.occupies(p)) {
                return false;
            }
            if (coins != null) {
                for (Coin coin : coins) {
                    if (coin.getPos().equals(p)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private static int manhattanDistance(Point a, Point b) {
        return Math.abs(a.x - b.x) + Math.abs(a.y - b.y);
    }

    private static class SpawnLayout {
        final Point head;
        final List<Point> body;
        final Direction direction;

        SpawnLayout(Point head, List<Point> body, Direction direction) {
            this.head = head;
            this.body = body;
            this.direction = direction;
        }
    }
}
