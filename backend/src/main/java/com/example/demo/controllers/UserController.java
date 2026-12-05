package com.example.demo.controllers;

import com.example.demo.model.*;
import com.example.demo.repos.ClientRepo;
import com.example.demo.repos.CompanyRepo;
import com.example.demo.repos.EmployeeRepo;
import com.example.demo.repos.PetRepo;
import com.example.demo.repos.UserRepo;
import com.example.demo.security.AccessCheck;
import com.example.demo.security.PasswordUtils;
import com.google.gson.Gson;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Properties;

@RestController
@RequestMapping(path = "/users")
public class UserController {
    @Autowired
    private UserRepo userRepo;
    @Autowired
    private ClientRepo clientRepo;
    @Autowired
    private EmployeeRepo employeeRepo;
    @Autowired
    private CompanyRepo companyRepo;
    @Autowired
    private PetRepo petRepo;
    @Autowired
    private AccessCheck accessCheck;

    @GetMapping(value = "/allUsers")
    public Iterable<User> getAllUsers(@RequestParam int userId) {
        accessCheck.requireAdmin(userId);
        return userRepo.findAll();
    }

    @GetMapping(value = "/allCompanies")
    public Iterable<Company> getAllCompanies() {
        return companyRepo.findAll();
    }

    @PostMapping(value = "/validateUser")
    public User validateUser(@RequestBody String info) {
        Gson gson = new Gson();
        Properties properties = gson.fromJson(info, Properties.class);
        String username = properties.getProperty("username");
        String password = properties.getProperty("psw");

        User user = userRepo.findByUsername(username)
                .filter(u -> PasswordUtils.matches(password, u.getPassword()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Wrong username or password"));

        if (user.isBlocked()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "User is blocked");
        }
        if (!user.isActive()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "User is not active");
        }
        if (!PasswordUtils.isHashed(user.getPassword())) {
            user.setPassword(PasswordUtils.hash(password));
            userRepo.save(user);
        }
        return user;
    }

    // Android registracija - gyvūno savininkas (Client)
    @PostMapping(value = "/createUser")
    public ResponseEntity<Client> createUser(@RequestBody Client client) {
        if (client.getUsername() == null || client.getUsername().isBlank()
                || client.getPassword() == null || client.getPassword().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Username and password are required");
        }
        if (userRepo.existsByUsername(client.getUsername())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already taken");
        }
        client.setId(0);
        client.setAdmin(false);
        client.setPassword(PasswordUtils.hash(client.getPassword()));
        client.setDateCreated(LocalDateTime.now());
        client.setDateModified(LocalDateTime.now());
        client.setActive(true);
        client.setBlocked(false);
        return ResponseEntity.status(HttpStatus.CREATED).body(clientRepo.save(client));
    }

    @GetMapping(value = "/getPetsByOwner/{id}")
    public Iterable<Pet> getTheirPets(@PathVariable int id, @RequestParam int userId) {
        accessCheck.requireSelfOrAdmin(userId, id);
        if (!clientRepo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Client not found");
        }
        return petRepo.findByOwner_Id(id);
    }

    @GetMapping(value = "clientById/{id}")
    public Client getClient(@PathVariable int id, @RequestParam int userId) {
        accessCheck.requireSelfOrAdmin(userId, id);
        return clientRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Client not found"));
    }

    @GetMapping(value = "employeeById/{id}")
    public Employee getEmployee(@PathVariable int id, @RequestParam int userId) {
        accessCheck.requireSelfOrAdmin(userId, id);
        return employeeRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found"));
    }
}
