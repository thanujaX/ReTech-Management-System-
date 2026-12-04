package com.retech.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;

import javafx.geometry.Pos;

import javafx.scene.Parent;
import javafx.scene.Scene;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;

import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import javafx.stage.Stage;
import com.retech.session.Session;
import com.retech.util.SceneManager;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Optional;


public class DashboardController {

    // COMPONENTS

    @FXML
    private StackPane contentArea;

    @FXML
    private Label pageTitle;

    @FXML
    private Label dateLabel;


    // INITIALIZE

    @FXML
    public void initialize() {

        dateLabel.setText(
                LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy"))
        );


        loadPage("dashboard-home.fxml", "Dashboard");
    }

    // NAVIGATION

    @FXML
    private void handleNavigation(javafx.event.ActionEvent event) {

        ToggleButton button = (ToggleButton) event.getSource();


        button.setSelected(true);

        String fileName = (String) button.getUserData();

        loadPage(fileName, button.getText());
    }


    private void loadPage(String fileName, String title) {

        pageTitle.setText(title);

        URL url = getClass().getResource("/fxml/" + fileName);


        if (url == null) {

            contentArea.getChildren().setAll(buildComingSoon(title));

            return;
        }

        try {

            Parent page = SceneManager.loadView("/fxml/" + fileName);

            contentArea.getChildren().setAll(page);

        } catch (IOException e) {

            e.printStackTrace();

            Alert alert = new Alert(Alert.AlertType.ERROR);

            alert.setTitle("Error");

            alert.setHeaderText("Page Error");

            alert.setContentText("Unable to open " + fileName + ". Check the console for details.");

            alert.showAndWait();
        }
    }


    private VBox buildComingSoon(String title) {

        Label heading = new Label(title);

        heading.getStyleClass().add("placeholder-title");

        Label text = new Label("This page will be built next.");

        text.getStyleClass().add("placeholder-text");

        VBox box = new VBox(8, heading, text);

        box.setAlignment(Pos.CENTER);

        return box;
    }

    // LOGOUT

    @FXML
    private void handleLogout() {

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);

        confirm.setTitle("Logout");

        confirm.setHeaderText("Log out of ReTech?");

        confirm.setContentText("You will return to the login screen.");

        Optional<ButtonType> result = confirm.showAndWait();

        if (result.isEmpty() || result.get() != ButtonType.OK) {
            return;
        }

        try {

            Scene currentScene = contentArea.getScene();

            Stage stage = (Stage) currentScene.getWindow();

            stage.setMinWidth(900);

            stage.setMinHeight(560);

            SceneManager.setScene(stage, "/fxml/Login.fxml", "ReTech - Login",
                    currentScene.getWidth(), currentScene.getHeight());
            Session.getInstance().clear();

        } catch (IOException e) {

            e.printStackTrace();
        }
    }
}
