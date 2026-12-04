package com.retech.dto;

import com.retech.model.PaymentMethod;

public class PaymentFormDTO {

    private String serviceCharge;
    private String amountPaid;
    private PaymentMethod paymentMethod;

    public String getServiceCharge() { return serviceCharge; }
    public void setServiceCharge(String serviceCharge) { this.serviceCharge = serviceCharge; }
    public String getAmountPaid() { return amountPaid; }
    public void setAmountPaid(String amountPaid) { this.amountPaid = amountPaid; }
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }
}
