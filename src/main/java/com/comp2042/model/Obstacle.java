package com.comp2042.model;

import javafx.scene.paint.Color;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Obstacle {
    private Color color = Color.BLACK;
    private ArrayList<Point> obstacles = new ArrayList<>();
    private int x;
    private int y;

    public Obstacle(int x, int y) {
       this.x = x;
       this.y = y;
    }

    public void newObstacles(Snake snek, Coin coin, int amount) {
        if (obstacles.size() > 50) {
            return;
        }
        Random rnd = new Random();
        Point p;
        for (int i=0; i<amount; i++) {
            do {
                p = new Point(rnd.nextInt(x ), rnd.nextInt(y));
            } while (coin.getPos().equals(p) || snek.getBody().contains(p) || obstacles.contains(p) ||snek.getHead().equals(p));
            obstacles.add(p);
        }
    }

    /**
     * Adds predefined obstacle coordinates that lie inside the board and are not already present.
     *
     * @param points fixed obstacle coordinates to place on the board
     */
    public void addFixedObstacles(List<Point> points) {
        for (Point p : points) {
            if (p.x >= 0 && p.x < x && p.y >= 0 && p.y < y && !obstacles.contains(p)) {
                obstacles.add(new Point(p));
            }
        }
    }

    public Color getColor() {
        return color;
    }

    public ArrayList<Point> getObstacles() {
        return obstacles;
    }

    public void reset() {
        obstacles.clear();
    }
}
