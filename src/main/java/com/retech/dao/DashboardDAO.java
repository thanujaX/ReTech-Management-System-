package com.retech.dao;

import com.retech.dto.DashboardDataDTO;
import com.retech.model.RepairStatus;
import com.retech.util.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

public class DashboardDAO {

    public DashboardDataDTO getDashboardData() throws SQLException {
        int totalCustomers;
        int lowStockParts;
        BigDecimal todayRevenue;
        Map<String, Integer> statusCounts = new LinkedHashMap<>();

        for (RepairStatus status : RepairStatus.values()) {
            statusCounts.put(status.getLabel(), 0);
        }

        try (Connection connection = DBConnection.getConnection()) {
            totalCustomers = count(connection, "SELECT COUNT(*) FROM customers");
            lowStockParts = count(connection,
                    "SELECT COUNT(*) FROM spare_parts WHERE stock_quantity <= reorder_level");
            todayRevenue = money(connection,
                    "SELECT COALESCE(SUM(grand_total), 0) FROM invoices WHERE DATE(created_at) = CURDATE()");

            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT status, COUNT(*) FROM repairs GROUP BY status");
                 ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    statusCounts.put(results.getString(1), results.getInt(2));
                }
            }
        }

        return new DashboardDataDTO(totalCustomers, lowStockParts, todayRevenue, statusCounts);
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
