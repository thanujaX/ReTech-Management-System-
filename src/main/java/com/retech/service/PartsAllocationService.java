
package com.retech.service;

import com.retech.dao.PartsAllocationDAO;
import com.retech.dao.RepairDAO;
import com.retech.dao.SparePartDAO;
import com.retech.util.DBConnection;
import com.retech.dto.PartsAllocationDTO;
import com.retech.dto.RepairViewDTO;
import com.retech.exception.ValidationException;
import com.retech.model.PartsAllocation;
import com.retech.model.Repair;
import com.retech.model.SparePart;
import com.retech.util.ValidationUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PartsAllocationService {

    private static final int MAX_QUANTITY = 100_000;

    private final RepairDAO repairDAO = new RepairDAO();
    private final SparePartDAO sparePartDAO = new SparePartDAO();
    private final PartsAllocationDAO allocationDAO = new PartsAllocationDAO();

    public List<RepairViewDTO> getActiveRepairs() throws SQLException {

        List<RepairViewDTO> active = new ArrayList<>();

        for (RepairViewDTO view : repairDAO.findAllWithCustomer()) {

            if (!view.getRepair().getStatus().isFinal()) {
                active.add(view);
            }
        }

        return active;
    }

    public List<SparePart> getAvailableParts() throws SQLException {

        List<SparePart> available = new ArrayList<>();

        for (SparePart part : sparePartDAO.findAll()) {

            if (part.getStockQuantity() > 0) {
                available.add(part);
            }
        }

        return available;
    }

    public List<PartsAllocationDTO> getAllocations(int repairId)
            throws SQLException {

        return allocationDAO.findRowsByRepair(repairId);
    }

    public BigDecimal calculateTotal(List<PartsAllocationDTO> rows) {

        BigDecimal total = BigDecimal.ZERO;

        for (PartsAllocationDTO row : rows) {
            total = total.add(row.getLineTotal());
        }

        return total;
    }

    public void allocatePart(int repairId, int partId, String quantityText)
            throws ValidationException, SQLException {

        int quantity = ValidationUtil.parsePositiveInt(
                quantityText, "Quantity", MAX_QUANTITY
        );

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                checkRepairIsOpen(con, repairId);

                SparePart part = sparePartDAO.findByIdForUpdate(con, partId);

                if (part == null) {
                    throw new ValidationException(
                            "This spare part no longer exists."
                    );
                }

                if (quantity > part.getStockQuantity()) {

                    throw new ValidationException(
                            "Insufficient stock. Available: "
                                    + part.getStockQuantity()
                                    + ", requested: " + quantity + "."
                    );
                }

                PartsAllocation allocation = new PartsAllocation();

                allocation.setRepairId(repairId);
                allocation.setPartId(partId);
                allocation.setQuantity(quantity);
                allocation.setUnitPrice(part.getUnitPrice());

                allocationDAO.insert(con, allocation);

                sparePartDAO.adjustStock(con, partId, -quantity);

                con.commit();

            } catch (ValidationException | SQLException | RuntimeException e) {

                con.rollback();
                throw e;
            }
        }
    }

    public void removeAllocation(int repairId, int allocationId)
            throws ValidationException, SQLException {

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                checkRepairIsOpen(con, repairId);

                PartsAllocation allocation =
                        allocationDAO.findByIdForUpdate(con, allocationId);

                if (allocation == null
                        || allocation.getRepairId() != repairId) {

                    throw new ValidationException(
                            "This allocation no longer exists."
                    );
                }

                sparePartDAO.adjustStock(
                        con,
                        allocation.getPartId(),
                        allocation.getQuantity()
                );

                allocationDAO.delete(con, allocationId);

                con.commit();

            } catch (ValidationException | SQLException | RuntimeException e) {

                con.rollback();
                throw e;
            }
        }
    }

    public void releaseAllAllocations(int repairId)
            throws ValidationException, SQLException {

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                Repair repair = repairDAO.findByIdForUpdate(con, repairId);

                if (repair == null) {
                    throw new ValidationException(
                            "This repair no longer exists."
                    );
                }

                allocationDAO.releaseAllocations(con, repairId);

                con.commit();

            } catch (ValidationException | SQLException | RuntimeException e) {

                con.rollback();
                throw e;
            }
        }
    }

    private void checkRepairIsOpen(Connection con, int repairId)
            throws ValidationException, SQLException {

        Repair repair = repairDAO.findByIdForUpdate(con, repairId);

        if (repair == null) {
            throw new ValidationException(
                    "This repair no longer exists."
            );
        }

        if (repair.getStatus().isFinal()) {

            throw new ValidationException(
                    "Parts cannot be changed on a "
                            + repair.getStatus().getLabel()
                            + " repair."
            );
        }

        if (repairDAO.hasPayment(con, repairId)) {

            throw new ValidationException(
                    "The invoice for this repair is already paid. "
                            + "Parts can no longer be changed."
            );
        }
    }
}
