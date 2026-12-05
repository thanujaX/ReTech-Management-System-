package com.retech;

import javafx.application.Application;
import javafx.stage.Stage;
import com.retech.util.SceneManager;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        SceneManager.setScene(stage, "/fxml/Login.fxml", "ReTech - Repair Management System", 1200, 690);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
