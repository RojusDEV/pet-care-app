package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Company extends User {
    private String website;
    private String companyCode;
    private String description;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "address_id")
    private Address address;

    @JsonIgnore
    @OneToMany(mappedBy = "company")
    private List<Employee> employeeList = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "company")
    private List<Service> companyServices = new ArrayList<>();

    public Company(String username, String password, String name, String surname,
                   boolean isAdmin, LocalDateTime dataCreate, LocalDateTime dataModified,
                   boolean isActive, boolean isBlocked,
                   String website, String companyCode, String description) {
        super(username, password, name, surname, isAdmin, dataCreate, dataModified, isActive, isBlocked);
        this.website = website;
        this.companyCode = companyCode;
        this.description = description;
    }

    public Company(String website, String companyCode) {
        this.website = website;
        this.companyCode = companyCode;
    }
}
