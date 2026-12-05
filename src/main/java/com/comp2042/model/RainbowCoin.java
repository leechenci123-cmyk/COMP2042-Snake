package com.comp2042.model;

import javafx.scene.image.Image;

public class RainbowCoin extends Coin {
    private Image image = new Image("resources/views/res/rainbowcoin.png");

    public RainbowCoin(int x, int y, Snake snek, Obstacle obstacle) {
        super(x, y, snek, obstacle);
    }

    public RainbowCoin(int x, int y, Snake snek, Obstacle obstacle, Snake extraSnake) {
        super(x, y, snek, obstacle, extraSnake);
    }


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
