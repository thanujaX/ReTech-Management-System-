package com.retech.controller;

import com.retech.dto.SparePartFormDTO;
import com.retech.exception.ValidationException;
import com.retech.model.SparePart;
import com.retech.service.SparePartService;
import com.retech.util.AlertUtil;
import com.retech.util.FormMessage;
import com.retech.util.TableUtil;

import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;

import javafx.fxml.FXML;

import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.sql.SQLException;

public class SparePartController {

    @FXML
    private TextField txtPartId;

    @FXML
    private TextField txtPartName;

    @FXML
    private ComboBox<String> cmbCategory;

    @FXML
    private TextField txtDevice;

    @FXML
    private TextField txtPrice;

    @FXML
    private TextField txtStock;

    @FXML
    private TextField txtReorder;

    @FXML
    private TextField txtRestockQty;

    @FXML
    private Label lblMessage;

    @FXML
    private Button btnAdd;

    @FXML
    private Button btnUpdate;

    @FXML
    private Button btnDelete;

    @FXML
    private Button btnClear;

    @FXML
    private Button btnRestock;

    @FXML
    private TextField txtSearch;

    @FXML
    private CheckBox chkLowOnly;

    @FXML
    private Label lblCount;

    @FXML
    private TableView<SparePart> tblParts;

    @FXML
    private TableColumn<SparePart, String> colId;

    @FXML
    private TableColumn<SparePart, String> colName;

    @FXML
    private TableColumn<SparePart, String> colCategory;

    @FXML
    private TableColumn<SparePart, String> colDevice;

    @FXML
    private TableColumn<SparePart, String> colPrice;

    @FXML
    private TableColumn<SparePart, String> colStock;

    @FXML
    private TableColumn<SparePart, String> colReorder;

    @FXML
    private TableColumn<SparePart, String> colStatus;


    private static final String DEFAULT_REORDER_LEVEL = "5";

    private final SparePartService sparePartService = new SparePartService();

    private final ObservableList<SparePart> parts = FXCollections.observableArrayList();

    private FilteredList<SparePart> filteredParts;

    private FormMessage message;


    @FXML
    public void initialize() {

        message = new FormMessage(lblMessage);

        setupTable();

        setupSearch();

        setupButtons();

        txtReorder.setText(DEFAULT_REORDER_LEVEL);

        loadParts();

        loadCategories();
    }


