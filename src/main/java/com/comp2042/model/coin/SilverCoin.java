package com.comp2042.model.coin;

import com.comp2042.model.game.Game;
import com.comp2042.model.game.Obstacle;
import com.comp2042.model.snake.Snake;
import javafx.scene.image.Image;

import java.util.Random;

/**
 * Hazard power-up coin that spawns additional random obstacles on the board when collected.
 */
public class SilverCoin extends Coin {
    private Image image = new Image("resources/views/res/silvercoin.png");

    /**
     * Spawns a silver coin avoiding the player snake and obstacles.
     *
     * @param x        board width in cells
     * @param y        board height in cells
     * @param snek     the player snake to avoid
     * @param obstacle board obstacles to avoid
     */
    public SilverCoin(int x, int y, Snake snek, Obstacle obstacle) {
        super(x, y, snek, obstacle);
    }

    /**
     * Spawns a silver coin avoiding both snakes and obstacles.
     *
     * @param x          board width in cells
     * @param y          board height in cells
     * @param snek       the player snake to avoid
     * @param obstacle   board obstacles to avoid
     * @param extraSnake optional second snake to avoid while alive
     */
    public SilverCoin(int x, int y, Snake snek, Obstacle obstacle, Snake extraSnake) {
        super(x, y, snek, obstacle, extraSnake);
    }

    @Override
    public Image getImage() {
        return image;
    }

    /**
     * Awards standard points and generates new obstacles across open board cells.
     *
     * @param game     current game state
     * @param snake    snake that collected the coin
     * @param obstacle obstacle container to populate
     */
    @Override
    public void applyEffect(Game game, Snake snake, Obstacle obstacle) {
        super.applyEffect(game, snake, obstacle);
        Random rnd = new Random();
        int maxExtra = Math.max(1, game.getWidth() * game.getHeight() / 20);
        obstacle.newObstacles(snake, this, rnd.nextInt(maxExtra) + 3);
    }
}
