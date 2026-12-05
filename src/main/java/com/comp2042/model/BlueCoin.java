package com.comp2042.model;

import javafx.scene.image.Image;

public class BlueCoin extends Coin {
    private Image image = new Image("resources/views/res/bluecoin.png");

    public BlueCoin(int x, int y, Snake snek, Obstacle obstacle) {
        super(x, y, snek, obstacle);
    }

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

    @Override
    public void applyEffect(Game game, Snake snake, Obstacle obstacle) {
        super.applyEffect(game, snake, obstacle);
        snake.ignoreBorders(true);
    }
}