    private void setupTable() {

        colId.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDisplayId()));

        colName.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPartName()));

        colCategory.setCellValueFactory(c -> new SimpleStringProperty(nullToEmpty(c.getValue().getCategory())));

        colDevice.setCellValueFactory(c -> new SimpleStringProperty(nullToEmpty(c.getValue().getCompatibleDevice())));

        colPrice.setCellValueFactory(c -> new SimpleStringProperty(
                String.format("%,.2f", c.getValue().getUnitPrice())));

        colStock.setCellValueFactory(c -> new SimpleStringProperty(
                String.valueOf(c.getValue().getStockQuantity())));

        colReorder.setCellValueFactory(c -> new SimpleStringProperty(
                String.valueOf(c.getValue().getReorderLevel())));

        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStockStatus()));

        colPrice.setStyle("-fx-alignment: CENTER-RIGHT;");

        colStock.setStyle("-fx-alignment: CENTER-RIGHT;");

        colReorder.setStyle("-fx-alignment: CENTER-RIGHT;");

        TableUtil.setupStatusColumn(colStatus);

        tblParts.setRowFactory(table -> new TableRow<SparePart>() {

            @Override
            protected void updateItem(SparePart part, boolean empty) {

                super.updateItem(part, empty);

                getStyleClass().remove("low-stock-row");

                if (!empty && part != null && part.isLowStock()) {
                    getStyleClass().add("low-stock-row");
                }
            }
        });

        tblParts.setPlaceholder(new Label("No spare parts found."));

        tblParts.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, selected) -> {

            if (selected != null) {

                message.clear();

                fillForm(selected);

            } else {

                txtPartId.clear();
            }
        });
    }


    private void setupSearch() {

        filteredParts = new FilteredList<>(parts, p -> true);

        SortedList<SparePart> sortedParts = new SortedList<>(filteredParts);

        sortedParts.comparatorProperty().bind(tblParts.comparatorProperty());

        tblParts.setItems(sortedParts);

        txtSearch.textProperty().addListener((obs, oldValue, newValue) -> applyFilter());

        chkLowOnly.selectedProperty().addListener((obs, oldValue, newValue) -> applyFilter());

        lblCount.textProperty().bind(Bindings.size(filteredParts).asString("%d part(s)"));
    }


    private void setupButtons() {

        var nothingSelected = tblParts.getSelectionModel().selectedItemProperty().isNull();

        btnAdd.disableProperty().bind(nothingSelected.not());

        btnUpdate.disableProperty().bind(nothingSelected);

        btnDelete.disableProperty().bind(nothingSelected);

        btnRestock.disableProperty().bind(nothingSelected);

        txtRestockQty.disableProperty().bind(nothingSelected);
    }


    private void applyFilter() {

        String keyword = txtSearch.getText() == null ? "" : txtSearch.getText().trim().toLowerCase();

        boolean lowOnly = chkLowOnly.isSelected();

        filteredParts.setPredicate(part -> (!lowOnly || part.isLowStock()) && matchesKeyword(part, keyword));
    }


    private boolean matchesKeyword(SparePart part, String keyword) {

        if (keyword.isEmpty()) {
            return true;
        }

        return part.getDisplayId().toLowerCase().contains(keyword)
                || part.getPartName().toLowerCase().contains(keyword)
                || nullToEmpty(part.getCategory()).toLowerCase().contains(keyword)
                || nullToEmpty(part.getCompatibleDevice()).toLowerCase().contains(keyword);
    }


    @FXML
    private void handleAdd() {

        try {

            SparePart saved = sparePartService.addPart(readForm());

            loadParts();

            loadCategories();

            clearForm();

            message.success(saved.getDisplayId() + " added successfully.");

        } catch (ValidationException e) {

            message.error(e.getMessage());

        } catch (SQLException e) {

            showDatabaseError("add the spare part", e);
        }
    }


    @FXML
    private void handleUpdate() {

        SparePart selected = tblParts.getSelectionModel().getSelectedItem();

        if (selected == null) {
            return;
        }

        try {

            int id = selected.getPartId();

            sparePartService.updatePart(id, readForm());

            loadParts();

            loadCategories();

            selectById(id);

            message.success(selected.getDisplayId() + " updated successfully.");

        } catch (ValidationException e) {

            message.error(e.getMessage());

        } catch (SQLException e) {

            showDatabaseError("update the spare part", e);
        }
    }


    @FXML
    private void handleDelete() {

        SparePart selected = tblParts.getSelectionModel().getSelectedItem();

        if (selected == null) {
            return;
        }

        boolean confirmed = AlertUtil.confirm(
                "Delete Spare Part",
                "Delete " + selected.getPartName() + " (" + selected.getDisplayId() + ")?",
                "This action cannot be undone.",
                "Yes, delete"
        );

        if (!confirmed) {
            return;
        }

        try {

            sparePartService.deletePart(selected);

            loadParts();

            loadCategories();

            clearForm();

            message.success(selected.getDisplayId() + " deleted.");

        } catch (ValidationException e) {

            message.error(e.getMessage());

        } catch (SQLException e) {

            showDatabaseError("delete the spare part", e);
        }
    }


    @FXML
    private void handleRestock() {

        SparePart selected = tblParts.getSelectionModel().getSelectedItem();

        if (selected == null) {
            return;
        }

        try {

            int id = selected.getPartId();

            sparePartService.restock(id, txtRestockQty.getText());

            loadParts();

            selectById(id);

            txtRestockQty.clear();

            SparePart updated = tblParts.getSelectionModel().getSelectedItem();

            message.success(selected.getDisplayId() + " restocked. New stock: "
                    + (updated == null ? "-" : updated.getStockQuantity()) + ".");

        } catch (ValidationException e) {

            message.error(e.getMessage());

        } catch (SQLException e) {

            showDatabaseError("restock the spare part", e);
        }
    }


    @FXML
    private void handleClear() {

        clearForm();

        message.clear();

        txtPartName.requestFocus();
    }


    private SparePartFormDTO readForm() {

        SparePartFormDTO form = new SparePartFormDTO();

        form.setPartName(txtPartName.getText());
        form.setCategory(cmbCategory.getEditor().getText());
        form.setCompatibleDevice(txtDevice.getText());
        form.setUnitPrice(txtPrice.getText());
        form.setStockQuantity(txtStock.getText());
        form.setReorderLevel(txtReorder.getText());

        return form;
    }


    private void fillForm(SparePart part) {

        txtPartId.setText(part.getDisplayId());

        txtPartName.setText(part.getPartName());

        cmbCategory.getEditor().setText(nullToEmpty(part.getCategory()));

        txtDevice.setText(nullToEmpty(part.getCompatibleDevice()));

        txtPrice.setText(part.getUnitPrice().toPlainString());

        txtStock.setText(String.valueOf(part.getStockQuantity()));

        txtReorder.setText(String.valueOf(part.getReorderLevel()));

        txtRestockQty.clear();
    }


    private void clearForm() {

        tblParts.getSelectionModel().clearSelection();

        txtPartId.clear();

        txtPartName.clear();

        cmbCategory.getSelectionModel().clearSelection();

        cmbCategory.getEditor().clear();

        txtDevice.clear();

        txtPrice.clear();

        txtStock.clear();

        txtReorder.setText(DEFAULT_REORDER_LEVEL);

        txtRestockQty.clear();
    }


    private void loadParts() {

        try {

            parts.setAll(sparePartService.getAllParts());

        } catch (SQLException e) {

            showDatabaseError("load the spare parts", e);
        }
    }


    private void loadCategories() {

        try {

            String current = cmbCategory.getEditor().getText();

            cmbCategory.setItems(FXCollections.observableArrayList(sparePartService.getCategories()));

            cmbCategory.getEditor().setText(current);

        } catch (SQLException e) {

            e.printStackTrace();
        }
    }


    private void selectById(int partId) {

        for (SparePart part : parts) {

            if (part.getPartId() == partId) {

                tblParts.getSelectionModel().select(part);

                tblParts.scrollTo(part);

                return;
            }
        }
    }


    private void showDatabaseError(String action, SQLException e) {

        e.printStackTrace();

        AlertUtil.showError("Database Error", "Could not " + action + ".\n\n" + e.getMessage());
    }


    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}