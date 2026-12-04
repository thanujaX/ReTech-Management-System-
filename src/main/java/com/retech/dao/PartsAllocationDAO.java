
package com.retech.dao;

import com.retech.util.DBConnection;
import com.retech.dto.PartsAllocationDTO;
import com.retech.model.PartsAllocation;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PartsAllocationDAO {

    public void insert(Connection con, PartsAllocation allocation)
            throws SQLException {

        String sql = "INSERT INTO parts_allocation " +
                "(repair_id, part_id, quantity, unit_price) " +
                "VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, allocation.getRepairId());
            ps.setInt(2, allocation.getPartId());
            ps.setInt(3, allocation.getQuantity());
            ps.setBigDecimal(4, allocation.getUnitPrice());

            ps.executeUpdate();
        }
    }

    public PartsAllocation findByIdForUpdate(
            Connection con, int allocationId) throws SQLException {

        String sql = "SELECT allocation_id, repair_id, part_id, " +
                "quantity, unit_price " +
                "FROM parts_allocation " +
                "WHERE allocation_id = ? FOR UPDATE";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, allocationId);

            try (var rs = ps.executeQuery()) {

                if (rs.next()) {

                    PartsAllocation allocation = new PartsAllocation();

                    allocation.setAllocationId(
                            rs.getInt("allocation_id"));

                    allocation.setRepairId(
                            rs.getInt("repair_id"));

                    allocation.setPartId(
                            rs.getInt("part_id"));

                    allocation.setQuantity(
                            rs.getInt("quantity"));

                    allocation.setUnitPrice(
                            rs.getBigDecimal("unit_price"));

                    return allocation;
                }
            }
        }

        return null;
    }

    public List<PartsAllocationDTO> findRowsByRepair(int repairId)
            throws SQLException {

        try (Connection con = DBConnection.getConnection()) {
            return findRowsByRepair(con, repairId);
        }
    }

    public List<PartsAllocationDTO> findRowsByRepair(Connection con, int repairId)
            throws SQLException {

        String sql = "SELECT pa.allocation_id, pa.repair_id, pa.part_id, " +
                "sp.part_name, pa.quantity, pa.unit_price " +
                "FROM parts_allocation pa " +
                "JOIN spare_parts sp ON pa.part_id = sp.part_id " +
                "WHERE pa.repair_id = ? " +
                "ORDER BY pa.allocation_id";

        List<PartsAllocationDTO> allocations = new ArrayList<>();

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, repairId);

            try (var rs = ps.executeQuery()) {

                while (rs.next()) {

                    PartsAllocationDTO dto = new PartsAllocationDTO(
                            rs.getInt("allocation_id"),
                            rs.getInt("repair_id"),
                            rs.getInt("part_id"),
                            rs.getString("part_name"),
                            rs.getInt("quantity"),
                            rs.getBigDecimal("unit_price")
                    );

                    allocations.add(dto);
                }
            }
        }

        return allocations;
    }

    public void delete(Connection con, int allocationId)
            throws SQLException {

        String sql = "DELETE FROM parts_allocation " +
                "WHERE allocation_id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, allocationId);

            ps.executeUpdate();
        }
    }

    public void releaseAllocations(Connection con, int repairId)
            throws SQLException {

        String restoreStock = "UPDATE spare_parts sp " +
                "JOIN (" +
                "SELECT part_id, SUM(quantity) AS qty " +
                "FROM parts_allocation " +
                "WHERE repair_id = ? " +
                "GROUP BY part_id" +
                ") a ON a.part_id = sp.part_id " +
                "SET sp.stock_quantity = sp.stock_quantity + a.qty";

        String deleteRows = "DELETE FROM parts_allocation " +
                "WHERE repair_id = ?";

        try (PreparedStatement ps = con.prepareStatement(restoreStock)) {

            ps.setInt(1, repairId);
            ps.executeUpdate();
        }

        try (PreparedStatement ps = con.prepareStatement(deleteRows)) {

            ps.setInt(1, repairId);
            ps.executeUpdate();
        }
    }
}
