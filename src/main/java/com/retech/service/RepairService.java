package com.retech.service;

import com.retech.dao.PartsAllocationDAO;
import com.retech.dao.RepairDAO;
import com.retech.util.DBConnection;
import com.retech.dto.RecentRepairDTO;
import com.retech.dto.RepairIntakeDTO;
import com.retech.dto.RepairUpdateDTO;
import com.retech.dto.RepairViewDTO;
import com.retech.exception.ValidationException;
import com.retech.model.Repair;
import com.retech.model.RepairStatus;
import com.retech.util.ValidationUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;


public class RepairService {

    private final RepairDAO repairDAO = new RepairDAO();

    private final PartsAllocationDAO partsAllocationDAO = new PartsAllocationDAO();

    // DEVICE INTAKE


    public Repair registerRepair(RepairIntakeDTO form) throws ValidationException, SQLException {

        // A repair must be linked to a registered customer
        if (form.getCustomer() == null) {
            throw new ValidationException("Please select a customer.");
        }

        String deviceType = ValidationUtil.requireText(form.getDeviceType(), "Device type", 50);

        String brand = ValidationUtil.requireText(form.getBrand(), "Brand", 100);

        String model = ValidationUtil.requireText(form.getModel(), "Model", 100);

        String serial = ValidationUtil.optionalText(form.getSerialNumber(), "Serial number", 100);

        String fault = ValidationUtil.requireText(form.getFaultDescription(), "Reported fault", 1000);

        LocalDate received = ValidationUtil.requireDate(form.getReceivedDate(), "Received date");

        LocalDate estimated = ValidationUtil.requireDate(form.getEstimatedCompletionDate(), "Estimated completion date");

        if (received.isAfter(LocalDate.now())) {
            throw new ValidationException("Received date cannot be in the future.");
        }

        if (estimated.isBefore(received)) {
            throw new ValidationException("Estimated completion date cannot be earlier than the received date.");
        }

        String technician = ValidationUtil.requireText(form.getTechnician(), "Assigned technician", 100);

        Repair repair = new Repair();

        repair.setCustomerId(form.getCustomer().getCustomerId());
        repair.setDeviceType(deviceType);
        repair.setBrand(brand);
        repair.setModel(model);
        repair.setSerialNumber(serial);
        repair.setFaultDescription(fault);
        repair.setReceivedDate(received);
        repair.setEstimatedCompletionDate(estimated);
        repair.setTechnician(technician);
        repair.setEstimatedCharge(ValidationUtil.parseMoney(form.getEstimatedCharge(), "Estimated service charge"));
        repair.setStatus(RepairStatus.RECEIVED);

        repairDAO.insert(repair);

        return repair;
    }

    // REPAIR MANAGEMENT

    public List<RepairViewDTO> getAllRepairs() throws SQLException {
        return repairDAO.findAllWithCustomer();
    }


    public void updateRepair(int repairId, RepairUpdateDTO form) throws ValidationException, SQLException {

        // 1. Checks that need no database
        if (form.getNewStatus() == null) {
            throw new ValidationException("Please select a status.");
        }

        BigDecimal serviceCharge = ValidationUtil.parseMoney(form.getServiceCharge(), "Service charge");

        String diagnosis = ValidationUtil.optionalText(form.getDiagnosis(), "Diagnosis", 2000);

        String notes = ValidationUtil.optionalText(form.getTechnicianNotes(), "Technician notes", 2000);

        RepairStatus newStatus = form.getNewStatus();

        // 2. Transaction
        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                Repair current = repairDAO.findByIdForUpdate(con, repairId);

                if (current == null) {
                    throw new ValidationException("This repair no longer exists.");
                }

                RepairStatus oldStatus = current.getStatus();

                if (oldStatus.isFinal()) {
                    throw new ValidationException("A " + oldStatus.getLabel() + " repair can no longer be modified.");
                }

                boolean paid = repairDAO.hasPayment(con, repairId);

                if (newStatus != oldStatus) {

                    if (!oldStatus.canTransitionTo(newStatus)) {
                        throw new ValidationException("Cannot change the status from \"" + oldStatus.getLabel()
                                + "\" to \"" + newStatus.getLabel() + "\". Allowed: "
                                + oldStatus.getNextStatuses() + ".");
                    }

                    if (newStatus == RepairStatus.COLLECTED && !paid) {
                        throw new ValidationException(
                                "Full payment must be recorded (Invoice & Payment) before the repair can be Collected.");
                    }

                    if (newStatus == RepairStatus.CANCELLED && paid) {
                        throw new ValidationException("A repair with a paid invoice cannot be cancelled.");
                    }
                }

                if (paid && serviceCharge.compareTo(current.getServiceCharge()) != 0) {
                    throw new ValidationException("The service charge cannot be changed after the invoice is paid.");
                }

                Repair changes = new Repair();

                changes.setRepairId(repairId);
                changes.setDiagnosis(diagnosis);
                changes.setServiceCharge(serviceCharge);
                changes.setTechnicianNotes(notes);
                changes.setStatus(newStatus);

                repairDAO.updateDetails(con, changes);

                // Cancelling
                if (newStatus == RepairStatus.CANCELLED && oldStatus != RepairStatus.CANCELLED) {
                    partsAllocationDAO.releaseAllocations(con, repairId);
                }

                con.commit();

            } catch (ValidationException | SQLException | RuntimeException e) {

                con.rollback();

                throw e;
            }
        }
    }

    // OTHER

    public List<RecentRepairDTO> getRecentRepairs(int limit) throws SQLException {
        return repairDAO.findRecent(limit);
    }


    public List<String> getTechnicianNames() throws SQLException {
        return repairDAO.findTechnicianNames();
    }
}
