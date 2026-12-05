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

public class ViewManager {

    private Stage primaryStage = new Stage();
    private Parent root;

    private Stage gameStage;

    private Image snakeLogo = new Image("resources/views/res/SnakeLogoWhite.png");

    public ViewManager() {
    }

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

    public Stage getPrimaryStage() {
        return primaryStage;
    }

    public void initGameStage() {
        gameStage = new Stage();
        gameStage.setTitle("Snake Game");
        gameStage.getIcons().add(snakeLogo);
        gameStage.setResizable(false);
    }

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
