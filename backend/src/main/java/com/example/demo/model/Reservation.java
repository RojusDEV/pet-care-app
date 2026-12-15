package com.example.demo.model;

import com.example.demo.model.enums.ReservationStatus;


import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "client_id")
    private Client client;

    @ManyToOne(optional = false)
    @JoinColumn(name = "pet_id")
    private Pet pet;

    @ManyToOne(optional = false)
    @JoinColumn(name = "service_id")
    private Service service;

    @ManyToOne
    @JoinColumn(name = "caregiver_id")
    private Employee caregiver;

    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private float price;
    private String clientNotes;

    @Enumerated(EnumType.STRING)
    private ReservationStatus status = ReservationStatus.CREATED;

    private LocalDateTime dateCreated;
    private LocalDateTime dateModified;
    private String cancellationReason;

    @Column(length = 2000)
    private String performedActions;
    private boolean fed;
    private LocalDateTime actualStart;
    private LocalDateTime actualEnd;

    @JsonIgnore
    @OneToMany(mappedBy = "reservation", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Message> messages = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "reservation", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Incident> incidents = new ArrayList<>();

    public Reservation(Client client, Pet pet, Service service, LocalDateTime startTime, LocalDateTime endTime) {
        this.client = client;
        this.pet = pet;
        this.service = service;
        this.startTime = startTime;
        this.endTime = endTime;
        this.price = service.getPrice();
        this.dateCreated = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return "#" + id + " " + (pet != null ? pet.getName() : "?")
                + " / " + (service != null ? service.getTitle() : "?")
                + " " + (startTime != null ? startTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) : "")
                + " (" + status + ")";
    }
}
