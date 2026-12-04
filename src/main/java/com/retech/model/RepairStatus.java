package com.retech.model;

import java.util.List;


public enum RepairStatus {

    RECEIVED("Received"),
    DIAGNOSING("Diagnosing"),
    IN_PROGRESS("In Progress"),
    READY_FOR_COLLECTION("Ready for Collection"),
    COLLECTED("Collected"),
    CANCELLED("Cancelled");

    private final String label;

    RepairStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }


    public List<RepairStatus> getNextStatuses() {

        return switch (this) {
            case RECEIVED -> List.of(DIAGNOSING, IN_PROGRESS, READY_FOR_COLLECTION, CANCELLED);
            case DIAGNOSING -> List.of(IN_PROGRESS, READY_FOR_COLLECTION, CANCELLED);
            case IN_PROGRESS -> List.of(READY_FOR_COLLECTION, CANCELLED);
            case READY_FOR_COLLECTION -> List.of(COLLECTED, CANCELLED);
            case COLLECTED, CANCELLED -> List.of();
        };
    }

    public boolean canTransitionTo(RepairStatus target) {
        return getNextStatuses().contains(target);
    }


    public boolean isFinal() {
        return getNextStatuses().isEmpty();
    }


    public static RepairStatus fromLabel(String label) {

        for (RepairStatus status : values()) {

            if (status.label.equalsIgnoreCase(label)) {
                return status;
            }
        }

        throw new IllegalArgumentException("Unknown repair status: " + label);
    }

    @Override
    public String toString() {
        return label;
    }
}
