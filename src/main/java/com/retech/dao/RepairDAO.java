package com.retech.dao;

import com.retech.util.DBConnection;
import com.retech.dto.RecentRepairDTO;
import com.retech.dto.RepairViewDTO;
import com.retech.model.Repair;
import com.retech.model.RepairStatus;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;


public class RepairDAO {

    // INSERT

    public void insert(Repair repair) throws SQLException {

        String sql = "INSERT INTO repairs (customer_id, device_type, brand, model, serial_number, "
                + "fault_description, received_date, estimated_completion_date, technician, "
                + "estimated_charge, service_charge, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, repair.getCustomerId());
            ps.setString(2, repair.getDeviceType());
            ps.setString(3, repair.getBrand());
            ps.setString(4, repair.getModel());
            ps.setString(5, repair.getSerialNumber());
            ps.setString(6, repair.getFaultDescription());
            ps.setDate(7, Date.valueOf(repair.getReceivedDate()));
            ps.setDate(8, Date.valueOf(repair.getEstimatedCompletionDate()));
            ps.setString(9, repair.getTechnician());
            ps.setBigDecimal(10, repair.getEstimatedCharge());
            ps.setBigDecimal(11, repair.getServiceCharge());
            ps.setString(12, repair.getStatus().getLabel());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {

                if (keys.next()) {
                    repair.setRepairId(keys.getInt(1));
                }
            }
        }
    }


    // READ

    public List<RepairViewDTO> findAllWithCustomer() throws SQLException {

        String sql = "SELECT r.repair_id, r.customer_id, c.full_name, r.device_type, r.brand, r.model, "
                + "r.serial_number, r.fault_description, r.received_date, r.estimated_completion_date, "
                + "r.technician, r.estimated_charge, r.service_charge, r.diagnosis, "
                + "r.technician_notes, r.status "
                + "FROM repairs r JOIN customers c ON c.customer_id = r.customer_id "
                + "ORDER BY r.repair_id DESC";

        List<RepairViewDTO> repairs = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                repairs.add(new RepairViewDTO(mapRepair(rs), rs.getString("full_name")));
            }
        }

        return repairs;
    }


    public List<RecentRepairDTO> findRecent(int limit) throws SQLException {

        String sql = "SELECT r.repair_id, c.full_name, r.device_type, r.brand, r.model, "
                + "r.status, r.received_date "
                + "FROM repairs r JOIN customers c ON c.customer_id = r.customer_id "
                + "ORDER BY r.repair_id DESC LIMIT ?";

        List<RecentRepairDTO> repairs = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, limit);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    String device = (nullToEmpty(rs.getString("brand")) + " "
                            + nullToEmpty(rs.getString("model"))).trim();

                    if (device.isEmpty()) {
                        device = rs.getString("device_type");
                    }

                    repairs.add(new RecentRepairDTO(
                            String.format("REP-%04d", rs.getInt("repair_id")),
                            rs.getString("full_name"),
                            device,
                            rs.getString("status"),
                            rs.getDate("received_date").toLocalDate()
                    ));
                }
            }
        }

        return repairs;
    }


    public List<String> findTechnicianNames() throws SQLException {

        String sql = "SELECT DISTINCT technician FROM repairs "
                + "WHERE technician IS NOT NULL AND technician <> '' ORDER BY technician";

        List<String> names = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                names.add(rs.getString(1));
            }
        }

        return names;
    }


    // TRANSACTION METHODS

    public Repair findByIdForUpdate(Connection con, int repairId) throws SQLException {

        String sql = "SELECT repair_id, status, service_charge FROM repairs WHERE repair_id = ? FOR UPDATE";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, repairId);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    return null;
                }

                Repair repair = new Repair();

                repair.setRepairId(rs.getInt("repair_id"));
                repair.setStatus(RepairStatus.fromLabel(rs.getString("status")));
                repair.setServiceCharge(rs.getBigDecimal("service_charge"));

                return repair;
            }
        }
    }

    public boolean hasPayment(Connection con, int repairId) throws SQLException {

        String sql = "SELECT COUNT(*) FROM payments WHERE repair_id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, repairId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public boolean hasPayment(int repairId) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            return hasPayment(con, repairId);
        }
    }

    public void updateServiceCharge(Connection con, int repairId, java.math.BigDecimal serviceCharge) throws SQLException {

        String sql = "UPDATE repairs SET service_charge = ? WHERE repair_id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBigDecimal(1, serviceCharge);
            ps.setInt(2, repairId);
            ps.executeUpdate();
        }
    }

    public void updateDetails(Connection con, Repair repair) throws SQLException {

        String sql = "UPDATE repairs SET diagnosis = ?, service_charge = ?, "
                + "technician_notes = ?, status = ? WHERE repair_id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, repair.getDiagnosis());
            ps.setBigDecimal(2, repair.getServiceCharge());
            ps.setString(3, repair.getTechnicianNotes());
            ps.setString(4, repair.getStatus().getLabel());
            ps.setInt(5, repair.getRepairId());

            ps.executeUpdate();
        }
    }

    // HELPERS

    private Repair mapRepair(ResultSet rs) throws SQLException {

        Repair repair = new Repair();

        repair.setRepairId(rs.getInt("repair_id"));
        repair.setCustomerId(rs.getInt("customer_id"));
        repair.setDeviceType(rs.getString("device_type"));
        repair.setBrand(rs.getString("brand"));
        repair.setModel(rs.getString("model"));
        repair.setSerialNumber(rs.getString("serial_number"));
        repair.setFaultDescription(rs.getString("fault_description"));
        repair.setReceivedDate(rs.getDate("received_date").toLocalDate());

        Date estimated = rs.getDate("estimated_completion_date");

        repair.setEstimatedCompletionDate(estimated == null ? null : estimated.toLocalDate());

        repair.setTechnician(rs.getString("technician"));
        repair.setEstimatedCharge(rs.getBigDecimal("estimated_charge"));
        repair.setServiceCharge(rs.getBigDecimal("service_charge"));
        repair.setDiagnosis(rs.getString("diagnosis"));
        repair.setTechnicianNotes(rs.getString("technician_notes"));
        repair.setStatus(RepairStatus.fromLabel(rs.getString("status")));

        return repair;
    }


    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
