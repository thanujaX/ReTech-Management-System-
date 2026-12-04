package com.retech.dao;

import com.retech.dto.ReportSummaryDTO;
import com.retech.model.RepairStatus;
import com.retech.util.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

public class ReportDAO {

    public ReportSummaryDTO getSummary() throws SQLException {
        Map<String, Integer> statuses = new LinkedHashMap<>();

        for (RepairStatus status : RepairStatus.values()) {
            statuses.put(status.getLabel(), 0);
        }

        try (Connection connection = DBConnection.getConnection()) {
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT status, COUNT(*) FROM repairs GROUP BY status");
                 ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    statuses.put(results.getString(1), results.getInt(2));
                }
            }

            return new ReportSummaryDTO(
                    money(connection, "SELECT COALESCE(SUM(grand_total), 0) FROM invoices"),
                    money(connection, "SELECT COALESCE(SUM(grand_total), 0) FROM invoices WHERE DATE(created_at) = CURDATE()"),
                    count(connection, "SELECT COUNT(*) FROM payments"),
                    count(connection, "SELECT COUNT(*) FROM spare_parts WHERE stock_quantity <= reorder_level"),
                    statuses
            );
        }
    }

    private int count(Connection connection, String sql) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            return results.next() ? results.getInt(1) : 0;
        }
    }

    private BigDecimal money(Connection connection, String sql) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            return results.next() ? results.getBigDecimal(1) : BigDecimal.ZERO;
        }
    }
}
