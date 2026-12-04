package com.retech.dto;

import java.time.LocalDate;


public class RecentRepairDTO {

    private final String repairId;
    private final String customerName;
    private final String device;
    private final String status;
    private final LocalDate receivedDate;

    public RecentRepairDTO(String repairId, String customerName, String device,
                           String status, LocalDate receivedDate) {
        this.repairId = repairId;
        this.customerName = customerName;
        this.device = device;
        this.status = status;
        this.receivedDate = receivedDate;
    }

    public String getRepairId() { return repairId; }
    public String getCustomerName() { return customerName; }
    public String getDevice() { return device; }
    public String getStatus() { return status; }
    public LocalDate getReceivedDate() { return receivedDate; }
}