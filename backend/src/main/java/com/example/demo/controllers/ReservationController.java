package com.example.demo.controllers;

import com.example.demo.model.Client;
import com.example.demo.model.Company;
import com.example.demo.model.Employee;
import com.example.demo.model.Pet;
import com.example.demo.model.Reservation;
import com.example.demo.model.enums.ReservationStatus;
import com.example.demo.model.Service;
import com.example.demo.model.User;
import com.example.demo.repos.ClientRepo;
import com.example.demo.repos.EmployeeRepo;
import com.example.demo.repos.PetRepo;
import com.example.demo.repos.ReservationRepo;
import com.example.demo.repos.ServiceRepo;
import com.example.demo.security.AccessCheck;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
public class ReservationController {
    private final ReservationRepo reservationRepo;
    private final ClientRepo clientRepo;
    private final EmployeeRepo employeeRepo;
    private final ServiceRepo serviceRepo;
    private final PetRepo petRepo;
    private final AccessCheck accessCheck;

    @GetMapping
    public List<Reservation> getAll(@RequestParam int userId) {
        User user = accessCheck.getUser(userId);
        if (user.isAdmin()) return reservationRepo.findAll();
        if (user instanceof Company) return reservationRepo.getAllByService_Company_Id(user.getId());
        if (user instanceof Employee) return reservationRepo.getAllByCaregiver_Id(user.getId());
        return reservationRepo.getAllByClient_Id(user.getId());
    }

    @GetMapping("/{id}")
    public Reservation getById(@PathVariable int id, @RequestParam int userId) {
        return findVisibleOrThrow(id, userId);
    }

    @GetMapping("/client/{clientId}")
    public List<Reservation> getByClient(@PathVariable int clientId, @RequestParam int userId) {
        accessCheck.requireSelfOrAdmin(userId, clientId);
        return reservationRepo.getAllByClient_Id(clientId);
    }

    @GetMapping("/employee/{employeeId}")
    public List<Reservation> getByEmployee(@PathVariable int employeeId, @RequestParam int userId) {
        accessCheck.requireSelfOrAdmin(userId, employeeId);
        return reservationRepo.getAllByCaregiver_Id(employeeId);
    }

    @PostMapping
    public ResponseEntity<Reservation> create(@RequestBody Reservation reservation, @RequestParam int userId) {
        if (reservation.getClient() == null || reservation.getPet() == null || reservation.getService() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Client, pet and service are required");
        }
        accessCheck.requireSelfOrAdmin(userId, reservation.getClient().getId());
        reservation.setId(0);
        reservation.setClient(findClient(reservation.getClient()));
        if (reservation.getClient().isBlocked()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Blocked user cannot create reservations");
        }

        reservation.setPet(findPet(reservation.getPet()));
        if (reservation.getPet().getOwner() == null
                || reservation.getPet().getOwner().getId() != reservation.getClient().getId()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pet does not belong to this client");
        }

        reservation.setService(findService(reservation.getService()));
        reservation.setPrice(reservation.getService().getPrice());

        if (reservation.getCaregiver() != null) {
            reservation.setCaregiver(findCaregiver(reservation.getCaregiver()));
        }
        reservation.setStatus(ReservationStatus.CREATED);
        reservation.setDateCreated(LocalDateTime.now());
        reservation.setDateModified(LocalDateTime.now());
        return ResponseEntity.status(HttpStatus.CREATED).body(reservationRepo.save(reservation));
    }

    @PutMapping("/{id}")
    public Reservation update(@PathVariable int id, @RequestBody Reservation request, @RequestParam int userId) {
        Reservation reservation = findVisibleOrThrow(id, userId);

        if (request.getService() != null) {
            reservation.setService(findService(request.getService()));
            reservation.setPrice(reservation.getService().getPrice());
        }
        if (request.getPet() != null) {
            reservation.setPet(findPet(request.getPet()));
        }
        reservation.setCaregiver(request.getCaregiver() != null ? findCaregiver(request.getCaregiver()) : null);
        reservation.setStartTime(request.getStartTime());
        reservation.setEndTime(request.getEndTime());
        reservation.setClientNotes(request.getClientNotes());
        reservation.setCancellationReason(request.getCancellationReason());
        reservation.setPerformedActions(request.getPerformedActions());
        reservation.setFed(request.isFed());
        reservation.setDateModified(LocalDateTime.now());

        return reservationRepo.save(reservation);
    }

    @PatchMapping("/{id}/status")
    public Reservation changeStatus(@PathVariable int id, @RequestParam ReservationStatus status, @RequestParam int userId) {
        Reservation reservation = findVisibleOrThrow(id, userId);
        if (status != reservation.getStatus() && !reservation.getStatus().canChangeTo(status)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Status " + reservation.getStatus() + " cannot change to " + status);
        }
        if (status != reservation.getStatus() && status == ReservationStatus.IN_PROGRESS) reservation.setActualStart(LocalDateTime.now());
        if (status != reservation.getStatus() && status == ReservationStatus.COMPLETED) reservation.setActualEnd(LocalDateTime.now());
        reservation.setStatus(status);
        reservation.setDateModified(LocalDateTime.now());
        return reservationRepo.save(reservation);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id, @RequestParam int userId) {
        accessCheck.requireAdmin(userId);
        reservationRepo.delete(findOrThrow(id));
        return ResponseEntity.noContent().build();
    }

    private Reservation findOrThrow(int id) {
        return reservationRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reservation not found"));
    }

    private Reservation findVisibleOrThrow(int id, int userId) {
        User user = accessCheck.getUser(userId);
        Reservation reservation = findOrThrow(id);
        if (!accessCheck.canSee(user, reservation)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No access to this reservation");
        }
        return reservation;
    }

    private Client findClient(Client client) {
        return clientRepo.findById(client.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Client not found"));
    }

    private Pet findPet(Pet pet) {
        return petRepo.findById(pet.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pet not found"));
    }

    private Service findService(Service service) {
        return serviceRepo.findById(service.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Service not found"));
    }

    private Employee findCaregiver(Employee caregiver) {
        return employeeRepo.findById(caregiver.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Employee not found"));
    }
}
