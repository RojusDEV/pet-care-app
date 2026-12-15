package com.example.workprif243rojusb.model;

import com.example.workprif243rojusb.model.enums.*;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class TimeOff {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "provider_id")
    private User provider;
    @Enumerated(EnumType.STRING)
    private TimeOffType type;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String reason;

    @Override
    public String toString() {
        DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        String text = type + " " + startTime.format(format) + " - " + endTime.format(format);
        return reason == null || reason.isBlank() ? text : text + " (" + reason + ")";
    }
}
