package com.comp2042.model.coin;

import com.comp2042.model.game.Game;
import com.comp2042.model.game.Obstacle;
import com.comp2042.model.snake.Snake;
import javafx.scene.image.Image;

/**
 * Power-up coin that enables temporary wrap-around borders until the next coin is collected.
 */
public class BlueCoin extends Coin {
    private Image image = new Image("resources/views/res/bluecoin.png");

    /**
     * Spawns a blue coin avoiding the player snake and obstacles.
     *
     * @param x        board width in cells
     * @param y        board height in cells
     * @param snek     the player snake to avoid
     * @param obstacle board obstacles to avoid
     */
    public BlueCoin(int x, int y, Snake snek, Obstacle obstacle) {
        super(x, y, snek, obstacle);
    }

    /**
     * Spawns a blue coin avoiding both snakes and obstacles.
     *
     * @param x          board width in cells
     * @param y          board height in cells
     * @param snek       the player snake to avoid
     * @param obstacle   board obstacles to avoid
     * @param extraSnake optional second snake to avoid while alive
     */
    public BlueCoin(int x, int y, Snake snek, Obstacle obstacle, Snake extraSnake) {
        super(x, y, snek, obstacle, extraSnake);
    }

    @Override
    public Image getImage() {
        return image;
    }

    @Override
    public String getEffectLabel() {
        return "NO BORDER";
    }

    /**
     * Awards standard points and allows the snake to wrap across board borders.
     *
     * @param game     current game state
     * @param snake    snake receiving temporary border wrap-around
     * @param obstacle board obstacle container
     */
    @Override
    public void applyEffect(Game game, Snake snake, Obstacle obstacle) {
        super.applyEffect(game, snake, obstacle);
        snake.ignoreBorders(true);
    }
}
