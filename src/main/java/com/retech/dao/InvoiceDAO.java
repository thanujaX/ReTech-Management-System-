package com.retech.dao;

import com.retech.dto.InvoiceReceiptDTO;
import com.retech.model.Invoice;
import com.retech.model.PaymentMethod;
import com.retech.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;

public class InvoiceDAO {

    public boolean existsForRepair(Connection con, int repairId) throws SQLException {
        String sql = "SELECT 1 FROM invoices WHERE repair_id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, repairId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void insert(Connection con, Invoice invoice) throws SQLException {
        String sql = "INSERT INTO invoices (invoice_number, repair_id, service_charge, parts_total, grand_total) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, invoice.getInvoiceNumber());
            ps.setInt(2, invoice.getRepairId());
            ps.setBigDecimal(3, invoice.getServiceCharge());
            ps.setBigDecimal(4, invoice.getPartsTotal());
            ps.setBigDecimal(5, invoice.getGrandTotal());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    invoice.setInvoiceId(keys.getInt(1));
                }
            }
        }
    }

    public InvoiceReceiptDTO findReceiptByRepairId(int repairId) throws SQLException {
        String sql = "SELECT i.invoice_number, i.created_at, r.repair_id, c.full_name, c.phone, "
                + "r.device_type, r.brand, r.model, r.serial_number, i.service_charge, i.parts_total, "
                + "i.grand_total, p.amount_paid, p.payment_method, p.change_amount "
                + "FROM invoices i JOIN payments p ON p.invoice_id = i.invoice_id "
                + "JOIN repairs r ON r.repair_id = i.repair_id "
                + "JOIN customers c ON c.customer_id = r.customer_id WHERE i.repair_id = ?";

        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, repairId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }

                String device = joinDevice(rs.getString("device_type"), rs.getString("brand"), rs.getString("model"));
                Timestamp createdAt = rs.getTimestamp("created_at");
                LocalDateTime issuedAt = createdAt == null ? null : createdAt.toLocalDateTime();

                return new InvoiceReceiptDTO(
                        rs.getString("invoice_number"), issuedAt,
                        String.format("REP-%04d", rs.getInt("repair_id")),
                        rs.getString("full_name"), rs.getString("phone"), device, rs.getString("serial_number"),
                        rs.getBigDecimal("service_charge"), rs.getBigDecimal("parts_total"), rs.getBigDecimal("grand_total"),
                        rs.getBigDecimal("amount_paid"), PaymentMethod.valueOf(rs.getString("payment_method")),
                        rs.getBigDecimal("change_amount")
                );
            }
        }
    }

    private String joinDevice(String type, String brand, String model) {
        String name = ((brand == null ? "" : brand) + " " + (model == null ? "" : model)).trim();
        return name.isEmpty() ? type : type + " - " + name;
    }
}
