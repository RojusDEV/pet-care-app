package com.example.workprif243rojusb.model;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Address {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String streetAddressLine1;
    private String streetAddressLine2;
    private String city;
    private String stateOrProvince;
    private String postalCode;
    private String country;

    public Address(String streetAddressLine1, String city, String postalCode, String country) {
        this.streetAddressLine1 = streetAddressLine1;
        this.city = city;
        this.postalCode = postalCode;
        this.country = country;
    }

    public Address(String streetAddressLine1, String streetAddressLine2, String city, String stateOrProvince, String postalCode, String country) {
        this.streetAddressLine1 = streetAddressLine1;
        this.streetAddressLine2 = streetAddressLine2;
        this.city = city;
        this.stateOrProvince = stateOrProvince;
        this.postalCode = postalCode;
        this.country = country;
    }
}
