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

    public void applyEffect(Game game, Snake snake, Obstacle obstacle) {
        game.addPoints(getPoints());
    }
    public Coin(int x, int y, Snake snek, Obstacle obstacle) {
        int tx;
        int ty;
        do {
            Random rnd = new Random();

            tx = rnd.nextInt(x);
            ty = rnd.nextInt(y);
            pos = new Point(tx, ty);
        } while (snek.getHead().equals(pos) || snek.getBody().contains(pos) || obstacle.getObstacles().contains(pos));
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
