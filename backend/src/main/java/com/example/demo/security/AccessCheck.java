package com.example.demo.security;

import com.example.demo.model.Reservation;
import com.example.demo.model.User;
import com.example.demo.repos.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class AccessCheck {
    @Autowired
    private UserRepo userRepo;

    public User getUser(int userId) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        if (user.isBlocked()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "User is blocked");
        }
        return user;
    }

    public User requireAdmin(int userId) {
        User user = getUser(userId);
        if (!user.isAdmin()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only admin can do this");
        }
        return user;
    }

    public void requireSelfOrAdmin(int userId, int ownerId) {
        User user = getUser(userId);
        if (user.getId() != ownerId && !user.isAdmin()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No access to other user data");
        }
    }

    public boolean canSee(User user, Reservation reservation) {
        if (user.isAdmin()) return true;
        if (reservation.getClient().getId() == user.getId()) return true;
        if (reservation.getCaregiver() != null && reservation.getCaregiver().getId() == user.getId()) return true;
        return reservation.getService().getCompany() != null && reservation.getService().getCompany().getId() == user.getId();
    }
}
