package com.example.workprif243rojusb.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Employee extends User {
    private LocalDate employmentDate;
    private String bankAccount;
    private String tabNo;
    private LocalDate vacationStart;
    private LocalDate vacationEnd;

    @ManyToOne
    @JoinColumn(name = "company_id")
    private Company company;

    @OneToMany(mappedBy = "caregiver")
    private List<Reservation> myReservations = new ArrayList<>();

    @ManyToMany(mappedBy = "assignedCaregivers")
    private List<Service> assignedServices = new ArrayList<>();

    @OneToMany(mappedBy = "reportedBy")
    private List<Incident> reportedIncidents = new ArrayList<>();

    public Employee(String username, String password, String name, String surname,
                    boolean isAdmin, LocalDateTime dataCreate, LocalDateTime dataModified,
                    boolean isActive, boolean isBlocked,
                    LocalDate employmentDate, String tabNo) {
        super(username, password, name, surname, isAdmin, dataCreate, dataModified, isActive, isBlocked);
        this.employmentDate = employmentDate;
        this.tabNo = tabNo;
    }

    public Employee(String username, String password, String name, String surname, boolean isAdmin, LocalDate employmentDate, String tabNo) {
        super(username, password, name, surname, isAdmin);
        this.employmentDate = employmentDate;
        this.tabNo = tabNo;
    }
}
