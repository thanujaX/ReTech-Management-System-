package com.retech.controller;

import com.retech.session.Session;
import com.retech.util.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.InputStream;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    @FXML
    private StackPane leftPane;

    @FXML
    private ImageView leftBgImage;

    @FXML
    private StackPane rightPane;

    @FXML
    private ImageView rightBgImage;

    private static final String LEFT_BACKGROUND_IMAGE = "/images/login-left.jpg";
    private static final String RIGHT_BACKGROUND_IMAGE = "/images/login.bg.jpg";

    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "1234";

    @FXML
    public void initialize() {
        errorLabel.visibleProperty().bind(
                errorLabel.textProperty().isNotEmpty()
        );

        errorLabel.managedProperty().bind(
                errorLabel.textProperty().isNotEmpty()
        );

        leftBgImage.fitWidthProperty().bind(leftPane.widthProperty());
        leftBgImage.fitHeightProperty().bind(leftPane.heightProperty());

        rightBgImage.fitWidthProperty().bind(rightPane.widthProperty());
        rightBgImage.fitHeightProperty().bind(rightPane.heightProperty());

        loadLeftPaneBackground();
        loadRightPaneBackground();
    }

    private void loadLeftPaneBackground() {
        try (InputStream input = getClass().getResourceAsStream(LEFT_BACKGROUND_IMAGE)) {
            if (input == null) {
                System.err.println("Left image not found: " + LEFT_BACKGROUND_IMAGE);
                return;
            }

            leftBgImage.setImage(new Image(input));

        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    private void loadRightPaneBackground() {
        try (InputStream input = getClass().getResourceAsStream(RIGHT_BACKGROUND_IMAGE)) {
            if (input == null) {
                System.err.println("Right image not found: " + RIGHT_BACKGROUND_IMAGE);
                return;
            }

            rightBgImage.setImage(new Image(input));

        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter username and password.");
            return;
        }

        if (username.equals(ADMIN_USERNAME) && password.equals(ADMIN_PASSWORD)) {
            errorLabel.setText("");

            try {
                Scene currentScene = usernameField.getScene();
                Stage stage = (Stage) currentScene.getWindow();

                SceneManager.setScene(
                        stage,
                        "/fxml/dashboard.fxml",
                        "ReTech - Dashboard",
                        Math.max(currentScene.getWidth(), 1200),
                        Math.max(currentScene.getHeight(), 720)
                );

                Session.getInstance().start(username);

                stage.setMinWidth(1100);
                stage.setMinHeight(680);
                stage.setResizable(true);

                if (!stage.isMaximized()) {
                    stage.centerOnScreen();
                }

                stage.show();

            } catch (Exception exception) {
                exception.printStackTrace();

                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error");
                alert.setHeaderText("Dashboard Error");
                alert.setContentText(
                        "Unable to open Dashboard. Please check dashboard.fxml."
                );
                alert.showAndWait();
            }

        } else {
            errorLabel.setText("Invalid username or password.");
            passwordField.clear();
            passwordField.requestFocus();
        }
    }

    @FXML
    private void handleClear() {
        usernameField.clear();
        passwordField.clear();
        errorLabel.setText("");
        usernameField.requestFocus();
    }
}