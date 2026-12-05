package com.comp2042.model;

import javafx.scene.image.Image;
import java.util.Random;
public class SilverCoin extends Coin {
    private Image image = new Image("resources/views/res/silvercoin.png");

    public SilverCoin(int x, int y, Snake snek, Obstacle obstacle) {
        super(x, y, snek, obstacle);
    }

    public SilverCoin(int x, int y, Snake snek, Obstacle obstacle, Snake extraSnake) {
        super(x, y, snek, obstacle, extraSnake);
    }

    @Override
    public Image getImage() {
        return image;
    }

    @Override
    public void applyEffect(Game game, Snake snake, Obstacle obstacle) {
        super.applyEffect(game, snake, obstacle);
        Random rnd = new Random();
        int oldNum = obstacle.getObstacles().size();
        int maxExtra = Math.max(1, game.getWidth() * game.getHeight() / 20);
        obstacle.newObstacles(snake, this, rnd.nextInt(maxExtra) + 3);
        int newNum = obstacle.getObstacles().size();
        game.decMaxScore(newNum - oldNum);
    }
    
}
