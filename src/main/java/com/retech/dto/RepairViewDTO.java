package com.retech.dto;

import com.retech.model.Repair;


public class RepairViewDTO {

    private final Repair repair;
    private final String customerName;

    public RepairViewDTO(Repair repair, String customerName) {
        this.repair = repair;
        this.customerName = customerName;
    }

    public Repair getRepair() { return repair; }

    public String getCustomerName() { return customerName; }


    public String getDeviceName() {

        String name = (nullToEmpty(repair.getBrand()) + " " + nullToEmpty(repair.getModel())).trim();

        return name.isEmpty() ? repair.getDeviceType() : name;
    }


    public String getDeviceFull() {
        return repair.getDeviceType() + " - " + getDeviceName();
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}