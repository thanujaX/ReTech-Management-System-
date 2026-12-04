package com.retech.controller;

import com.retech.dto.RecentRepairDTO;
import com.retech.dto.RepairIntakeDTO;
import com.retech.exception.ValidationException;
import com.retech.model.Customer;
import com.retech.model.Repair;
import com.retech.service.CustomerService;
import com.retech.service.RepairService;
import com.retech.util.AlertUtil;
import com.retech.util.FormMessage;
import com.retech.util.TableUtil;

import javafx.beans.property.SimpleStringProperty;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import javafx.fxml.FXML;

import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class RepairRegistrationController {


    // FORM

    @FXML
    private TextField txtRepairId;

    @FXML
    private ComboBox<Customer> cmbCustomer;

    @FXML
    private ComboBox<String> cmbDeviceType;

    @FXML
    private TextField txtBrand;

    @FXML
    private TextField txtModel;

    @FXML
    private TextField txtSerial;

    @FXML
    private TextArea txtFault;

    @FXML
    private DatePicker dpReceived;

    @FXML
    private DatePicker dpEstimated;

    @FXML
    private ComboBox<String> cmbTechnician;

    @FXML
    private TextField txtCharge;

    @FXML
    private Label lblMessage;


    // RECENT REPAIRS TABLE

    @FXML
    private TableView<RecentRepairDTO> tblRecent;

    @FXML
    private TableColumn<RecentRepairDTO, String> colId;

    @FXML
    private TableColumn<RecentRepairDTO, String> colCustomer;

    @FXML
    private TableColumn<RecentRepairDTO, String> colDevice;

    @FXML
    private TableColumn<RecentRepairDTO, String> colStatus;

    @FXML
    private TableColumn<RecentRepairDTO, String> colReceived;


    private static final String[] DEVICE_TYPES = {
            "Smartphone", "Laptop", "Tablet", "Desktop PC",
            "Television", "Printer", "Game Console", "Other"
    };

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy");

    private final CustomerService customerService = new CustomerService();

    private final RepairService repairService = new RepairService();

    private final ObservableList<RecentRepairDTO> recentRepairs = FXCollections.observableArrayList();

    private FormMessage message;


    // INITIALIZE

    @FXML
    public void initialize() {

        message = new FormMessage(lblMessage);

        cmbDeviceType.setItems(FXCollections.observableArrayList(DEVICE_TYPES));

        setupDatePickers();

        setupTable();

        resetDates();

        loadCustomers();

        loadTechnicians();

        loadRecentRepairs();
    }


    private void setupDatePickers() {

        dpReceived.getEditor().setEditable(false);

        dpEstimated.getEditor().setEditable(false);


        dpReceived.setDayCellFactory(picker -> new DateCell() {

            @Override
            public void updateItem(LocalDate date, boolean empty) {

                super.updateItem(date, empty);

                setDisable(empty || date.isAfter(LocalDate.now()));
            }
        });


        dpEstimated.setDayCellFactory(picker -> new DateCell() {

            @Override
            public void updateItem(LocalDate date, boolean empty) {

                super.updateItem(date, empty);

                LocalDate received = dpReceived.getValue();

                setDisable(empty || (received != null && date.isBefore(received)));
            }
        });


        dpReceived.valueProperty().addListener((obs, oldValue, received) -> {

            LocalDate estimated = dpEstimated.getValue();

            if (received != null && estimated != null && estimated.isBefore(received)) {
                dpEstimated.setValue(null);
            }
        });
    }


    private void setupTable() {

        colId.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRepairId()));

        colCustomer.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCustomerName()));

        colDevice.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDevice()));

        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus()));

        colReceived.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getReceivedDate().format(DATE_FORMAT)));

        TableUtil.setupStatusColumn(colStatus);

        tblRecent.setItems(recentRepairs);

        tblRecent.setPlaceholder(new Label("No repairs registered yet."));
    }


    // BUTTON ACTIONS

    @FXML
    private void handleRegister() {

        try {

            Repair saved = repairService.registerRepair(readForm());

            Customer customer = cmbCustomer.getValue();

            clearForm();

            loadTechnicians();

            loadRecentRepairs();

            message.success(saved.getDisplayId() + " registered for " + customer.getFullName()
                    + " (status: Received).");

        } catch (ValidationException e) {

            message.error(e.getMessage());

        } catch (SQLException e) {

            e.printStackTrace();

            AlertUtil.showError("Database Error",
                    "Could not register the repair.\n\n" + e.getMessage());
        }
    }


    @FXML
    private void handleClear() {

        clearForm();

        message.clear();
    }


    // HELPERS

    private RepairIntakeDTO readForm() {

        RepairIntakeDTO form = new RepairIntakeDTO();

        form.setCustomer(cmbCustomer.getValue());
        form.setDeviceType(cmbDeviceType.getValue());
        form.setBrand(txtBrand.getText());
        form.setModel(txtModel.getText());
        form.setSerialNumber(txtSerial.getText());
        form.setFaultDescription(txtFault.getText());
        form.setReceivedDate(dpReceived.getValue());
        form.setEstimatedCompletionDate(dpEstimated.getValue());


        form.setTechnician(cmbTechnician.getEditor().getText());

        form.setEstimatedCharge(txtCharge.getText());

        return form;
    }


    private void clearForm() {

        txtRepairId.clear();

        cmbCustomer.getSelectionModel().clearSelection();

        cmbDeviceType.getSelectionModel().clearSelection();

        txtBrand.clear();

        txtModel.clear();

        txtSerial.clear();

        txtFault.clear();

        cmbTechnician.getSelectionModel().clearSelection();

        cmbTechnician.getEditor().clear();

        txtCharge.clear();

        resetDates();
    }


    private void resetDates() {

        dpReceived.setValue(LocalDate.now());

        dpEstimated.setValue(null);
    }


    private void loadCustomers() {

        try {

            cmbCustomer.setItems(FXCollections.observableArrayList(customerService.getAllCustomers()));

            if (cmbCustomer.getItems().isEmpty()) {
                message.error("No customers yet. Add a customer first (Customers page).");
            }

        } catch (SQLException e) {

            e.printStackTrace();

            AlertUtil.showError("Database Error", "Could not load customers.\n\n" + e.getMessage());
        }
    }


    private void loadTechnicians() {

        try {

            // Keep what the user already typed in the box
            String current = cmbTechnician.getEditor().getText();

            cmbTechnician.setItems(FXCollections.observableArrayList(repairService.getTechnicianNames()));

            cmbTechnician.getEditor().setText(current);

        } catch (SQLException e) {

            e.printStackTrace();
        }
    }


    private void loadRecentRepairs() {

        try {

            recentRepairs.setAll(repairService.getRecentRepairs(10));

        } catch (SQLException e) {

            e.printStackTrace();

            AlertUtil.showError("Database Error", "Could not load repairs.\n\n" + e.getMessage());
        }
    }
}