package com.example.demo.controllers;

import com.example.demo.security.AccessCheck;
import com.example.demo.security.PasswordUtils;
import com.example.demo.model.Client;
import com.example.demo.repos.ClientRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/clients")
@RequiredArgsConstructor
public class ClientController {

    private final ClientRepo clientRepo;
    private final AccessCheck accessCheck;

    @GetMapping
    public List<Client> getAll(@RequestParam int userId) {
        accessCheck.requireAdmin(userId);
        return clientRepo.findAll();
    }

    @GetMapping("/{id}")
    public Client getById(@PathVariable int id, @RequestParam int userId) {
        accessCheck.requireSelfOrAdmin(userId, id);
        return findOrThrow(id);
    }

    @PostMapping
    public ResponseEntity<Client> create(@RequestBody Client client, @RequestParam int userId) {
        accessCheck.requireAdmin(userId);
        client.setId(0);
        if (client.getPassword() == null || client.getPassword().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password is required");
        }
        client.setPassword(PasswordUtils.hash(client.getPassword()));
        client.setDateCreated(LocalDateTime.now());
        client.setDateModified(LocalDateTime.now());
        client.setActive(true);
        return ResponseEntity.status(HttpStatus.CREATED).body(clientRepo.save(client));
    }

    @PutMapping("/{id}")
    public Client update(@PathVariable int id, @RequestBody Client request, @RequestParam int userId) {
        accessCheck.requireAdmin(userId);
        Client client = findOrThrow(id);

        client.setUsername(request.getUsername());
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            client.setPassword(PasswordUtils.hash(request.getPassword()));
        }
        client.setName(request.getName());
        client.setSurname(request.getSurname());
        client.setBirthDate(request.getBirthDate());
        client.setBankAccount(request.getBankAccount());
        client.setActive(request.isActive());
        client.setBlocked(request.isBlocked());
        client.setDateModified(LocalDateTime.now());

        return clientRepo.save(client);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id, @RequestParam int userId) {
        accessCheck.requireAdmin(userId);
        clientRepo.delete(findOrThrow(id));
        return ResponseEntity.noContent().build();
    }

    private Client findOrThrow(int id) {
        return clientRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Client not found"));
    }
}
