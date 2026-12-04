package com.retech.dao;

import com.retech.model.Payment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class PaymentDAO {

    public void insert(Connection con, Payment payment) throws SQLException {
        String sql = "INSERT INTO payments (invoice_id, repair_id, amount_paid, payment_method, change_amount) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, payment.getInvoiceId());
            ps.setInt(2, payment.getRepairId());
            ps.setBigDecimal(3, payment.getAmountPaid());
            ps.setString(4, payment.getPaymentMethod().name());
            ps.setBigDecimal(5, payment.getChangeAmount());
            ps.executeUpdate();
        }
    }
}
