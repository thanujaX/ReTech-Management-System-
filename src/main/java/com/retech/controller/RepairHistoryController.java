package com.retech.controller;

import com.retech.dto.RepairHistoryDTO;
import com.retech.service.RepairHistoryService;
import com.retech.util.AlertUtil;
import com.retech.util.TableUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;

public class RepairHistoryController {

    @FXML private TextField txtSearch;
    @FXML private Label lblCount;
    @FXML private TableView<RepairHistoryDTO> tblHistory;
    @FXML private TableColumn<RepairHistoryDTO, String> colRepairId;
    @FXML private TableColumn<RepairHistoryDTO, String> colCustomer;
    @FXML private TableColumn<RepairHistoryDTO, String> colDevice;
    @FXML private TableColumn<RepairHistoryDTO, String> colTechnician;
    @FXML private TableColumn<RepairHistoryDTO, String> colReceived;
    @FXML private TableColumn<RepairHistoryDTO, String> colStatus;
    @FXML private TableColumn<RepairHistoryDTO, String> colInvoice;
    @FXML private TableColumn<RepairHistoryDTO, String> colTotal;

    private final RepairHistoryService repairHistoryService = new RepairHistoryService();

    @FXML
    public void initialize() {
        colRepairId.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().repairId()));
        colCustomer.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().customerName()));
        colDevice.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().device()));
        colTechnician.setCellValueFactory(cell -> new SimpleStringProperty(dash(cell.getValue().technician())));
        colReceived.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().receivedDate().format(DateTimeFormatter.ofPattern("dd MMM yyyy"))));
        colStatus.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().status()));
        colInvoice.setCellValueFactory(cell -> new SimpleStringProperty(dash(cell.getValue().invoiceNumber())));
        colTotal.setCellValueFactory(cell -> new SimpleStringProperty(money(cell.getValue().invoiceTotal())));
        TableUtil.setupStatusColumn(colStatus);
        loadHistory();
    }

    private void loadHistory() {
        try {
            FilteredList<RepairHistoryDTO> filtered = new FilteredList<>(FXCollections.observableArrayList(repairHistoryService.getHistory()), item -> true);
            txtSearch.textProperty().addListener((obs, oldValue, value) -> filtered.setPredicate(item -> matches(item, value)));
            SortedList<RepairHistoryDTO> sorted = new SortedList<>(filtered);
            sorted.comparatorProperty().bind(tblHistory.comparatorProperty());
            tblHistory.setItems(sorted);
            lblCount.textProperty().bind(Bindings.size(filtered).asString("%d record(s)"));
        } catch (SQLException e) {
            AlertUtil.showError("Database Error", "Could not load repair history.\n\n" + e.getMessage());
        }
    }

    private boolean matches(RepairHistoryDTO item, String value) {
        String term = value == null ? "" : value.trim().toLowerCase();
        return term.isEmpty() || item.repairId().toLowerCase().contains(term) || item.customerName().toLowerCase().contains(term)
                || item.device().toLowerCase().contains(term) || item.status().toLowerCase().contains(term);
    }

    private String dash(String value) { return value == null || value.isBlank() ? "-" : value; }
    private String money(BigDecimal value) { return value == null ? "-" : String.format("LKR %,.2f", value); }
}
