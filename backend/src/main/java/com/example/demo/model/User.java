package com.example.demo.model;


import com.fasterxml.jackson.annotation.JsonProperty;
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
@Inheritance(strategy = InheritanceType.JOINED)
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    protected int id;
    @Column(unique = true)
    protected String username;
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    protected String password;

    protected String name;
    protected String surname;

    protected boolean isAdmin;
    protected LocalDateTime dateCreated;
    protected LocalDateTime dateModified;
    protected boolean isActive;
    protected boolean isBlocked;

    //alt ins
    public User(String username, String password, String name, String surname, boolean isAdmin) {
        this.username = username;
        this.password = password;
        this.name = name;
        this.surname = surname;
        this.isAdmin = isAdmin;
    }

    public User(String username, String password, String name, String surname,
                boolean isAdmin, LocalDateTime dateCreated, LocalDateTime dateModified,
                boolean isActive, boolean isBlocked) {
        this.username = username;
        this.password = password;
        this.name = name;
        this.surname = surname;
        this.isAdmin = isAdmin;
        this.dateCreated = dateCreated;
        this.dateModified = dateModified;
        this.isActive = isActive;
        this.isBlocked = isBlocked;
    }

    public String getUserType() {
        if (isAdmin) return "Admin";
        if (this instanceof Client) return "Client";
        if (this instanceof Company) return "Company";
        if (this instanceof Employee) return "Employee";
        return "User";
    }

    @Override
    public String toString() {
        return username + " " + name;
    }
}
