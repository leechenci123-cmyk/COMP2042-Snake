package com.comp2042.model;

import javafx.scene.image.Image;

import java.awt.*;
import java.util.Random;

public class Coin {
    private Point pos;
    private Image image = new Image("resources/views/res/redcoin.png");
    public double getSpeedBonus() {
        return 0;
    }

    public String getEffectLabel() {
        return null;
    }

    public void applyEffect(Game game, Snake snake, Obstacle obstacle) {
        game.addPoints(getPoints());
    }
    public Coin(int x, int y, Snake snek, Obstacle obstacle) {
        this(x, y, snek, obstacle, null);
    }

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

    public Point getPos() {
        return new Point(pos);
    }

    public int getPoints() {
        int points = 5;
        return points;
    }
    public Coin(Point pos) {
        this.pos = new Point(pos);
    }
    public Image getImage() {
        return image;
    }
}
