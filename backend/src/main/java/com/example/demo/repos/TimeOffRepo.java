package com.example.demo.repos;

import com.example.demo.model.TimeOff;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TimeOffRepo extends JpaRepository<TimeOff, Integer> {
    List<TimeOff> findByProvider_Id(int id);
}
