package com.retech.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public final class SceneManager {

    private SceneManager() {}

    public static Parent loadView(String resourcePath) throws IOException {
        URL resource = SceneManager.class.getResource(resourcePath);

        if (resource == null) {
            throw new IOException("View not found: " + resourcePath);
        }

        return new FXMLLoader(resource).load();
    }

    public static void setScene(Stage stage, String resourcePath, String title) throws IOException {
        Parent root = loadView(resourcePath);
        Scene scene = new Scene(root);
        applyStylesheet(scene);
        stage.setTitle(title);
        stage.setScene(scene);
    }

    public static void setScene(Stage stage, String resourcePath, String title,
                                double width, double height) throws IOException {
        Parent root = loadView(resourcePath);
        Scene scene = new Scene(root, width, height);
        applyStylesheet(scene);
        stage.setTitle(title);
        stage.setScene(scene);
    }

    private static void applyStylesheet(Scene scene) throws IOException {
        URL stylesheet = SceneManager.class.getResource("/css/style.css");

        if (stylesheet == null) {
            throw new IOException("Stylesheet not found: /css/style.css");
        }

        scene.getStylesheets().add(stylesheet.toExternalForm());
    }
}
