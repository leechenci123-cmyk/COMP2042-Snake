package com.comp2042.model.coin;

import com.comp2042.model.game.Obstacle;
import com.comp2042.model.snake.Snake;
import javafx.scene.image.Image;

/**
 * Power-up coin that grants a temporary speed bonus until the next coin is collected.
 */
public class RainbowCoin extends Coin {
    private Image image = new Image("resources/views/res/rainbowcoin.png");

    /**
     * Spawns a rainbow coin avoiding the player snake and obstacles.
     *
     * @param x        board width in cells
     * @param y        board height in cells
     * @param snek     the player snake to avoid
     * @param obstacle board obstacles to avoid
     */
    public RainbowCoin(int x, int y, Snake snek, Obstacle obstacle) {
        super(x, y, snek, obstacle);
    }

    /**
     * Spawns a rainbow coin avoiding both snakes and obstacles.
     *
     * @param x          board width in cells
     * @param y          board height in cells
     * @param snek       the player snake to avoid
     * @param obstacle   board obstacles to avoid
     * @param extraSnake optional second snake to avoid while alive
     */
    public RainbowCoin(int x, int y, Snake snek, Obstacle obstacle, Snake extraSnake) {
        super(x, y, snek, obstacle, extraSnake);
    }

    /**
     * Returns the speed bonus added to the player's tick rate while active.
     *
     * @return {@code 5.0} speed bonus
     */
    @Override
    public double getSpeedBonus() {
        double speedBonus = 5;
        return speedBonus;
    }

    @Override
    public String getEffectLabel() {
        return "RAINBOW SPEED+";
    }

    @Override
    public Image getImage() {
        return image;
    }
}
