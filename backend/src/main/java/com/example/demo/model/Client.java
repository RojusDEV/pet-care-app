package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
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
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Client extends User {
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private LocalDate birthDate;
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String bankAccount;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "address_id")
    private Address address;

    @JsonIgnore
    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Pet> petList = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "client")
    private List<Reservation> myReservations = new ArrayList<>();

    public Client(String username, String password, String name, String surname,
                  boolean isAdmin, LocalDateTime dataCreate, LocalDateTime dataModified,
                  boolean isActive, boolean isBlocked,
                  LocalDate birthDate, String bankAccount) {
        super(username, password, name, surname, isAdmin, dataCreate, dataModified, isActive, isBlocked);
        this.birthDate = birthDate;
        this.bankAccount = bankAccount;
    }
}
