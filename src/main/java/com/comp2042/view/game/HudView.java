package com.comp2042.view.game;

import com.comp2042.model.game.Game;
import com.comp2042.model.game.LevelConfig;
import com.comp2042.model.game.LevelManager;
import com.comp2042.view.audio.SoundManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;

/**
 * Heads-up display drawn on top of the game board: the bottom score label, the top status
 * pills ({@code BOOST!}, active coin effect, {@code MUTED}), the centred level/match banner and
 * the end-game overlay with Restart and Main Menu buttons.
 * <p>
 * {@link GameView} draws the board itself; this class owns every JavaFX control around it.
 */
public class HudView {

    private static final String CSS_PATH = "resources/views/styling.css";
    private static final double BANNER_WIDTH = 340;
    private static final double BANNER_WIDTH_FULLSCREEN = 680;

    private final Game game;
    private final LevelManager levelManager;

    private Label scoreLabel;
    private Label boostLabel;
    private Label effectLabel;
    private Label muteLabel;
    private HBox statusBar;
    private Label levelBannerLabel;
    private VBox endGameOverlay;
    private Label endGameTitleLabel;
    private Label endGameScoreLabel;

    private Runnable onRestart;
    private Runnable onMainMenu;

    /**
     * Creates a HUD that reads scores from the given game and level information from the level manager.
     *
     * @param game         current game configuration and score model
     * @param levelManager level progression manager providing level numbers and targets
     */
    public HudView(Game game, LevelManager levelManager) {
        this.game = game;
        this.levelManager = levelManager;
    }

    /** Creates all HUD controls in their initial (hidden or default) state. */
    public void build() {
        scoreLabel = styledLabel("scoreLabel", "");
        scoreLabel.setVisible(true);
        updateScoreLabel();

        boostLabel = styledLabel("boostLabel", "BOOST!");
        showCollapsible(boostLabel, false);

        effectLabel = styledLabel("effectLabel", "");
        showCollapsible(effectLabel, false);

        muteLabel = styledLabel("muteLabel", "MUTED");
        showCollapsible(muteLabel, SoundManager.getInstance().isMuted());

        statusBar = new HBox(8, boostLabel, effectLabel, muteLabel);
        statusBar.setAlignment(Pos.CENTER);
        statusBar.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        statusBar.setMouseTransparent(true);

        levelBannerLabel = styledLabel("levelBannerLabel", "");
        levelBannerLabel.setWrapText(true);
        levelBannerLabel.setTextAlignment(TextAlignment.CENTER);
        levelBannerLabel.setMaxWidth(BANNER_WIDTH);
        levelBannerLabel.setVisible(false);

        buildEndGameOverlay();
    }

    /**
     * Adds the HUD controls to the game pane, above anything already in it, and positions them.
     *
     * @param pane the game's root {@link StackPane}
     */
    public void attachTo(StackPane pane) {
        pane.getChildren().addAll(scoreLabel, statusBar, levelBannerLabel, endGameOverlay);
        StackPane.setAlignment(scoreLabel, Pos.BOTTOM_CENTER);
        StackPane.setAlignment(statusBar, Pos.TOP_CENTER);
        StackPane.setAlignment(levelBannerLabel, Pos.CENTER);
        StackPane.setAlignment(endGameOverlay, Pos.CENTER);
    }

    private Label styledLabel(String id, String text) {
        Label label = new Label(text);
        label.setId(id);
        label.getStylesheets().add(CSS_PATH);
        return label;
    }

    private void buildEndGameOverlay() {
        endGameTitleLabel = new Label("GAME OVER");
        endGameTitleLabel.setId("gameOverLabel");

        endGameScoreLabel = new Label("Final Score: 0");
        endGameScoreLabel.setId("endGameScoreLabel");

        Button restartButton = new Button("Restart");
        restartButton.getStyleClass().add("overlayBtn");
        restartButton.setFocusTraversable(false);
        restartButton.setOnAction(e -> {
            if (onRestart != null) {
                onRestart.run();
            }
        });

        Button mainMenuButton = new Button("Main Menu");
        mainMenuButton.getStyleClass().addAll("overlayBtn", "overlayBtnSecondary");
        mainMenuButton.setFocusTraversable(false);
        mainMenuButton.setOnAction(e -> {
            if (onMainMenu != null) {
                onMainMenu.run();
            }
        });

        endGameOverlay = new VBox(12, endGameTitleLabel, endGameScoreLabel, restartButton, mainMenuButton);
        endGameOverlay.setId("endGameOverlay");
        endGameOverlay.getStylesheets().add(CSS_PATH);
        endGameOverlay.setAlignment(Pos.CENTER);
        endGameOverlay.setPadding(new Insets(20, 28, 20, 28));
        endGameOverlay.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        endGameOverlay.setVisible(false);
    }

