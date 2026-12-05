package com.example.demo.repos;

import com.example.demo.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClientRepo extends JpaRepository<Client, Integer> {
    List<Client> findBySurnameContainingIgnoreCase(String surname);
}
