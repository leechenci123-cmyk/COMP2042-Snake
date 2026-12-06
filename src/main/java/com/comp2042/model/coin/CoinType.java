package com.comp2042.model.coin;

/**
 * Identifies the kind of a {@link Coin} without any rendering details.
 * <p>
 * The model only reports which type a coin is; the view decides which sprite to draw for it
 * (see {@code com.comp2042.view.game.SpriteRegistry}). This keeps the model free of JavaFX images.
 */
public enum CoinType {
    /** Standard red coin worth 5 points. */
    NORMAL,
    /** Gold coin worth 15 points. */
    GOLD,
    /** Rainbow coin that gives a temporary speed bonus. */
    RAINBOW,
    /** Blue coin that lets the snake wrap across borders. */
    BLUE,
    /** Silver coin that adds extra obstacles to the board. */
    SILVER
}
