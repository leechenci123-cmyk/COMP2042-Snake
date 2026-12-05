package com.comp2042.model.game;

import com.comp2042.model.coin.Coin;
import com.comp2042.model.coin.SilverCoin;
import com.comp2042.model.snake.Snake;
import javafx.scene.paint.Color;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Manages obstacle grid coordinates on the board, supporting both fixed level layouts
 * and bounded random obstacle generation triggered by {@link SilverCoin}.
 */
public class Obstacle {
    private Color color = Color.BLACK;
    private ArrayList<Point> obstacles = new ArrayList<>();
    private int x;
    private int y;

    /**
     * Creates an empty obstacle container bounded by the specified board dimensions.
     *
     * @param x board width in cells
     * @param y board height in cells
     */
    public Obstacle(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Generates up to {@code amount} random non-overlapping obstacles avoiding the snake,
     * the current coin, and existing obstacles, stopping early if the board is crowded.
     *
     * @param snek   the player snake to avoid
     * @param coin   the active coin to avoid
     * @param amount requested number of obstacles to add
     */
    public void newObstacles(Snake snek, Coin coin, int amount) {
        if (obstacles.size() > 50) {
            return;
        }
        Random rnd = new Random();
        int maxAttempts = x * y * 2;
        for (int i = 0; i < amount; i++) {
            Point p = null;
            boolean placed = false;
            for (int attempt = 0; attempt < maxAttempts; attempt++) {
                p = new Point(rnd.nextInt(x), rnd.nextInt(y));
                if (!coin.getPos().equals(p)
                        && !snek.getBody().contains(p)
                        && !obstacles.contains(p)
                        && !snek.getHead().equals(p)) {
                    placed = true;
                    break;
                }
            }
            if (!placed) {
                return;
            }
            obstacles.add(p);
        }
    }

    /**
     * Adds predefined level obstacle positions, ignoring out-of-bounds or duplicate cells.
     *
     * @param points fixed obstacle grid positions to add
     */
    public void addFixedObstacles(List<Point> points) {
        for (Point p : points) {
            if (p.x >= 0 && p.x < x && p.y >= 0 && p.y < y && !obstacles.contains(p)) {
                obstacles.add(new Point(p));
            }
        }
    }

    /**
     * Returns the fill color used when rendering obstacles.
     *
     * @return obstacle {@link Color}
     */
    public Color getColor() {
        return color;
    }

    /**
     * Returns the list of active obstacle grid coordinates.
     *
     * @return list of obstacle {@link Point} positions
     */
    public ArrayList<Point> getObstacles() {
        return obstacles;
    }

    /**
     * Removes all obstacles from the board.
     */
    public void reset() {
        obstacles.clear();
    }
}
