package com.comp2042.model.coin;

import com.comp2042.model.game.Obstacle;
import com.comp2042.model.snake.Snake;
import javafx.scene.image.Image;

/**
 * High-value power-up coin that awards 15 points instead of the standard 5.
 */
public class GoldCoin extends Coin {

    private Image image = new Image("resources/views/res/goldcoin.png");

    /**
     * Spawns a gold coin avoiding the player snake and obstacles.
     *
     * @param x        board width in cells
     * @param y        board height in cells
     * @param snek     the player snake to avoid
     * @param obstacle board obstacles to avoid
     */
    public GoldCoin(int x, int y, Snake snek, Obstacle obstacle) {
        super(x, y, snek, obstacle);
    }

    /**
     * Spawns a gold coin avoiding both snakes and obstacles.
     *
     * @param x          board width in cells
     * @param y          board height in cells
     * @param snek       the player snake to avoid
     * @param obstacle   board obstacles to avoid
     * @param extraSnake optional second snake to avoid while alive
     */
    public GoldCoin(int x, int y, Snake snek, Obstacle obstacle, Snake extraSnake) {
        super(x, y, snek, obstacle, extraSnake);
    }

    @Override
    public Image getImage() {
        return image;
    }

    /**
     * Returns the bonus point value for a gold coin.
     *
     * @return {@code 15} points
     */
    @Override
    public int getPoints() {
        int points = 15;
        return points;
    }
}
