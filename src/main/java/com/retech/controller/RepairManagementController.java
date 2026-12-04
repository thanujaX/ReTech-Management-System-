package com.retech.controller;

import com.retech.dto.RepairUpdateDTO;
import com.retech.dto.RepairViewDTO;
import com.retech.exception.ValidationException;
import com.retech.model.Repair;
import com.retech.model.RepairStatus;
import com.retech.service.RepairService;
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
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import javafx.scene.layout.VBox;

import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class RepairManagementController {

    // SEARCH + TABLE

    @FXML
    private TextField txtSearch;

    @FXML
    private ComboBox<String> cmbStatusFilter;

    @FXML
    private Label lblCount;

    @FXML
    private TableView<RepairViewDTO> tblRepairs;

    @FXML
    private TableColumn<RepairViewDTO, String> colId;

    @FXML
    private TableColumn<RepairViewDTO, String> colCustomer;

    @FXML
    private TableColumn<RepairViewDTO, String> colDevice;

    @FXML
    private TableColumn<RepairViewDTO, String> colTechnician;

    @FXML
    private TableColumn<RepairViewDTO, String> colReceived;

    @FXML
    private TableColumn<RepairViewDTO, String> colEstimated;

    @FXML
    private TableColumn<RepairViewDTO, String> colStatus;


    // DETAILS

    @FXML
    private Label lblHint;

    @FXML
    private VBox detailsBox;

    @FXML
    private Label lblDetailId;

    @FXML
    private Label lblDetailCustomer;

    @FXML
    private Label lblDetailDevice;

    @FXML
    private Label lblDetailSerial;

    @FXML
    private Label lblDetailTechnician;

    @FXML
    private Label lblDetailReceived;

    @FXML
    private Label lblDetailEstimated;

    @FXML
    private Label lblDetailEstCharge;

    @FXML
    private Label lblDetailFault;

    // UPDATE FORM

    @FXML
    private ComboBox<RepairStatus> cmbStatus;

    @FXML
    private TextArea txtDiagnosis;

    @FXML
    private TextField txtServiceCharge;

    @FXML
    private TextArea txtNotes;

    @FXML
    private Label lblLocked;

    @FXML
    private Label lblMessage;

    @FXML
    private Button btnSave;


    private static final String ALL_STATUSES = "All Statuses";

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy");

    private final RepairService repairService = new RepairService();

    private final ObservableList<RepairViewDTO> repairs = FXCollections.observableArrayList();

    private FilteredList<RepairViewDTO> filteredRepairs;

    private FormMessage message;


    // INITIALIZE

    @FXML
    public void initialize() {

        message = new FormMessage(lblMessage);

        lblLocked.visibleProperty().bind(lblLocked.textProperty().isNotEmpty());
        lblLocked.managedProperty().bind(lblLocked.textProperty().isNotEmpty());

        setupTable();

        setupSearchAndFilter();

        setupSelection();

        loadRepairs();
    }


    private void setupTable() {

        colId.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRepair().getDisplayId()));

        colCustomer.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCustomerName()));

        colDevice.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDeviceName()));

        colTechnician.setCellValueFactory(c -> new SimpleStringProperty(
                nullToDash(c.getValue().getRepair().getTechnician())));

        colReceived.setCellValueFactory(c -> new SimpleStringProperty(
                formatDate(c.getValue().getRepair().getReceivedDate())));

        colEstimated.setCellValueFactory(c -> new SimpleStringProperty(
                formatDate(c.getValue().getRepair().getEstimatedCompletionDate())));

        colStatus.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getRepair().getStatus().getLabel()));

        TableUtil.setupStatusColumn(colStatus);

        tblRepairs.setPlaceholder(new Label("No repairs found."));
    }


    private void setupSearchAndFilter() {
        List<String> options = new ArrayList<>();
        options.add(ALL_STATUSES);
        for (RepairStatus status : RepairStatus.values()) {
            options.add(status.getLabel());
        }

        cmbStatusFilter.setItems(FXCollections.observableArrayList(options));

        cmbStatusFilter.setValue(ALL_STATUSES);

        filteredRepairs = new FilteredList<>(repairs, r -> true);

        SortedList<RepairViewDTO> sortedRepairs = new SortedList<>(filteredRepairs);

        sortedRepairs.comparatorProperty().bind(tblRepairs.comparatorProperty());

        tblRepairs.setItems(sortedRepairs);

        txtSearch.textProperty().addListener((obs, oldValue, newValue) -> applyFilter());

        cmbStatusFilter.valueProperty().addListener((obs, oldValue, newValue) -> applyFilter());

        lblCount.textProperty().bind(Bindings.size(filteredRepairs).asString("%d repair(s)"));
    }


    private void setupSelection() {

        var nothingSelected = tblRepairs.getSelectionModel().selectedItemProperty().isNull();

        detailsBox.visibleProperty().bind(nothingSelected.not());
        detailsBox.managedProperty().bind(nothingSelected.not());

        lblHint.visibleProperty().bind(nothingSelected);
        lblHint.managedProperty().bind(nothingSelected);

        tblRepairs.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, selected) -> {

            message.clear();

            if (selected != null) {
                showDetails(selected);
            }
        });
    }


    // Search by repair ID
    private void applyFilter() {

        String keyword = txtSearch.getText() == null ? "" : txtSearch.getText().trim().toLowerCase();

        String status = cmbStatusFilter.getValue();

        filteredRepairs.setPredicate(view -> matchesStatus(view, status) && matchesKeyword(view, keyword));
    }


    private boolean matchesStatus(RepairViewDTO view, String status) {

        return status == null
                || status.equals(ALL_STATUSES)
                || view.getRepair().getStatus().getLabel().equals(status);
    }


    private boolean matchesKeyword(RepairViewDTO view, String keyword) {

        if (keyword.isEmpty()) {
            return true;
        }

        Repair repair = view.getRepair();

        return repair.getDisplayId().toLowerCase().contains(keyword)
                || view.getCustomerName().toLowerCase().contains(keyword)
                || view.getDeviceFull().toLowerCase().contains(keyword);
    }


    // SHOW SELECTED REPAIR

    private void showDetails(RepairViewDTO view) {

        Repair repair = view.getRepair();

        lblDetailId.setText(repair.getDisplayId());

        lblDetailCustomer.setText(view.getCustomerName());

        lblDetailDevice.setText(view.getDeviceFull());

        lblDetailSerial.setText(nullToDash(repair.getSerialNumber()));

        lblDetailTechnician.setText(nullToDash(repair.getTechnician()));

        lblDetailReceived.setText(formatDate(repair.getReceivedDate()));

        lblDetailEstimated.setText(formatDate(repair.getEstimatedCompletionDate()));

        lblDetailEstCharge.setText(String.format("LKR %,.2f", repair.getEstimatedCharge()));

        lblDetailFault.setText(nullToDash(repair.getFaultDescription()));


        RepairStatus current = repair.getStatus();

        List<RepairStatus> options = new ArrayList<>();

        options.add(current);

        options.addAll(current.getNextStatuses());

        cmbStatus.setItems(FXCollections.observableArrayList(options));

        cmbStatus.setValue(current);

        txtDiagnosis.setText(repair.getDiagnosis() == null ? "" : repair.getDiagnosis());

        txtServiceCharge.setText(repair.getServiceCharge().setScale(2, RoundingMode.HALF_UP).toPlainString());

        txtNotes.setText(repair.getTechnicianNotes() == null ? "" : repair.getTechnicianNotes());


        boolean locked = current.isFinal();

        cmbStatus.setDisable(locked);

        txtDiagnosis.setDisable(locked);

        txtServiceCharge.setDisable(locked);

        txtNotes.setDisable(locked);

        btnSave.setDisable(locked);

        lblLocked.setText(locked ? "This repair is " + current.getLabel() + " and can no longer be modified." : "");
    }


    // BUTTON ACTIONS

    @FXML
    private void handleSave() {

        RepairViewDTO selected = tblRepairs.getSelectionModel().getSelectedItem();

        if (selected == null) {
            return;
        }

        Repair repair = selected.getRepair();

        RepairStatus newStatus = cmbStatus.getValue();


        if (newStatus == RepairStatus.CANCELLED && repair.getStatus() != RepairStatus.CANCELLED) {

            boolean confirmed = AlertUtil.confirm(
                    "Cancel Repair",
                    "Cancel " + repair.getDisplayId() + "?",
                    "Any spare parts allocated to this repair will be returned to stock. "
                            + "This action cannot be undone.",
                    "Yes, cancel repair"
            );

            if (!confirmed) {
                return;
            }
        }

        RepairUpdateDTO form = new RepairUpdateDTO();

        form.setNewStatus(newStatus);
        form.setDiagnosis(txtDiagnosis.getText());
        form.setServiceCharge(txtServiceCharge.getText());
        form.setTechnicianNotes(txtNotes.getText());

        try {

            int id = repair.getRepairId();

            RepairStatus oldStatus = repair.getStatus();

            repairService.updateRepair(id, form);

            loadRepairs();

            selectById(id);


            String text = repair.getDisplayId() + " updated successfully.";

            if (newStatus != oldStatus) {
                text += " Status: " + newStatus.getLabel() + ".";
            }

            if (newStatus == RepairStatus.CANCELLED) {
                text += " Allocated parts (if any) were returned to stock.";
            }

            message.success(text);

        } catch (ValidationException e) {

            message.error(e.getMessage());

        } catch (SQLException e) {

            e.printStackTrace();

            AlertUtil.showError("Database Error",
                    "Could not update the repair.\n\n" + e.getMessage());
        }
    }


    @FXML
    private void handleClear() {

        tblRepairs.getSelectionModel().clearSelection();

        message.clear();
    }


    // HELPERS

    private void loadRepairs() {

        try {

            repairs.setAll(repairService.getAllRepairs());

        } catch (SQLException e) {

            e.printStackTrace();

            AlertUtil.showError("Database Error", "Could not load repairs.\n\n" + e.getMessage());
        }
    }


    private void selectById(int repairId) {

        for (RepairViewDTO view : repairs) {

            if (view.getRepair().getRepairId() == repairId) {

                tblRepairs.getSelectionModel().select(view);

                tblRepairs.scrollTo(view);

                return;
            }
        }
    }


    private String formatDate(LocalDate date) {
        return date == null ? "-" : date.format(DATE_FORMAT);
    }


    private String nullToDash(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }
}