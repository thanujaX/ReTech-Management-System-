package com.retech.dto;

import com.retech.model.PaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class InvoiceReceiptDTO {

    private final String invoiceNumber;
    private final LocalDateTime issuedAt;
    private final String repairDisplayId;
    private final String customerName;
    private final String customerPhone;
    private final String device;
    private final String serialNumber;
    private final BigDecimal serviceCharge;
    private final BigDecimal partsTotal;
    private final BigDecimal grandTotal;
    private final BigDecimal amountPaid;
    private final PaymentMethod paymentMethod;
    private final BigDecimal changeAmount;

    public InvoiceReceiptDTO(String invoiceNumber, LocalDateTime issuedAt, String repairDisplayId,
                             String customerName, String customerPhone, String device, String serialNumber,
                             BigDecimal serviceCharge, BigDecimal partsTotal, BigDecimal grandTotal,
                             BigDecimal amountPaid, PaymentMethod paymentMethod, BigDecimal changeAmount) {
        this.invoiceNumber = invoiceNumber;
        this.issuedAt = issuedAt;
        this.repairDisplayId = repairDisplayId;
        this.customerName = customerName;
        this.customerPhone = customerPhone;
        this.device = device;
        this.serialNumber = serialNumber;
        this.serviceCharge = serviceCharge;
        this.partsTotal = partsTotal;
        this.grandTotal = grandTotal;
        this.amountPaid = amountPaid;
        this.paymentMethod = paymentMethod;
        this.changeAmount = changeAmount;
    }

    public String getInvoiceNumber() { return invoiceNumber; }
    public LocalDateTime getIssuedAt() { return issuedAt; }
    public String getRepairDisplayId() { return repairDisplayId; }
    public String getCustomerName() { return customerName; }
    public String getCustomerPhone() { return customerPhone; }
    public String getDevice() { return device; }
    public String getSerialNumber() { return serialNumber; }
    public BigDecimal getServiceCharge() { return serviceCharge; }
    public BigDecimal getPartsTotal() { return partsTotal; }
    public BigDecimal getGrandTotal() { return grandTotal; }
    public BigDecimal getAmountPaid() { return amountPaid; }
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public BigDecimal getChangeAmount() { return changeAmount; }
}
