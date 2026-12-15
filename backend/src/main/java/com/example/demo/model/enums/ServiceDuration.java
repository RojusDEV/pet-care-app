package com.example.demo.model.enums;

import lombok.Getter;

@Getter
public enum ServiceDuration {
    MIN_15(15), MIN_30(30), MIN_45(45), MIN_60(60), MIN_75(75);

    private final int minutes;
    ServiceDuration(int minutes) {
        this.minutes = minutes;
    }
}
