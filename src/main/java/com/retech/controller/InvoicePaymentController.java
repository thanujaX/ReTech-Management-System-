package com.retech.controller;

import com.retech.dto.InvoiceReceiptDTO;
import com.retech.dto.PartsAllocationDTO;
import com.retech.dto.PaymentFormDTO;
import com.retech.dto.RepairViewDTO;
import com.retech.exception.ValidationException;
import com.retech.model.PaymentMethod;
import com.retech.service.InvoicePaymentService;
import com.retech.util.AlertUtil;
import com.retech.util.FormMessage;
import com.retech.util.ValidationUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.print.PrinterJob;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class InvoicePaymentController {

    @FXML private ComboBox<RepairViewDTO> cmbRepair;
    @FXML private Label lblCustomer;
    @FXML private Label lblDevice;
    @FXML private Label lblRepairId;
    @FXML private Label lblServiceLabel;
    @FXML private TextField txtServiceCharge;
    @FXML private TextField txtAmountPaid;
    @FXML private ComboBox<PaymentMethod> cmbPaymentMethod;
    @FXML private Label lblPartsTotal;
    @FXML private Label lblGrandTotal;
    @FXML private Label lblChange;
    @FXML private Label lblMessage;
    @FXML private Label lblInvoiceId;
    @FXML private TableView<PartsAllocationDTO> tblParts;
    @FXML private TableColumn<PartsAllocationDTO, String> colPart;
    @FXML private TableColumn<PartsAllocationDTO, String> colQuantity;
    @FXML private TableColumn<PartsAllocationDTO, String> colUnitPrice;
    @FXML private TableColumn<PartsAllocationDTO, String> colLineTotal;
    @FXML private TextArea txtInvoicePreview;
    @FXML private Button btnSavePayment;
    @FXML private Button btnPrint;

    private final InvoicePaymentService invoicePaymentService = new InvoicePaymentService();
    private final ObservableList<PartsAllocationDTO> parts = FXCollections.observableArrayList();
    private FormMessage message;
    private BigDecimal partsTotal = BigDecimal.ZERO.setScale(2);
    private BigDecimal grandTotal = BigDecimal.ZERO.setScale(2);
    private InvoiceReceiptDTO savedReceipt;
    private List<PartsAllocationDTO> savedParts = List.of();

    @FXML
    public void initialize() {
        message = new FormMessage(lblMessage);
        setupRepairCombo();
        setupTable();
        cmbPaymentMethod.setItems(FXCollections.observableArrayList(PaymentMethod.values()));
        cmbPaymentMethod.valueProperty().addListener((obs, oldValue, newValue) -> updateChange());
        txtAmountPaid.textProperty().addListener((obs, oldValue, newValue) -> updateChange());
        txtServiceCharge.textProperty().addListener((obs, oldValue, newValue) -> updateTotals());
        cmbRepair.valueProperty().addListener((obs, oldValue, newValue) -> showRepair(newValue));
        btnPrint.setDisable(true);
        loadRepairs();
        clearDetails();
    }

    private void setupRepairCombo() {
        cmbRepair.setConverter(new StringConverter<>() {
            @Override
            public String toString(RepairViewDTO view) {
                return view == null ? "" : view.getRepair().getDisplayId() + " - " + view.getCustomerName()
                        + " - " + view.getDeviceName() + " (" + view.getRepair().getStatus().getLabel() + ")";
            }

            @Override
            public RepairViewDTO fromString(String text) {
                return null;
            }
        });
    }

    private void setupTable() {
        colPart.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getPartName()));
        colQuantity.setCellValueFactory(cell -> new SimpleStringProperty(String.valueOf(cell.getValue().getQuantity())));
        colUnitPrice.setCellValueFactory(cell -> new SimpleStringProperty(money(cell.getValue().getUnitPrice())));
        colLineTotal.setCellValueFactory(cell -> new SimpleStringProperty(money(cell.getValue().getLineTotal())));
        colQuantity.setStyle("-fx-alignment: CENTER-RIGHT;");
        colUnitPrice.setStyle("-fx-alignment: CENTER-RIGHT;");
        colLineTotal.setStyle("-fx-alignment: CENTER-RIGHT;");
        tblParts.setItems(parts);
    }

    private void loadRepairs() {
        try {
            cmbRepair.setItems(FXCollections.observableArrayList(invoicePaymentService.getSelectableRepairs()));
        } catch (SQLException e) {
            showDatabaseError("load repairs ready for collection", e);
        }
    }

    private void showRepair(RepairViewDTO view) {
        savedReceipt = null;
        savedParts = List.of();
        btnPrint.setDisable(true);
        txtInvoicePreview.clear();
        lblInvoiceId.setText("-");
        message.clear();

        if (view == null) {
            clearDetails();
            return;
        }

        boolean readyForCollection = view.getRepair().getStatus() == com.retech.model.RepairStatus.READY_FOR_COLLECTION;
        btnSavePayment.setDisable(!readyForCollection);
        if (!readyForCollection) {
            message.error("This repair must be updated to Ready for Collection before payment can be saved.");
        }

        try {
            List<PartsAllocationDTO> rows = invoicePaymentService.getParts(view.getRepair().getRepairId());
            parts.setAll(rows);
            partsTotal = invoicePaymentService.calculatePartsTotal(rows).setScale(2, RoundingMode.HALF_UP);
            BigDecimal serviceCharge = valueOrZero(view.getRepair().getServiceCharge());
            boolean chargeAlreadySet = serviceCharge.compareTo(BigDecimal.ZERO) > 0;
            txtServiceCharge.setText(chargeAlreadySet ? serviceCharge.setScale(2, RoundingMode.HALF_UP).toPlainString() : "");
            txtServiceCharge.setDisable(chargeAlreadySet);
            lblServiceLabel.setText(chargeAlreadySet ? "Service Charge" : "Service Charge *");
            lblCustomer.setText(view.getCustomerName());
            lblDevice.setText(view.getDeviceFull());
            lblRepairId.setText(view.getRepair().getDisplayId());
            updateTotals();
        } catch (SQLException e) {
            showDatabaseError("load invoice details", e);
        }
    }

    private void clearDetails() {
        parts.clear();
        partsTotal = BigDecimal.ZERO.setScale(2);
        grandTotal = BigDecimal.ZERO.setScale(2);
        lblCustomer.setText("-");
        lblDevice.setText("-");
        lblRepairId.setText("-");
        lblServiceLabel.setText("Service Charge *");
        txtServiceCharge.clear();
        txtServiceCharge.setDisable(true);
        txtAmountPaid.clear();
        cmbPaymentMethod.setValue(null);
        btnSavePayment.setDisable(true);
        lblPartsTotal.setText(money(BigDecimal.ZERO));
        lblGrandTotal.setText(money(BigDecimal.ZERO));
        lblChange.setText("-");
    }

    @FXML
    private void handleRecalculate() {
        updateTotals();
    }

    private void updateTotals() {
        BigDecimal serviceCharge = parseMoneyOrZero(txtServiceCharge.getText());
        grandTotal = partsTotal.add(serviceCharge).setScale(2, RoundingMode.HALF_UP);
        lblPartsTotal.setText(money(partsTotal));
        lblGrandTotal.setText(money(grandTotal));
        updateChange();
    }

    private void updateChange() {
        if (cmbPaymentMethod.getValue() != PaymentMethod.CASH) {
            lblChange.setText(cmbPaymentMethod.getValue() == null ? "-" : money(BigDecimal.ZERO));
            return;
        }
        BigDecimal paid = parseMoneyOrZero(txtAmountPaid.getText());
        lblChange.setText(paid.compareTo(grandTotal) >= 0 ? money(paid.subtract(grandTotal)) : "-");
    }

    @FXML
    private void handleSavePayment() {
        RepairViewDTO view = cmbRepair.getValue();
        if (view == null) {
            message.error("Please select a repair.");
            return;
        }

        PaymentFormDTO form = new PaymentFormDTO();
        form.setServiceCharge(txtServiceCharge.getText());
        form.setAmountPaid(txtAmountPaid.getText());
        form.setPaymentMethod(cmbPaymentMethod.getValue());

        try {
            InvoiceReceiptDTO receipt = invoicePaymentService.createInvoiceAndPayment(view.getRepair().getRepairId(), form);
            List<PartsAllocationDTO> receiptParts = List.copyOf(parts);
            cmbRepair.getItems().remove(view);
            cmbRepair.setValue(null);
            savedReceipt = receipt;
            savedParts = receiptParts;
            lblInvoiceId.setText(receipt.getInvoiceNumber());
            txtInvoicePreview.setText(buildInvoiceText(receipt));
            btnPrint.setDisable(false);
            message.success("Invoice " + receipt.getInvoiceNumber() + " and payment saved successfully.");
        } catch (ValidationException e) {
            message.error(e.getMessage());
        } catch (SQLException e) {
            showDatabaseError("save the invoice and payment", e);
        }
    }

    @FXML
    private void handlePrint() {
        if (savedReceipt == null) {
            return;
        }
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job == null || !job.showPrintDialog(btnPrint.getScene().getWindow())) {
            return;
        }
        Text invoice = new Text(buildInvoiceText(savedReceipt));
        invoice.setFont(Font.font("Monospaced", 10));
        if (job.printPage(invoice)) {
            job.endJob();
        }
    }

    private String buildInvoiceText(InvoiceReceiptDTO receipt) {
        StringBuilder text = new StringBuilder();
        text.append("RETECH REPAIR MANAGEMENT SYSTEM\n");
        text.append("INVOICE: ").append(receipt.getInvoiceNumber()).append("\n");
        text.append("Date: ").append(receipt.getIssuedAt().format(DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm"))).append("\n\n");
        text.append("Repair: ").append(receipt.getRepairDisplayId()).append("\n");
        text.append("Customer: ").append(receipt.getCustomerName()).append("\n");
        text.append("Phone: ").append(blankToDash(receipt.getCustomerPhone())).append("\n");
        text.append("Device: ").append(receipt.getDevice()).append("\n");
        text.append("Serial: ").append(blankToDash(receipt.getSerialNumber())).append("\n\n");
        for (PartsAllocationDTO part : savedParts) {
            text.append(part.getPartName()).append(" x ").append(part.getQuantity())
                    .append(" @ ").append(money(part.getUnitPrice()))
                    .append(" = ").append(money(part.getLineTotal())).append("\n");
        }
        if (!savedParts.isEmpty()) {
            text.append("\n");
        }
        text.append("Parts Total: ").append(money(receipt.getPartsTotal())).append("\n");
        text.append("Service Charge: ").append(money(receipt.getServiceCharge())).append("\n");
        text.append("GRAND TOTAL: ").append(money(receipt.getGrandTotal())).append("\n\n");
        text.append("Paid by: ").append(receipt.getPaymentMethod()).append("\n");
        text.append("Amount Paid: ").append(money(receipt.getAmountPaid())).append("\n");
        text.append("Change: ").append(money(receipt.getChangeAmount())).append("\n\n");
        text.append("Payment received in full. Thank you.");
        return text.toString();
    }

    private BigDecimal parseMoneyOrZero(String text) {
        try {
            return ValidationUtil.parseMoney(text, "Amount");
        } catch (ValidationException e) {
            return BigDecimal.ZERO.setScale(2);
        }
    }

    private BigDecimal valueOrZero(BigDecimal amount) {
        return amount == null ? BigDecimal.ZERO : amount;
    }

    private String blankToDash(String text) {
        return text == null || text.isBlank() ? "-" : text;
    }

    private String money(BigDecimal amount) {
        return String.format("LKR %,.2f", valueOrZero(amount));
    }

    private void showDatabaseError(String action, SQLException e) {
        e.printStackTrace();
        AlertUtil.showError("Database Error", "Could not " + action + ".\n\n" + e.getMessage());
    }
}
