package com.example.demo.dtos;

import com.example.demo.model.enums.PetSize;
import com.example.demo.model.enums.PetSpecies;
import com.example.demo.model.enums.ServiceDuration;
import com.example.demo.model.enums.ServiceLocation;
import com.example.demo.model.enums.ServiceType;

import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Getter
@Setter
public class ServiceSearchFilter {
    private ServiceType type;
    private Float minPrice;
    private Float maxPrice;
    private String city;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime dateTime;
    private PetSpecies species;
    private PetSize size;
    private ServiceDuration duration;
    private Double minRating;
    private ServiceLocation location;
    private Boolean availableOnly;
    private Integer companyId;
    private String sort; // Sort by "price" or "rating" or "popularity"
}