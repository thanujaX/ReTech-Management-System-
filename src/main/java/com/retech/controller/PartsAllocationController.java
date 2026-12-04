package com.retech.controller;

import com.retech.dto.PartsAllocationDTO;
import com.retech.dto.RepairViewDTO;
import com.retech.exception.ValidationException;
import com.retech.model.SparePart;
import com.retech.service.PartsAllocationService;
import com.retech.util.AlertUtil;
import com.retech.util.FormMessage;
import com.retech.util.ValidationUtil;

import javafx.beans.property.SimpleStringProperty;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import javafx.fxml.FXML;

import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class PartsAllocationController {

    @FXML
    private ComboBox<RepairViewDTO> cmbRepair;

    @FXML
    private Label lblRepairCustomer;

    @FXML
    private Label lblRepairDevice;

    @FXML
    private Label lblRepairStatus;

    @FXML
    private ComboBox<SparePart> cmbPart;

    @FXML
    private Label lblAvailableStock;

    @FXML
    private Label lblUnitPrice;

    @FXML
    private Label lblLineTotal;

    @FXML
    private TextField txtQuantity;

    @FXML
    private Label lblMessage;

    @FXML
    private Button btnAllocate;

    @FXML
    private Button btnClear;

    @FXML
    private Label lblAllocationTitle;

    @FXML
    private TableView<PartsAllocationDTO> tblAllocations;

    @FXML
    private TableColumn<PartsAllocationDTO, String> colPartId;

    @FXML
    private TableColumn<PartsAllocationDTO, String> colPartName;

    @FXML
    private TableColumn<PartsAllocationDTO, String> colQuantity;

    @FXML
    private TableColumn<PartsAllocationDTO, String> colUnitPrice;

    @FXML
    private TableColumn<PartsAllocationDTO, String> colLineTotal;

    @FXML
    private Button btnRemove;

    @FXML
    private Label lblTotalCost;


    private static final String DEFAULT_QUANTITY = "1";

    private static final int MAX_QUANTITY = 100_000;

    private final PartsAllocationService allocationService = new PartsAllocationService();

    private final ObservableList<PartsAllocationDTO> allocations = FXCollections.observableArrayList();

    private final Label tablePlaceholder = new Label();

    private FormMessage message;


    @FXML
    public void initialize() {

        message = new FormMessage(lblMessage);

        setupCombos();

        setupTable();

        setupBindings();

        txtQuantity.setText(DEFAULT_QUANTITY);

        loadRepairs();

        loadParts();

        showRepairInfo();

        updatePartInfo();

        refreshAllocations();
    }


    private void setupCombos() {

        cmbRepair.setConverter(new StringConverter<RepairViewDTO>() {

            @Override
            public String toString(RepairViewDTO view) {

                if (view == null) {
                    return "";
                }

                return view.getRepair().getDisplayId() + " - " + view.getCustomerName() + " - "
                        + view.getDeviceName() + " (" + view.getRepair().getStatus().getLabel() + ")";
            }

            @Override
            public RepairViewDTO fromString(String text) {
                return null;
            }
        });

        cmbPart.setConverter(new StringConverter<SparePart>() {

            @Override
            public String toString(SparePart part) {

                if (part == null) {
                    return "";
                }

                return part.getDisplayId() + " - " + part.getPartName() + " (Stock: " + part.getStockQuantity() + ")";
            }

            @Override
            public SparePart fromString(String text) {
                return null;
            }
        });

        cmbRepair.valueProperty().addListener((obs, oldValue, newValue) -> {

            message.clear();

            showRepairInfo();

            refreshAllocations();
        });

        cmbPart.valueProperty().addListener((obs, oldValue, newValue) -> updatePartInfo());

        txtQuantity.textProperty().addListener((obs, oldValue, newValue) -> updatePartInfo());
    }


    private void setupTable() {

        colPartId.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPartCode()));

        colPartName.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPartName()));

        colQuantity.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getQuantity())));

        colUnitPrice.setCellValueFactory(c -> new SimpleStringProperty(money(c.getValue().getUnitPrice())));

        colLineTotal.setCellValueFactory(c -> new SimpleStringProperty(money(c.getValue().getLineTotal())));

        colQuantity.setStyle("-fx-alignment: CENTER-RIGHT;");

        colUnitPrice.setStyle("-fx-alignment: CENTER-RIGHT;");

        colLineTotal.setStyle("-fx-alignment: CENTER-RIGHT;");

        tblAllocations.setItems(allocations);

        tblAllocations.setPlaceholder(tablePlaceholder);
    }


    private void setupBindings() {

        var noRepair = cmbRepair.valueProperty().isNull();

        cmbPart.disableProperty().bind(noRepair);

        txtQuantity.disableProperty().bind(noRepair);

        btnAllocate.disableProperty().bind(noRepair.or(cmbPart.valueProperty().isNull()));

        btnClear.disableProperty().bind(noRepair);

        btnRemove.disableProperty().bind(tblAllocations.getSelectionModel().selectedItemProperty().isNull());
    }


    @FXML
    private void handleAllocate() {

        RepairViewDTO repair = cmbRepair.getValue();

        SparePart part = cmbPart.getValue();

        if (repair == null || part == null) {
            return;
        }

        String quantity = txtQuantity.getText() == null ? "" : txtQuantity.getText().trim();

        try {

            allocationService.allocatePart(repair.getRepair().getRepairId(), part.getPartId(), quantity);

            loadParts();

            selectPart(part.getPartId());

            refreshAllocations();

            txtQuantity.setText(DEFAULT_QUANTITY);

            message.success(quantity + " x " + part.getPartName() + " allocated to "
                    + repair.getRepair().getDisplayId() + ". Stock updated.");

        } catch (ValidationException e) {

            loadParts();

            selectPart(part.getPartId());

            message.error(e.getMessage());

        } catch (SQLException e) {

            showDatabaseError("allocate the part", e);
        }
    }


    @FXML
    private void handleRemove() {

        RepairViewDTO repair = cmbRepair.getValue();

        PartsAllocationDTO selected = tblAllocations.getSelectionModel().getSelectedItem();

        if (repair == null || selected == null) {
            return;
        }

        boolean confirmed = AlertUtil.confirm(
                "Remove Part",
                "Remove " + selected.getQuantity() + " x " + selected.getPartName() + "?",
                "The quantity will be returned to stock.",
                "Yes, remove"
        );

        if (!confirmed) {
            return;
        }

        try {

            allocationService.removeAllocation(repair.getRepair().getRepairId(), selected.getAllocationId());

            SparePart current = cmbPart.getValue();

            loadParts();

            if (current != null) {
                selectPart(current.getPartId());
            }

            refreshAllocations();

            message.success(selected.getPartName() + " removed. Stock restored.");

        } catch (ValidationException e) {

            message.error(e.getMessage());

        } catch (SQLException e) {

            showDatabaseError("remove the part", e);
        }
    }


    @FXML
    private void handleClear() {

        cmbPart.setValue(null);

        txtQuantity.setText(DEFAULT_QUANTITY);

        tblAllocations.getSelectionModel().clearSelection();

        message.clear();
    }


    private void loadRepairs() {

        try {

            cmbRepair.setItems(FXCollections.observableArrayList(allocationService.getActiveRepairs()));

        } catch (SQLException e) {

            showDatabaseError("load the repairs", e);
        }
    }


    private void loadParts() {

        try {

            cmbPart.setValue(null);

            cmbPart.setItems(FXCollections.observableArrayList(allocationService.getAvailableParts()));

        } catch (SQLException e) {

            showDatabaseError("load the spare parts", e);
        }
    }


    private void selectPart(int partId) {

        for (SparePart part : cmbPart.getItems()) {

            if (part.getPartId() == partId) {

                cmbPart.setValue(part);

                return;
            }
        }
    }


    private void refreshAllocations() {

        RepairViewDTO repair = cmbRepair.getValue();

        if (repair == null) {

            allocations.clear();

            lblAllocationTitle.setText("Allocated Parts");

            lblTotalCost.setText(money(BigDecimal.ZERO));

            tablePlaceholder.setText("Select a repair to see its allocated parts.");

            return;
        }

        try {

            List<PartsAllocationDTO> rows = allocationService.getAllocations(repair.getRepair().getRepairId());

            allocations.setAll(rows);

            lblAllocationTitle.setText("Allocated Parts - " + repair.getRepair().getDisplayId());

            lblTotalCost.setText(money(allocationService.calculateTotal(rows)));

            tablePlaceholder.setText("No parts allocated to this repair yet.");

        } catch (SQLException e) {

            showDatabaseError("load the allocated parts", e);
        }
    }


    private void showRepairInfo() {

        RepairViewDTO repair = cmbRepair.getValue();

        if (repair == null) {

            lblRepairCustomer.setText("-");

            lblRepairDevice.setText("-");

            lblRepairStatus.setText("-");

            return;
        }

        lblRepairCustomer.setText(repair.getCustomerName());

        lblRepairDevice.setText(repair.getDeviceFull());

        lblRepairStatus.setText(repair.getRepair().getStatus().getLabel());
    }


    private void updatePartInfo() {

        SparePart part = cmbPart.getValue();

        if (part == null) {

            lblAvailableStock.setText("-");

            lblUnitPrice.setText("-");

            lblLineTotal.setText("-");

            return;
        }

        lblAvailableStock.setText(String.valueOf(part.getStockQuantity()));

        lblUnitPrice.setText(money(part.getUnitPrice()));

        try {

            int quantity = ValidationUtil.parsePositiveInt(txtQuantity.getText(), "Quantity", MAX_QUANTITY);

            lblLineTotal.setText(money(part.getUnitPrice().multiply(BigDecimal.valueOf(quantity))));

        } catch (ValidationException e) {

            lblLineTotal.setText("-");
        }
    }


    private String money(BigDecimal amount) {
        return String.format("LKR %,.2f", amount);
    }


    private void showDatabaseError(String action, SQLException e) {

        e.printStackTrace();

        AlertUtil.showError("Database Error", "Could not " + action + ".\n\n" + e.getMessage());
    }
}