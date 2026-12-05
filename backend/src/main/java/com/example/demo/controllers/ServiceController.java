package com.example.demo.controllers;


import com.example.demo.model.Service;
import com.example.demo.repos.ServiceRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping(path = "/services")
public class ServiceController {
    @Autowired
    private ServiceRepo serviceRepo;

    @GetMapping
    public ResponseEntity<Iterable<Service>> getAllServices() {
        return ResponseEntity.ok(serviceRepo.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Service> getServiceById(@PathVariable int id) {
        return serviceRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Service not found"));
    }

    @PostMapping
    public ResponseEntity<Service> createService(@RequestBody Service service) {
        return ResponseEntity.status(HttpStatus.CREATED).body(serviceRepo.save(service));
    }

    @PutMapping
    public ResponseEntity<Service> updateService(@RequestBody Service service) {
        return ResponseEntity.status(HttpStatus.CREATED).body(serviceRepo.save(service));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteService(@PathVariable int id) {
        if (!serviceRepo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Service not found");
        }
        serviceRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

}
