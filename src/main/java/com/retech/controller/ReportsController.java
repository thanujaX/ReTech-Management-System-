package com.retech.controller;

import com.retech.dto.ReportSummaryDTO;
import com.retech.service.ReportService;
import com.retech.util.AlertUtil;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;

import java.sql.SQLException;

public class ReportsController {

    @FXML private Label lblTotalRevenue;
    @FXML private Label lblTodayRevenue;
    @FXML private Label lblPaidInvoices;
    @FXML private Label lblLowStock;
    @FXML private PieChart statusChart;

    private final ReportService reportService = new ReportService();

    @FXML
    public void initialize() {
        loadReport();
    }

    @FXML
    private void handleRefresh() {
        loadReport();
    }

    private void loadReport() {
        try {
            ReportSummaryDTO report = reportService.getSummary();
            lblTotalRevenue.setText(money(report.totalRevenue()));
            lblTodayRevenue.setText(money(report.todayRevenue()));
            lblPaidInvoices.setText(String.valueOf(report.paidInvoices()));
            lblLowStock.setText(String.valueOf(report.lowStockParts()));
            statusChart.getData().clear();
            report.statusCounts().forEach((status, count) -> statusChart.getData().add(new PieChart.Data(status, count)));
        } catch (SQLException e) {
            AlertUtil.showError("Database Error", "Could not load reports.\n\n" + e.getMessage());
        }
    }

    private String money(java.math.BigDecimal value) {
        return String.format("LKR %,.2f", value);
    }
}
