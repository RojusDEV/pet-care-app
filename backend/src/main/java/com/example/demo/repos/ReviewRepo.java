package com.example.demo.repos;

import com.example.demo.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewRepo extends JpaRepository<Review, Integer> {
    List<Review> findByReceiver_IdAndActiveTrue(int receiverId);

    boolean existsByReservation_IdAndSender_Id(int reservationId, int senderId);
}
