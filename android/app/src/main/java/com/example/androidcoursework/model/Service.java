package com.example.androidcoursework.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Service {
    private int id;
    private String title;
    private String description;
    private String serviceType;
    private float price;
    private String serviceDuration;
    private String location;
    private Company company;
    private Double rating;
    private long reservationCount;
}
