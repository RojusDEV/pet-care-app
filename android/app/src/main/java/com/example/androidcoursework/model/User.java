package com.example.androidcoursework.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class User {
    protected int id;
    protected String username;
    protected String password;
    protected String name;
    protected String surname;
    protected boolean isAdmin;
    protected LocalDateTime dateCreated;
    protected LocalDateTime dateModified;
    protected boolean active;
    protected boolean blocked;
}
