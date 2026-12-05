package com.comp2042.view;

import com.comp2042.Main;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.InputStream;

/**
 * Manages the application's JavaFX stages (main menu and game window) and registers
 * bundled retro pixel fonts before loading FXML layouts.
 */
public class ViewManager {

    private Stage primaryStage = new Stage();
    private Parent root;

    private Stage gameStage;

    private Image snakeLogo = new Image("resources/views/res/SnakeLogoWhite.png");

    /**
     * Constructs a new {@link ViewManager}.
     */
    public ViewManager() {
    }

    /**
     * Loads custom pixel fonts, initializes the main menu FXML scene, and displays the primary stage.
     */
    public void initializeMainMenu() {
        loadCustomFonts();
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(Main.class.getResource("/resources/views/MainMenu.fxml"));
            root = loader.load();
        } catch (IOException exception) {
            exception.printStackTrace();
        }

        Scene mainScene = new Scene(root);

        primaryStage.setScene(mainScene);
        primaryStage.setResizable(false);
        primaryStage.getIcons().add(snakeLogo);
        primaryStage.setTitle("Snake Game");
        primaryStage.show();
    }

    /**
     * Returns the primary stage hosting the main menu and settings view.
     *
     * @return primary JavaFX {@link Stage}
     */
    public Stage getPrimaryStage() {
        return primaryStage;
    }

    /**
     * Creates and configures a fresh non-resizable stage for a gameplay session.
     */
    public void initGameStage() {
        gameStage = new Stage();
        gameStage.setTitle("Snake Game");
        gameStage.getIcons().add(snakeLogo);
        gameStage.setResizable(false);
    }

    /**
     * Returns the active gameplay window stage.
     *
     * @return game JavaFX {@link Stage}
     */
    public Stage getGameStage() {
        return gameStage;
    }

    private void loadCustomFonts() {
        loadFontResource("/resources/views/res/SFPixelate.ttf", 18);
        loadFontResource("/resources/views/res/SFPixelateShaded-Bold.ttf", 40);
    }

    private void loadFontResource(String resourcePath, double size) {
        try (InputStream stream = Main.class.getResourceAsStream(resourcePath)) {
            if (stream != null) {
                Font.loadFont(stream, size);
            }
        } catch (IOException exception) {
            exception.printStackTrace();
        }
    }
}
