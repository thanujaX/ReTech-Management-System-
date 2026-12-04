
package com.retech.dao;

import com.retech.util.DBConnection;
import com.retech.model.SparePart;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class SparePartDAO {

    public List<SparePart> findAll() throws SQLException {

        String sql = "SELECT part_id, part_name, category, compatible_device, " +
                "unit_price, stock_quantity, reorder_level " +
                "FROM spare_parts ORDER BY part_id";

        List<SparePart> parts = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                parts.add(mapResultSet(rs));
            }
        }

        return parts;
    }

    public SparePart findById(int partId) throws SQLException {

        String sql = "SELECT * FROM spare_parts WHERE part_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, partId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        }

        return null;
    }

    public SparePart findByIdForUpdate(Connection con, int partId)
            throws SQLException {

        String sql = "SELECT * FROM spare_parts " +
                "WHERE part_id = ? FOR UPDATE";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, partId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        }

        return null;
    }

    public List<String> findCategories() throws SQLException {

        String sql = "SELECT DISTINCT category FROM spare_parts " +
                "WHERE category IS NOT NULL AND category <> '' " +
                "ORDER BY category";

        List<String> categories = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                categories.add(rs.getString("category"));
            }
        }

        return categories;
    }

    public void insert(SparePart part) throws SQLException {

        String sql = "INSERT INTO spare_parts " +
                "(part_name, category, compatible_device, unit_price, " +
                "stock_quantity, reorder_level) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, part.getPartName());
            ps.setString(2, part.getCategory());
            ps.setString(3, part.getCompatibleDevice());
            ps.setBigDecimal(4, part.getUnitPrice());
            ps.setInt(5, part.getStockQuantity());
            ps.setInt(6, part.getReorderLevel());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {

                if (keys.next()) {
                    part.setPartId(keys.getInt(1));
                }
            }
        }
    }

    public boolean update(SparePart part) throws SQLException {

        String sql = "UPDATE spare_parts SET " +
                "part_name = ?, category = ?, compatible_device = ?, " +
                "unit_price = ?, stock_quantity = ?, reorder_level = ? " +
                "WHERE part_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, part.getPartName());
            ps.setString(2, part.getCategory());
            ps.setString(3, part.getCompatibleDevice());
            ps.setBigDecimal(4, part.getUnitPrice());
            ps.setInt(5, part.getStockQuantity());
            ps.setInt(6, part.getReorderLevel());
            ps.setInt(7, part.getPartId());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int partId) throws SQLException {

        String sql = "DELETE FROM spare_parts WHERE part_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, partId);

            return ps.executeUpdate() > 0;
        }
    }

    public boolean addStock(int partId, int quantity) throws SQLException {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Stock quantity must be greater than zero."
            );
        }

        String sql = "UPDATE spare_parts " +
                "SET stock_quantity = stock_quantity + ? " +
                "WHERE part_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, quantity);
            ps.setInt(2, partId);

            return ps.executeUpdate() > 0;
        }
    }

    public void adjustStock(Connection con, int partId, int quantity)
            throws SQLException {

        String sql = "UPDATE spare_parts " +
                "SET stock_quantity = stock_quantity + ? " +
                "WHERE part_id = ? " +
                "AND stock_quantity + ? >= 0";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, quantity);
            ps.setInt(2, partId);
            ps.setInt(3, quantity);

            int affectedRows = ps.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException(
                        "Stock adjustment failed. Part not found or insufficient stock."
                );
            }
        }
    }

    public boolean hasAllocations(int partId) throws SQLException {

        String sql = "SELECT COUNT(*) FROM parts_allocation " +
                "WHERE part_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, partId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public boolean existsByNameAndDevice(
            String partName,
            String compatibleDevice,
            int excludeId) throws SQLException {

        String sql = "SELECT COUNT(*) FROM spare_parts " +
                "WHERE part_name = ? " +
                "AND COALESCE(compatible_device, '') = ? " +
                "AND part_id <> ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, partName);
            ps.setString(2,
                    compatibleDevice == null ? "" : compatibleDevice);
            ps.setInt(3, excludeId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private SparePart mapResultSet(ResultSet rs) throws SQLException {

        SparePart part = new SparePart();

        part.setPartId(rs.getInt("part_id"));
        part.setPartName(rs.getString("part_name"));
        part.setCategory(rs.getString("category"));
        part.setCompatibleDevice(rs.getString("compatible_device"));
        part.setUnitPrice(rs.getBigDecimal("unit_price"));
        part.setStockQuantity(rs.getInt("stock_quantity"));
        part.setReorderLevel(rs.getInt("reorder_level"));

        return part;
    }
}
