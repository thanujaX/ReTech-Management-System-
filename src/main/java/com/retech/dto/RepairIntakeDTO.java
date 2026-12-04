package com.retech.dto;

import com.retech.model.Customer;

import java.time.LocalDate;


public class RepairIntakeDTO {

    private Customer customer;
    private String deviceType;
    private String brand;
    private String model;
    private String serialNumber;
    private String faultDescription;
    private LocalDate receivedDate;
    private LocalDate estimatedCompletionDate;
    private String technician;
    private String estimatedCharge;

    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }

    public String getDeviceType() { return deviceType; }
    public void setDeviceType(String deviceType) { this.deviceType = deviceType; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public String getSerialNumber() { return serialNumber; }
    public void setSerialNumber(String serialNumber) { this.serialNumber = serialNumber; }

    public String getFaultDescription() { return faultDescription; }
    public void setFaultDescription(String faultDescription) { this.faultDescription = faultDescription; }

    public LocalDate getReceivedDate() { return receivedDate; }
    public void setReceivedDate(LocalDate receivedDate) { this.receivedDate = receivedDate; }

    public LocalDate getEstimatedCompletionDate() { return estimatedCompletionDate; }
    public void setEstimatedCompletionDate(LocalDate date) { this.estimatedCompletionDate = date; }

    public String getTechnician() { return technician; }
    public void setTechnician(String technician) { this.technician = technician; }

    public String getEstimatedCharge() { return estimatedCharge; }
    public void setEstimatedCharge(String estimatedCharge) { this.estimatedCharge = estimatedCharge; }
}