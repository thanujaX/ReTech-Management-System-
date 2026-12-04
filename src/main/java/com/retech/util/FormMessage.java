package com.retech.util;

import javafx.animation.PauseTransition;
import javafx.scene.control.Label;
import javafx.util.Duration;


public class FormMessage {

    private final Label label;

    private final PauseTransition timer = new PauseTransition(Duration.seconds(5));

    public FormMessage(Label label) {

        this.label = label;

        label.visibleProperty().bind(label.textProperty().isNotEmpty());
        label.managedProperty().bind(label.textProperty().isNotEmpty());

        timer.setOnFinished(e -> label.setText(""));
    }

    public void success(String text) {
        show(text, "msg-success");
    }

    public void error(String text) {
        show(text, "msg-error");
    }

    public void clear() {
        timer.stop();
        label.setText("");
    }

    private void show(String text, String styleClass) {

        label.setText(text);

        label.getStyleClass().removeAll("msg-success", "msg-error");

        label.getStyleClass().add(styleClass);

        timer.playFromStart();
    }
}