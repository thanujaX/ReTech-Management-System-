package com.retech.controller;

import com.retech.dto.DashboardStats;
import com.retech.dto.RecentRepairDTO;
import com.retech.service.DashboardService;
import com.retech.util.TableUtil;

import javafx.beans.property.SimpleStringProperty;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import javafx.fxml.FXML;

import javafx.geometry.Pos;

import javafx.scene.chart.PieChart;

import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;

import javafx.scene.transform.Rotate;

import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.Map;


public class DashboardHomeController {

    // STAT CARDS

    @FXML
    private Label lblTotalCustomers;

    @FXML
    private Label lblActiveRepairs;

    @FXML
    private Label lblReadyForCollection;

    @FXML
    private Label lblLowStock;

    @FXML
    private Label lblTodayRevenue;


    // RECENT REPAIRS TABLE

    @FXML
    private TableView<RecentRepairDTO> tblRecentRepairs;

    @FXML
    private TableColumn<RecentRepairDTO, String> colRepairId;

    @FXML
    private TableColumn<RecentRepairDTO, String> colCustomer;

    @FXML
    private TableColumn<RecentRepairDTO, String> colDevice;

    @FXML
    private TableColumn<RecentRepairDTO, String> colStatus;

    @FXML
    private TableColumn<RecentRepairDTO, String> colDate;

    // CHART

    @FXML
    private PieChart statusChart;

    @FXML
    private PieChart statusChartBase;

    @FXML
    private FlowPane legendBox;


    private final DashboardService dashboardService = new DashboardService();

    private final ObservableList<RecentRepairDTO> recentRepairs = FXCollections.observableArrayList();

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy");


    private static final double TILT_ANGLE = 55;

    private static final double THICKNESS = 18;

    // INITIALIZE

    @FXML
    public void initialize() {

        setupTable();

        apply3DLook();

        loadData();
    }


    private void setupTable() {

        colRepairId.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRepairId()));

        colCustomer.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCustomerName()));

        colDevice.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDevice()));

        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus()));

        colDate.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getReceivedDate().format(DATE_FORMAT)));

        TableUtil.setupStatusColumn(colStatus);

        tblRecentRepairs.setItems(recentRepairs);

        tblRecentRepairs.setPlaceholder(new Label("No repair requests yet."));
    }

    // 3D LOOK

    private void apply3DLook() {

        for (PieChart chart : new PieChart[]{statusChartBase, statusChart}) {

            chart.setRotationAxis(Rotate.X_AXIS);

            chart.setRotate(TILT_ANGLE);
        }
        statusChartBase.setTranslateY(THICKNESS);
    }


    // LOAD DATA

    private void loadData() {

        try {

            DashboardStats stats = dashboardService.getStats();

            lblTotalCustomers.setText(String.valueOf(stats.getTotalCustomers()));

            lblActiveRepairs.setText(String.valueOf(stats.getActiveRepairs()));

            lblReadyForCollection.setText(String.valueOf(stats.getReadyForCollection()));

            lblLowStock.setText(String.valueOf(stats.getLowStockParts()));

            lblTodayRevenue.setText(String.format("LKR %,.2f", stats.getTodayRevenue()));

            recentRepairs.setAll(stats.getRecentRepairs());

            loadChart(stats.getStatusCounts());

        } catch (SQLException e) {

            e.printStackTrace();

            Alert alert = new Alert(Alert.AlertType.ERROR);

            alert.setTitle("Error");

            alert.setHeaderText("Dashboard Error");

            alert.setContentText("Could not load dashboard data: " + e.getMessage());

            alert.showAndWait();
        }
    }


    private void loadChart(Map<String, Integer> statusCounts) {

        ObservableList<PieChart.Data> faceData = FXCollections.observableArrayList();

        ObservableList<PieChart.Data> baseData = FXCollections.observableArrayList();

        legendBox.getChildren().clear();

        String[] statuses = DashboardService.STATUSES;

        for (int i = 0; i < statuses.length; i++) {

            int count = statusCounts.getOrDefault(statuses[i], 0);

            faceData.add(new PieChart.Data(statuses[i], count));

            baseData.add(new PieChart.Data(statuses[i], count));

            legendBox.getChildren().add(createLegendItem(i, statuses[i] + " (" + count + ")"));
        }

        statusChart.setData(faceData);

        statusChartBase.setData(baseData);
    }

    private HBox createLegendItem(int colourIndex, String text) {

        Region dot = new Region();

        dot.setMinSize(10, 10);

        dot.setPrefSize(10, 10);

        dot.setMaxSize(10, 10);

        dot.getStyleClass().addAll("legend-dot", "dot-" + colourIndex);

        Label label = new Label(text);

        label.getStyleClass().add("legend-text");

        HBox item = new HBox(6, dot, label);

        item.setAlignment(Pos.CENTER_LEFT);

        return item;
    }
}