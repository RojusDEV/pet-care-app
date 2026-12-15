package com.example.demo.controllers;

import com.example.demo.model.Company;
import com.example.demo.model.Employee;
import com.example.demo.model.Reservation;
import com.example.demo.model.Review;
import com.example.demo.model.User;
import com.example.demo.model.enums.ReservationStatus;
import com.example.demo.repos.ReservationRepo;
import com.example.demo.repos.ReviewRepo;
import com.example.demo.repos.UserRepo;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping(path = "/reviews")
@RequiredArgsConstructor
public class ReviewController {
    private final ReviewRepo reviewRepo;
    private final ReservationRepo reservationRepo;
    private final UserRepo userRepo;

    @GetMapping(value = "/user/{id}")
    public List<Review> getUserReviews(@PathVariable int id) {
        return reviewRepo.findByReceiver_IdAndActiveTrue(id);
    }

    @PostMapping
    public ResponseEntity<Review> createReview(@RequestBody String info) {
        Gson gson = new Gson();
        JsonObject json = gson.fromJson(info, JsonObject.class);

        User sender = findUser(json.get("senderId").getAsInt());
        if (sender.isBlocked()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Blocked user cannot leave reviews");
        }
        Reservation reservation = reservationRepo.findById(json.get("reservationId").getAsInt())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reservation not found"));
        if (reservation.getStatus() != ReservationStatus.COMPLETED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Review can be left only after completed reservation");
        }
        User receiver = findReceiver(reservation, sender);
        if (reviewRepo.existsByReservation_IdAndSender_Id(reservation.getId(), sender.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Review for this reservation already exists");
        }

        int rating = json.has("rating") ? json.get("rating").getAsInt() : 0;
        if (rating < 1 || rating > 5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rating must be from 1 to 5");
        }
        Integer petBehaviorRating = null;
        if (json.has("petBehaviorRating") && !json.get("petBehaviorRating").isJsonNull()) {
            petBehaviorRating = json.get("petBehaviorRating").getAsInt();
            if (petBehaviorRating < 1 || petBehaviorRating > 5 || receiver.getId() != reservation.getClient().getId()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Wrong pet behavior rating");
            }
        }

        Review review = new Review();
        review.setSender(sender);
        review.setReceiver(receiver);
        review.setReservation(reservation);
        review.setRating(rating);
        review.setPetBehaviorRating(petBehaviorRating);
        review.setMessageBody(json.has("text") ? json.get("text").getAsString().trim() : "");
        review.setDataCreated(LocalDateTime.now());
        return ResponseEntity.status(HttpStatus.CREATED).body(reviewRepo.save(review));
    }

    private User findReceiver(Reservation reservation, User sender) {
        Company company = reservation.getService().getCompany();
        Employee caregiver = reservation.getCaregiver();
        if (sender.getId() == reservation.getClient().getId()) {
            return caregiver != null ? caregiver : company;
        }
        boolean isCaregiver = caregiver != null && caregiver.getId() == sender.getId();
        boolean isCompany = company != null && company.getId() == sender.getId();
        if (isCaregiver || isCompany) {
            return reservation.getClient();
        }
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only reservation participants can leave a review");
    }

    private User findUser(int id) {
        return userRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }
}
