package com.example.workprif243rojusb.model;

import com.example.workprif243rojusb.model.enums.*;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Incident {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private LocalDateTime regDate;
    private LocalDateTime dataChanged;
    @Enumerated(EnumType.STRING)
    private IncidentStatus incidentStatus = IncidentStatus.CREATED;
    @Column(length = 2000)
    private String incidentMessage;

    @ManyToOne(optional = false)
    @JoinColumn(name = "reservation_id")
    private Reservation reservation;

    @ManyToOne
    @JoinColumn(name = "reported_by_id")
    private Employee reportedBy;

    @Override
    public String toString() {
        return id + ": " + incidentStatus + " - " + incidentMessage;
    }
}