    /**
     * Switches every HUD font between windowed and fullscreen sizes.
     *
     * @param fullScreen {@code true} for the larger fullscreen fonts
     */
    public void applyFullscreenFonts(boolean fullScreen) {
        String titleSize = fullScreen ? "46" : "28";
        String textSize = fullScreen ? "28" : "16";
        endGameTitleLabel.setStyle("-fx-font-size: " + titleSize + ";");
        endGameScoreLabel.setStyle("-fx-font-size: " + textSize + ";");
        scoreLabel.setStyle("-fx-font-size: " + (fullScreen ? "32" : "16") + ";");
        boostLabel.setStyle("-fx-font-size: " + textSize + ";");
        effectLabel.setStyle("-fx-font-size: " + textSize + ";");
        muteLabel.setStyle("-fx-font-size: " + textSize + ";");
        levelBannerLabel.setStyle("-fx-font-size: " + textSize + ";");
        levelBannerLabel.setMaxWidth(fullScreen ? BANNER_WIDTH_FULLSCREEN : BANNER_WIDTH);
    }

    /**
     * Registers the callback invoked when the Restart button on the end-game overlay is clicked.
     *
     * @param onRestart restart action callback
     */
    public void setOnRestart(Runnable onRestart) {
        this.onRestart = onRestart;
    }

    /**
     * Registers the callback invoked when the Main Menu button on the end-game overlay is clicked.
     *
     * @param onMainMenu return-to-menu action callback
     */
    public void setOnMainMenu(Runnable onMainMenu) {
        this.onMainMenu = onMainMenu;
    }

    /** Displays the standard single-player Game Over overlay with the final score. */
    public void showGameOver() {
        showEndGame("GAME OVER", "Final Score: " + game.getScorePoints(), false);
    }

    /** Displays the standard single-player victory overlay with the final score. */
    public void showGameWon() {
        showEndGame("YOU WON!", "Final Score: " + game.getScorePoints(), true);
    }

    /**
     * Displays the end-game overlay with a custom title and score summary (used for PvP results).
     *
     * @param title         headline text (e.g., {@code "PLAYER 1 WINS!"} or {@code "DRAW!"})
     * @param scoreSummary  score breakdown line
     * @param positiveStyle {@code true} for victory styling; {@code false} for neutral/defeat styling
     */
    public void showCustomEndGame(String title, String scoreSummary, boolean positiveStyle) {
        showEndGame(title, scoreSummary, positiveStyle);
    }

    private void showEndGame(String title, String scoreSummary, boolean positiveStyle) {
        endGameTitleLabel.setText(title);
        endGameTitleLabel.setId(positiveStyle ? "gameWonLabel" : "gameOverLabel");
        endGameScoreLabel.setText(scoreSummary);
        endGameOverlay.setVisible(true);
    }

    /** Hides the end-game overlay. */
    public void hideEndGameOverlay() {
        endGameOverlay.setVisible(false);
    }

    /**
     * Shows the centred transition or match-start banner with the given message.
     *
     * @param message banner text to display
     */
    public void showLevelBanner(String message) {
        levelBannerLabel.setText(message);
        levelBannerLabel.setVisible(true);
    }

    /** Hides the centred level/match banner. */
    public void hideLevelBanner() {
        levelBannerLabel.setVisible(false);
    }

    /**
     * Shows or hides the top {@code BOOST!} status pill.
     *
     * @param visible {@code true} to display; {@code false} to hide and collapse
     */
    public void setBoostVisible(boolean visible) {
        showCollapsible(boostLabel, visible);
    }

    /**
     * Updates the top power-up status pill text, hiding it when {@code effectText} is {@code null} or blank.
     *
     * @param effectText active coin effect label, or {@code null} to clear
     */
    public void setCoinEffect(String effectText) {
        boolean active = effectText != null && !effectText.isEmpty();
        effectLabel.setText(active ? effectText : "");
        showCollapsible(effectLabel, active);
    }

    /**
     * Shows or hides the top {@code MUTED} status pill.
     *
     * @param muted {@code true} to show the mute badge; {@code false} to hide it
     */
    public void setMutedVisible(boolean muted) {
        showCollapsible(muteLabel, muted);
    }

    /** Hidden pills are also unmanaged so the remaining pills stay centred. */
    private void showCollapsible(Label label, boolean visible) {
        label.setVisible(visible);
        label.setManaged(visible);
    }

    /** Refreshes the bottom score HUD for single-player level progression. */
    public void updateScoreLabel() {
        LevelConfig level = levelManager.getCurrentLevel();
        scoreLabel.setText("Lv." + level.getLevelNumber()
                + " | Score: " + game.getScorePoints()
                + " / " + level.getTargetScore());
    }

    /**
     * Refreshes the bottom score HUD for a local PvP match.
     *
     * @param p1Score     Player 1 score
     * @param p2Score     Player 2 score
     * @param targetScore score required to win the race
     */
    public void updatePvpScoreLabel(int p1Score, int p2Score, int targetScore) {
        scoreLabel.setText("P1: " + p1Score + " | P2: " + p2Score + " (Goal: " + targetScore + ")");
    }
}
