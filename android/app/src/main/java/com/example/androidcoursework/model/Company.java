package com.example.androidcoursework.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Company extends User {
    private String website;
    private String companyCode;
    private String description;
    private Address address;


}
