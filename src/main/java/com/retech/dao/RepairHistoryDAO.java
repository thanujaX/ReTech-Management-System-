package com.retech.dao;

import com.retech.dto.RepairHistoryDTO;
import com.retech.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RepairHistoryDAO {

    public List<RepairHistoryDTO> findHistory() throws SQLException {
        String sql = "SELECT r.repair_id, c.full_name, r.device_type, r.brand, r.model, r.technician, "
                + "r.received_date, r.status, i.grand_total, i.invoice_number FROM repairs r "
                + "JOIN customers c ON c.customer_id = r.customer_id "
                + "LEFT JOIN invoices i ON i.repair_id = r.repair_id "
                + "ORDER BY r.repair_id DESC";
        List<RepairHistoryDTO> history = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                String deviceName = (empty(results.getString("brand")) + " "
                        + empty(results.getString("model"))).trim();
                String device = deviceName.isEmpty() ? results.getString("device_type")
                        : results.getString("device_type") + " - " + deviceName;
                history.add(new RepairHistoryDTO(String.format("REP-%04d", results.getInt("repair_id")),
                        results.getString("full_name"), device, results.getString("technician"),
                        results.getDate("received_date").toLocalDate(), results.getString("status"),
                        results.getBigDecimal("grand_total"), results.getString("invoice_number")));
            }
        }

        return history;
    }

    private String empty(String value) {
        return value == null ? "" : value;
    }
}
