package com.retech.dto;

import com.retech.model.RepairStatus;


public class RepairUpdateDTO {

    private RepairStatus newStatus;
    private String diagnosis;
    private String serviceCharge;      // still text, because the user typed it
    private String technicianNotes;

    public RepairStatus getNewStatus() { return newStatus; }
    public void setNewStatus(RepairStatus newStatus) { this.newStatus = newStatus; }

    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }

    public String getServiceCharge() { return serviceCharge; }
    public void setServiceCharge(String serviceCharge) { this.serviceCharge = serviceCharge; }

    public String getTechnicianNotes() { return technicianNotes; }
    public void setTechnicianNotes(String technicianNotes) { this.technicianNotes = technicianNotes; }
}