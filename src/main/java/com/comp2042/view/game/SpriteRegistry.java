package com.comp2042.view.game;

import com.comp2042.model.coin.CoinType;
import com.comp2042.model.snake.Snake;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.effect.Effect;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;

import java.util.EnumMap;
import java.util.Map;

/**
 * Loads every board sprite once and decides how each model object is drawn.
 * <p>
 * Before this class existed, {@code Snake} and every {@code Coin} loaded their own JavaFX images,
 * so the model depended on the GUI toolkit. Now the model only reports facts
 * ({@link CoinType}, {@link Snake#isRival()}) and this view-side class maps them to images.
 */
public class SpriteRegistry {

    private static final String RES = "resources/views/res/";
    private static final Color OBSTACLE_COLOR = Color.BLACK;
    private static final double RIVAL_HUE = -0.68;
    private static final double RIVAL_SATURATION = 0.25;

    private final Map<CoinType, Image> coinImages = new EnumMap<>(CoinType.class);
    private final SnakeSprites playerSprites;
    private final SnakeSprites rivalSprites;

    /**
     * Loads the coin and snake images and prepares one sprite set for the player
     * and a red-tinted one for the rival.
     */
    public SpriteRegistry() {
        coinImages.put(CoinType.NORMAL, new Image(RES + "redcoin.png"));
        coinImages.put(CoinType.GOLD, new Image(RES + "goldcoin.png"));
        coinImages.put(CoinType.RAINBOW, new Image(RES + "rainbowcoin.png"));
        coinImages.put(CoinType.BLUE, new Image(RES + "bluecoin.png"));
        coinImages.put(CoinType.SILVER, new Image(RES + "silvercoin.png"));

        Image head = new Image(RES + "snakehead.png");
        Image body = new Image(RES + "snakebody.png");
        Image turn = new Image(RES + "snaketurnleft.png");
        Image tail = new Image(RES + "snaketail.png");

        ColorAdjust rivalTint = new ColorAdjust();
        rivalTint.setHue(RIVAL_HUE);
        rivalTint.setSaturation(RIVAL_SATURATION);

        // Separate ImageViews per set: the tint is set on the ImageView, so sharing them would tint both snakes.
        playerSprites = new SnakeSprites(head, body, turn, tail, null);
        rivalSprites = new SnakeSprites(head, body, turn, tail, rivalTint);
    }

    /**
     * Returns the sprite for a coin type.
     *
     * @param type the coin's {@link CoinType}
     * @return the matching coin image
     */
    public Image coinImage(CoinType type) {
        return coinImages.get(type);
    }

    /**
     * Returns the sprite set to draw a snake with: red for the rival, normal for the player.
     *
     * @param snake the snake to draw
     * @return the matching {@link SnakeSprites}
     */
    public SnakeSprites spritesFor(Snake snake) {
        return snake.isRival() ? rivalSprites : playerSprites;
    }

    /**
     * Returns the fill colour used for obstacle cells.
     *
     * @return obstacle colour
     */
    public Color obstacleColor() {
        return OBSTACLE_COLOR;
    }

    /**
     * The four rotatable sprite views (head, straight body, corner, tail) used to draw one snake.
     */
    public static final class SnakeSprites {
        private final ImageView head;
        private final ImageView body;
        private final ImageView turn;
        private final ImageView tail;

        private SnakeSprites(Image headImage, Image bodyImage, Image turnImage, Image tailImage, Effect effect) {
            head = createView(headImage, effect);
            body = createView(bodyImage, effect);
            turn = createView(turnImage, effect);
            tail = createView(tailImage, effect);
        }

        private static ImageView createView(Image image, Effect effect) {
            ImageView view = new ImageView(image);
            view.setEffect(effect);
            return view;
        }

        /**
         * Returns the head sprite view.
         *
         * @return head view
         */
        public ImageView head() {
            return head;
        }

        /**
         * Returns the straight body sprite view.
         *
         * @return body view
         */
        public ImageView body() {
            return body;
        }

        /**
         * Returns the corner (turn) sprite view.
         *
         * @return turn view
         */
        public ImageView turn() {
            return turn;
        }

        /**
         * Returns the tail sprite view.
         *
         * @return tail view
         */
        public ImageView tail() {
            return tail;
        }
    }
}
