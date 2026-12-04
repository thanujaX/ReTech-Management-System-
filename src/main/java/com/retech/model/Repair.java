package com.retech.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Repair {

    private int repairId;
    private int customerId;
    private String deviceType;
    private String brand;
    private String model;
    private String serialNumber;
    private String faultDescription;
    private LocalDate receivedDate;
    private LocalDate estimatedCompletionDate;
    private String technician;
    private BigDecimal estimatedCharge = BigDecimal.ZERO;
    private BigDecimal serviceCharge = BigDecimal.ZERO;
    private String diagnosis;
    private String technicianNotes;
    private RepairStatus status = RepairStatus.RECEIVED;

    public Repair() {}

    public int getRepairId() { return repairId; }
    public void setRepairId(int repairId) { this.repairId = repairId; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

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

    public BigDecimal getEstimatedCharge() { return estimatedCharge; }
    public void setEstimatedCharge(BigDecimal estimatedCharge) { this.estimatedCharge = estimatedCharge; }

    public BigDecimal getServiceCharge() { return serviceCharge; }
    public void setServiceCharge(BigDecimal serviceCharge) { this.serviceCharge = serviceCharge; }

    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }

    public String getTechnicianNotes() { return technicianNotes; }
    public void setTechnicianNotes(String technicianNotes) { this.technicianNotes = technicianNotes; }

    public RepairStatus getStatus() { return status; }
    public void setStatus(RepairStatus status) { this.status = status; }

    public String getDisplayId() {
        return String.format("REP-%04d", repairId);
    }
}