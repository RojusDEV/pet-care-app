package com.example.workprif243rojusb.model.enums;

public enum ReservationStatus {
    CREATED, CONFIRMED, IN_PROGRESS, COMPLETED, CANCELLED, REJECTED;

    public boolean canChangeTo(ReservationStatus next) {
        return switch (this) {
            case CREATED -> next == CONFIRMED || next == REJECTED || next == CANCELLED;
            case CONFIRMED -> next == IN_PROGRESS || next == CANCELLED;
            case IN_PROGRESS -> next == COMPLETED;
            default -> false;
        };
    }
}