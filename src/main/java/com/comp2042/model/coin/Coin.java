package com.comp2042.model.coin;

import com.comp2042.model.game.Game;
import com.comp2042.model.game.Obstacle;
import com.comp2042.model.snake.Snake;
import javafx.scene.image.Image;

import java.awt.*;
import java.util.Random;

/**
 * Base model representing a collectible coin on the game grid.
 * Subclasses override {@link #getPoints()}, {@link #getSpeedBonus()},
 * {@link #getEffectLabel()}, and {@link #applyEffect(Game, Snake, Obstacle)}
 * to provide polymorphic power-up behaviour.
 */
public class Coin {
    private Point pos;
    private Image image = new Image("resources/views/res/redcoin.png");

    /**
     * Returns the temporary speed bonus granted by collecting this coin.
     *
     * @return speed bonus added to the base tick rate ({@code 0} for standard coins)
     */
    public double getSpeedBonus() {
        return 0;
    }

    /**
     * Returns the HUD status label for any persistent effect granted by this coin.
     *
     * @return status label text, or {@code null} if this coin has no persistent effect
     */
    public String getEffectLabel() {
        return null;
    }

    /**
     * Applies this coin's gameplay effect when collected by a snake.
     *
     * @param game     the current game state to award points to
     * @param snake    the snake that collected the coin
     * @param obstacle board obstacle container
     */
    public void applyEffect(Game game, Snake snake, Obstacle obstacle) {
        game.addPoints(getPoints());
    }

    /**
     * Spawns a coin at a random unoccupied grid cell avoiding the player snake and obstacles.
     *
     * @param x        board width in cells
     * @param y        board height in cells
     * @param snek     the player snake to avoid
     * @param obstacle board obstacles to avoid
     */
    public Coin(int x, int y, Snake snek, Obstacle obstacle) {
        this(x, y, snek, obstacle, null);
    }

    /**
     * Spawns a coin at a random unoccupied grid cell avoiding both snakes and obstacles.
     *
     * @param x          board width in cells
     * @param y          board height in cells
     * @param snek       the player snake to avoid
     * @param obstacle   board obstacles to avoid
     * @param extraSnake an optional second snake (rival AI or Player 2) to avoid while alive
     */
    public Coin(int x, int y, Snake snek, Obstacle obstacle, Snake extraSnake) {
        Random rnd = new Random();
        int maxAttempts = x * y * 2;
        int attempts = 0;
        do {
            int tx = rnd.nextInt(x);
            int ty = rnd.nextInt(y);
            pos = new Point(tx, ty);
            attempts++;
        } while (attempts < maxAttempts && (
                snek.occupies(pos)
                || obstacle.getObstacles().contains(pos)
                || (extraSnake != null && !extraSnake.getDead() && extraSnake.occupies(pos))
        ));
    }

    /**
     * Creates a coin at a fixed grid coordinate (for enemy coin drops and deterministic tests).
     *
     * @param pos the target grid position
     */
    public Coin(Point pos) {
        this.pos = new Point(pos);
    }

    /**
     * Returns a defensive copy of this coin's grid position.
     *
     * @return coin coordinates on the grid
     */
    public Point getPos() {
        return new Point(pos);
    }

    /**
     * Returns the score value awarded for collecting this coin.
     *
     * @return point value ({@code 5} for a standard coin)
     */
    public int getPoints() {
        int points = 5;
        return points;
    }

    /**
     * Returns the sprite image used to render this coin.
     *
     * @return coin sprite {@link Image}
     */
    public Image getImage() {
        return image;
    }
}
