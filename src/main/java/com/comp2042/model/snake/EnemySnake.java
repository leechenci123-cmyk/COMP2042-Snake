package com.comp2042.model.snake;

import com.comp2042.model.coin.Coin;
import com.comp2042.model.game.Obstacle;
import javafx.scene.effect.ColorAdjust;

import java.awt.Point;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Red-tinted rival snake subclass extending {@link Snake}.
 * Serves as the AI opponent on Level 2 (dropping coins on death and respawning safely after 5 seconds)
 * and is reused as Player 2 in local PvP mode via {@link PlayerMovementStrategy}.
 */
public class EnemySnake extends Snake {

    /** Default initial segment count when spawned as an AI rival. */
    public static final int INITIAL_LENGTH = 2;
    /** Delay in milliseconds before a defeated AI rival respawns. */
    public static final long RESPAWN_DELAY_MS = 5000L;

    private Direction currentDirection;
    private long respawnAtMillis = 0L;

    /**
     * Constructs an enemy snake with a custom starting layout, direction, and red sprite tint.
     *
     * @param width          board width in cells
     * @param height         board height in cells
     * @param startHead      initial head position
     * @param startBody      initial body positions (tail first)
     * @param startDirection initial movement {@link Direction}
     * @param obstacle       board obstacle container
     */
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

    /**
     * Spawns an enemy snake with the default AI length ({@value #INITIAL_LENGTH}) in a safe board location.
     *
     * @param width    board width in cells
     * @param height   board height in cells
     * @param obstacle obstacles to avoid
     * @param player   player snake to stay clear of
     * @param coins    active coins to avoid
     * @return a newly spawned {@link EnemySnake}, or {@code null} if no safe spawn exists
     */
    public static EnemySnake spawnSafely(int width, int height, Obstacle obstacle, Snake player, List<Coin> coins) {
        return spawnSafely(width, height, obstacle, player, coins, INITIAL_LENGTH);
    }

    /**
     * Spawns an enemy snake with a custom initial length in a safe location farthest from the player.
     *
     * @param width         board width in cells
     * @param height        board height in cells
     * @param obstacle      obstacles to avoid
     * @param player        player snake to stay clear of
     * @param coins         active coins to avoid
     * @param initialLength desired initial snake length (clamped to at least {@code 2})
     * @return a newly spawned {@link EnemySnake}, or {@code null} if no safe spawn exists
     */
    public static EnemySnake spawnSafely(int width, int height, Obstacle obstacle, Snake player,
                                         List<Coin> coins, int initialLength) {
        int length = Math.max(2, initialLength);
        SpawnLayout layout = findSafeSpawn(width, height, obstacle, player, coins, length);
        if (layout == null) {
            return null;
        }
        return new EnemySnake(width, height, layout.head, layout.body, layout.direction, obstacle);
    }

    /**
     * Advances the rival snake one step while tracking its latest heading.
     *
     * @param dir direction to move (reuses {@link #getCurrentDirection()} if {@code null})
     */
    @Override
    public void move(Direction dir) {
        if (dir != null) {
            this.currentDirection = dir;
        }
        super.move(this.currentDirection);
    }

    /**
     * Returns the enemy snake's current travel direction.
     *
     * @return current {@link Direction}
     */
    public Direction getCurrentDirection() {
        return currentDirection;
    }

    /**
     * Marks this enemy snake dead and schedules respawn after {@value #RESPAWN_DELAY_MS} ms.
     */
    public void markDead() {
        markDead(System.currentTimeMillis());
    }

    /**
     * Marks this enemy snake dead at a supplied timestamp for deterministic testing.
     *
     * @param nowMillis current timestamp in milliseconds
     */
    public void markDead(long nowMillis) {
        kill();
        respawnAtMillis = nowMillis + RESPAWN_DELAY_MS;
    }

    /**
     * Attempts to respawn a defeated enemy snake if its respawn delay has elapsed.
     *
     * @param obstacle obstacles to avoid
     * @param player   player snake to avoid
     * @param coins    active coins to avoid
     * @return {@code true} if the enemy respawned; {@code false} otherwise
     */
    public boolean tryRespawn(Obstacle obstacle, Snake player, List<Coin> coins) {
        return tryRespawn(System.currentTimeMillis(), obstacle, player, coins);
    }

    /**
     * Attempts to respawn a defeated enemy snake at the supplied timestamp.
     *
     * @param nowMillis current timestamp in milliseconds
     * @param obstacle  obstacles to avoid
     * @param player    player snake to avoid
     * @param coins     active coins to avoid
     * @return {@code true} if respawn succeeded; {@code false} if still cooling down or blocked
     */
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

    /**
     * Collects deduplicated valid grid cells along this snake's body and head where coins can drop on death.
     *
     * @param obstacle      board obstacles to exclude
     * @param player        player snake cells to exclude
     * @param existingCoins existing coin cells to exclude
     * @return list of safe drop {@link Point} coordinates
     */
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
