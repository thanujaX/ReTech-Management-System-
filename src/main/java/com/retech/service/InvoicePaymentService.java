package com.retech.service;

import com.retech.dao.InvoiceDAO;
import com.retech.dao.PartsAllocationDAO;
import com.retech.dao.PaymentDAO;
import com.retech.dao.RepairDAO;
import com.retech.util.DBConnection;
import com.retech.dto.InvoiceReceiptDTO;
import com.retech.dto.PartsAllocationDTO;
import com.retech.dto.PaymentFormDTO;
import com.retech.dto.RepairViewDTO;
import com.retech.exception.ValidationException;
import com.retech.model.Invoice;
import com.retech.model.Payment;
import com.retech.model.PaymentMethod;
import com.retech.model.Repair;
import com.retech.model.RepairStatus;
import com.retech.util.ValidationUtil;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class InvoicePaymentService {

    private final RepairDAO repairDAO = new RepairDAO();
    private final PartsAllocationDAO allocationDAO = new PartsAllocationDAO();
    private final InvoiceDAO invoiceDAO = new InvoiceDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();

    public List<RepairViewDTO> getSelectableRepairs() throws SQLException {
        List<RepairViewDTO> repairs = new ArrayList<>();
        for (RepairViewDTO repair : repairDAO.findAllWithCustomer()) {
            if (!repair.getRepair().getStatus().isFinal()
                    && !repairDAO.hasPayment(repair.getRepair().getRepairId())) {
                repairs.add(repair);
            }
        }
        return repairs;
    }

    public List<PartsAllocationDTO> getParts(int repairId) throws SQLException {
        return allocationDAO.findRowsByRepair(repairId);
    }

    public BigDecimal calculatePartsTotal(List<PartsAllocationDTO> parts) {
        return parts.stream().map(PartsAllocationDTO::getLineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public InvoiceReceiptDTO createInvoiceAndPayment(int repairId, PaymentFormDTO form)
            throws ValidationException, SQLException {
        if (form.getPaymentMethod() == null) {
            throw new ValidationException("Please select a payment method.");
        }

        BigDecimal amountPaid = ValidationUtil.parseMoney(form.getAmountPaid(), "Amount paid");

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);

            try {
                Repair repair = repairDAO.findByIdForUpdate(con, repairId);

                if (repair == null) {
                    throw new ValidationException("This repair no longer exists.");
                }
                if (repair.getStatus() != RepairStatus.READY_FOR_COLLECTION) {
                    throw new ValidationException("Only repairs marked Ready for Collection can be paid.");
                }
                if (repairDAO.hasPayment(con, repairId) || invoiceDAO.existsForRepair(con, repairId)) {
                    throw new ValidationException("An invoice and payment already exist for this repair.");
                }

                BigDecimal serviceCharge = repair.getServiceCharge();
                if (serviceCharge == null || serviceCharge.compareTo(BigDecimal.ZERO) == 0) {
                    serviceCharge = ValidationUtil.parseMoney(form.getServiceCharge(), "Service charge");
                    repairDAO.updateServiceCharge(con, repairId, serviceCharge);
                }

                List<PartsAllocationDTO> parts = allocationDAO.findRowsByRepair(con, repairId);
                BigDecimal partsTotal = calculatePartsTotal(parts).setScale(2, RoundingMode.HALF_UP);
                BigDecimal grandTotal = serviceCharge.add(partsTotal).setScale(2, RoundingMode.HALF_UP);

                if (amountPaid.compareTo(grandTotal) < 0) {
                    throw new ValidationException("Amount paid must cover the full invoice total of LKR " + grandTotal.toPlainString() + ".");
                }
                if (form.getPaymentMethod() == PaymentMethod.CARD && amountPaid.compareTo(grandTotal) != 0) {
                    throw new ValidationException("Card payments must match the invoice total exactly.");
                }

                BigDecimal change = form.getPaymentMethod() == PaymentMethod.CASH
                        ? amountPaid.subtract(grandTotal).setScale(2, RoundingMode.HALF_UP)
                        : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

                Invoice invoice = new Invoice();
                invoice.setInvoiceNumber(newInvoiceNumber());
                invoice.setRepairId(repairId);
                invoice.setServiceCharge(serviceCharge);
                invoice.setPartsTotal(partsTotal);
                invoice.setGrandTotal(grandTotal);
                invoiceDAO.insert(con, invoice);

                Payment payment = new Payment();
                payment.setInvoiceId(invoice.getInvoiceId());
                payment.setRepairId(repairId);
                payment.setAmountPaid(amountPaid);
                payment.setPaymentMethod(form.getPaymentMethod());
                payment.setChangeAmount(change);
                paymentDAO.insert(con, payment);

                con.commit();
                return invoiceDAO.findReceiptByRepairId(repairId);
            } catch (ValidationException | SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    public InvoiceReceiptDTO getReceipt(int repairId) throws SQLException {
        return invoiceDAO.findReceiptByRepairId(repairId);
    }

    private String newInvoiceNumber() {
        return "INV-" + LocalDate.now().toString().replace("-", "") + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
