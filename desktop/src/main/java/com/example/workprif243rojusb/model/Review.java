package com.example.workprif243rojusb.model;

import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Review extends Message {
    private int rating;
    private Integer petBehaviorRating;
    private boolean active = true;

    @Override
    public String toString() {
        return "★" + rating + " " + (sender != null ? sender.getUsername() : "?") + ": " + messageBody;
    }
}
