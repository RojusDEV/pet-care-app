package com.example.demo.repos;

import com.example.demo.model.WorkSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkScheduleRepo extends JpaRepository<WorkSchedule, Integer> {
    List<WorkSchedule> findByProvider_Id(int id);
}