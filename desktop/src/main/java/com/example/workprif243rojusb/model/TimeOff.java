package com.example.workprif243rojusb.model;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.time.LocalDateTime;

public class TimeOff {
    private int id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "provider_id")
    private User provider;
    @Enumerated(EnumType.STRING)
    private TimeOffType type;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String reason;
}
