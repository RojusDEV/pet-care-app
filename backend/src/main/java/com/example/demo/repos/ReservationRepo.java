package com.example.demo.repos;

import com.example.demo.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReservationRepo extends JpaRepository<Reservation, Integer> {

    List<Reservation> getAllByClient_Id(int clientId);

    List<Reservation> getAllByCaregiver_Id(int caregiverId);

    List<Reservation> getAllByService_Company_Id(int companyId);

    long countByService_Id(int serviceId);
}
