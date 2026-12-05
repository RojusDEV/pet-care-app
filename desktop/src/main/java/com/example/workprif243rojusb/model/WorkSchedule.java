package com.example.workprif243rojusb.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.DayOfWeek;
import java.time.LocalTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class WorkSchedule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "provider_id")
    private User provider;
    @Enumerated(EnumType.STRING)
    private DayOfWeek dayOfWeek;
    private LocalTime startTime;
    private LocalTime endTime;
    private LocalTime breakStart;
    private LocalTime breakEnd;
    private int maxPets;

    @Override
    public String toString() {
        String text = dayOfWeek + " " + startTime + "-" + endTime;
        if (breakStart != null && breakEnd != null) {
            text += " (pertrauka " + breakStart + "-" + breakEnd + ")";
        }
        return text + ", max " + maxPets;
    }
}

