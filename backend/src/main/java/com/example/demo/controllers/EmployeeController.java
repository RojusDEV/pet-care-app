package com.example.demo.controllers;

import com.example.demo.security.AccessCheck;
import com.example.demo.security.PasswordUtils;
import com.example.demo.model.Employee;
import com.example.demo.repos.EmployeeRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeRepo employeeRepo;
    private final AccessCheck accessCheck;

    @GetMapping
    public List<Employee> getAll(@RequestParam(required = false) String surname, @RequestParam int userId) {
        accessCheck.requireAdmin(userId);
        if (surname != null && !surname.isBlank()) {
            return employeeRepo.findBySurnameContainingIgnoreCase(surname);
        }
        return employeeRepo.findAll();
    }

    @GetMapping("/{id}")
    public Employee getById(@PathVariable int id, @RequestParam int userId) {
        accessCheck.requireSelfOrAdmin(userId, id);
        return findOrThrow(id);
    }

    @PostMapping
    public ResponseEntity<Employee> create(@RequestBody Employee employee, @RequestParam int userId) {
        accessCheck.requireAdmin(userId);
        employee.setId(0);
        if (employee.getPassword() == null || employee.getPassword().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password is required");
        }
        employee.setPassword(PasswordUtils.hash(employee.getPassword()));
        employee.setDateCreated(LocalDateTime.now());
        employee.setDateModified(LocalDateTime.now());
        employee.setActive(true);
        return ResponseEntity.status(HttpStatus.CREATED).body(employeeRepo.save(employee));
    }

    @PutMapping("/{id}")
    public Employee update(@PathVariable int id, @RequestBody Employee request, @RequestParam int userId) {
        accessCheck.requireAdmin(userId);
        Employee employee = findOrThrow(id);

        employee.setUsername(request.getUsername());
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            employee.setPassword(PasswordUtils.hash(request.getPassword()));
        }
        employee.setName(request.getName());
        employee.setSurname(request.getSurname());
        employee.setEmploymentDate(request.getEmploymentDate());
        employee.setBankAccount(request.getBankAccount());
        employee.setTabNo(request.getTabNo());
        employee.setVacationStart(request.getVacationStart());
        employee.setVacationEnd(request.getVacationEnd());
        employee.setActive(request.isActive());
        employee.setBlocked(request.isBlocked());
        employee.setDateModified(LocalDateTime.now());

        return employeeRepo.save(employee);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id, @RequestParam int userId) {
        accessCheck.requireAdmin(userId);
        employeeRepo.delete(findOrThrow(id));
        return ResponseEntity.noContent().build();
    }

    private Employee findOrThrow(int id) {
        return employeeRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found"));
    }
}
