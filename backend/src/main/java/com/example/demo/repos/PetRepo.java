package com.example.demo.repos;

import com.example.demo.model.Pet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PetRepo extends JpaRepository<Pet, Integer> {

    List<Pet> findByOwner_Id(int ownerId);
}
