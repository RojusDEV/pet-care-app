package com.example.demo.model;

import com.example.demo.model.enums.ServiceType;
import com.example.demo.model.enums.ServiceLocation;
import com.example.demo.model.enums.ServiceDuration;
import com.example.demo.model.enums.PetSpecies;
import com.example.demo.model.enums.PetSize;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
    private boolean inactive = false;

    @ManyToOne
    @JoinColumn(name = "company_id")
    private Company company;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "service_employee",
            joinColumns = @JoinColumn(name = "service_id"),
            inverseJoinColumns = @JoinColumn(name = "employee_id"))
    private List<Employee> assignedCaregivers = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @Enumerated(EnumType.STRING)
    @CollectionTable(name = "service_pet_species", joinColumns = @JoinColumn(name = "service_id"))
    @Column(name = "species")
    private Set<PetSpecies> petSpecies = new HashSet<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @Enumerated(EnumType.STRING)
    @CollectionTable(name = "service_pet_size", joinColumns = @JoinColumn(name = "service_id"))
    @Column(name = "size")
    private Set<PetSize> petSizes = new HashSet<>();

    @Enumerated(EnumType.STRING)
    private ServiceLocation location;

    @Transient
    private Double rating;

    @Transient
    private long reservationCount;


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
        return id + ":" + title + (inactive ? " (neaktyvi)" : "");
    }
}
