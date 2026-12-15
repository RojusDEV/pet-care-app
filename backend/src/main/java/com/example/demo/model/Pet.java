package com.example.demo.model;

import com.example.demo.model.enums.PetSpecies;
import com.example.demo.model.enums.PetSize;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Pet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String name;
    @ManyToOne
    @JoinColumn(name = "owner_id")
    private Client owner;
    @Enumerated(EnumType.STRING)
    private PetSpecies species;
    private String breed;
    private LocalDate birthDate;
    @Enumerated(EnumType.STRING)
    private PetSize size;
    private Double weightKg;
    private String healthNotes;
    private String careInstructions;
    private String behaviorNotes;
    private String photoUrl;
    private boolean active = true;

    @JsonIgnore
    @OneToMany(mappedBy = "pet")
    private List<Reservation> reservations = new ArrayList<>();

    public Pet(int id) {
        this.id = id;
    }

    public Pet(String name, Client owner, PetSpecies species, PetSize size) {
        this.name = name;
        this.owner = owner;
        this.species = species;
        this.size = size;
    }

    @Override
    public String toString() {
        return name;
    }

}
