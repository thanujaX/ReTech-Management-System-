package com.retech.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;

import java.net.URL;
import java.util.Optional;


public final class AlertUtil {

    private AlertUtil() {}

    public static void showInfo(String title, String message) {
        build(Alert.AlertType.INFORMATION, title, null, message).showAndWait();
    }

    public static void showError(String title, String message) {
        build(Alert.AlertType.ERROR, title, null, message).showAndWait();
    }

    public static boolean confirm(String title, String header, String message, String confirmText) {

        Alert alert = build(Alert.AlertType.CONFIRMATION, title, header, message);

        ButtonType confirmButton = new ButtonType(confirmText, ButtonBar.ButtonData.OK_DONE);

        alert.getButtonTypes().setAll(confirmButton, ButtonType.CANCEL);

        Optional<ButtonType> result = alert.showAndWait();

        return result.isPresent() && result.get() == confirmButton;
    }

    private static Alert build(Alert.AlertType type, String title, String header, String message) {

        Alert alert = new Alert(type);

        alert.setTitle(title);

        alert.setHeaderText(header);

        alert.setContentText(message);

        URL css = AlertUtil.class.getResource("/css/style.css");

        if (css != null) {
            alert.getDialogPane().getStylesheets().add(css.toExternalForm());
        }

        return alert;
    }
}