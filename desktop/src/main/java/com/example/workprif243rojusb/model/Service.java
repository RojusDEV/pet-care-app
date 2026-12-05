package com.example.workprif243rojusb.model;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Service {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String title;
    private String description;
    @Enumerated(EnumType.STRING)
    private ServiceType serviceType;
    private float price;
    @Enumerated(EnumType.STRING)
    private ServiceDuration serviceDuration;
    private boolean temporarilyUnavailable = false;
    @ManyToOne
    @JoinColumn(name = "company_id")
    private Company company;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "service_employee",
            joinColumns = @JoinColumn(name = "service_id"),
            inverseJoinColumns = @JoinColumn(name = "employee_id"))
    private List<Employee> assignedCaregivers = new ArrayList<>();

    public Service(int id) {
        this.id = id;
    }

    public Service(String title, String description, ServiceType serviceType, float price) {
        this.title = title;
        this.description = description;
        this.serviceType = serviceType;
        this.price = price;
    }

    @Override
    public String toString() {
        return id + ":" + title;
    }
}
