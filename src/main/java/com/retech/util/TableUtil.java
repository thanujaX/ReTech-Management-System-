package com.retech.util;

import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;

public final class TableUtil {

    private TableUtil() {}

    public static <T> void setupStatusColumn(TableColumn<T, String> column) {

        column.setCellFactory(col -> new TableCell<T, String>() {

            @Override
            protected void updateItem(String status, boolean empty) {

                super.updateItem(status, empty);

                getStyleClass().removeIf(style -> style.startsWith("status-"));

                if (empty || status == null) {

                    setText(null);

                    return;
                }

                setText(status);

                getStyleClass().add("status-" + status.toLowerCase().replace(' ', '-'));
            }
        });
    }
}