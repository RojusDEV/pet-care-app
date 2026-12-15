package com.example.demo.services;

import com.example.demo.model.Company;
import com.example.demo.model.Review;
import com.example.demo.model.Service;
import com.example.demo.dtos.ServiceSearchFilter;
import com.example.demo.model.User;
import com.example.demo.repos.ReservationRepo;
import com.example.demo.repos.ReviewRepo;
import com.example.demo.repos.ServiceRepo;
import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Component
public class ServiceSearch {

    private final ServiceRepo serviceRepo;
    private final ReservationRepo reservationRepo;
    private final ReviewRepo reviewRepo;
    private final ScheduleService scheduleService;

    public ServiceSearch(ServiceRepo serviceRepo, ReservationRepo reservationRepo, ReviewRepo reviewRepo, ScheduleService scheduleService) {
        this.serviceRepo = serviceRepo;
        this.reservationRepo = reservationRepo;
        this.reviewRepo = reviewRepo;
        this.scheduleService = scheduleService;
    }

    public List<Service> search(ServiceSearchFilter f) {
        List<Service> services = serviceRepo.findAll().stream()
                .filter(service -> !service.isInactive())
                .toList();

        services.forEach(this::fillStats);

        return services.stream()
                .filter(s -> matchesType(s, f))
                .filter(s -> matchesPrice(s, f))
                .filter(s -> matchesCity(s, f))
                .filter(s -> matchesSpecies(s, f))
                .filter(s -> matchesSize(s, f))
                .filter(s -> matchesDuration(s, f))
                .filter(s -> matchesLocation(s, f))
                .filter(s -> matchesAvailability(s, f))
                .filter(s -> matchesRating(s, f))
                .filter(s -> matchesCompany(s, f))
                .filter(s -> matchesDateTime(s, f))
                .sorted(getComparator(f.getSort()))
                .toList();
    }

    private boolean matchesDateTime(Service s, ServiceSearchFilter f) {
        if(f.getDateTime() == null) return true;
        if (s.getServiceDuration() == null) return false;

        LocalDateTime end = f.getDateTime().plusMinutes(s.getServiceDuration().getMinutes());

        List<User> providers = new ArrayList<>(s.getAssignedCaregivers());

        if(s.getCompany() != null) {
            providers.add(s.getCompany());
        }

        return providers.stream().anyMatch(p -> scheduleService.isProviderAvailable(p, f.getDateTime(), end));
    }

    private void fillStats(Service service) {
        service.setReservationCount(reservationRepo.countByService_Id(service.getId()));
        service.setRating(getProviderRating(service.getCompany()));
    }

    private Double getProviderRating(Company company) {
        if (company == null) return null;
        OptionalDouble average = reviewRepo.findByReceiver_IdAndActiveTrue(company.getId()).stream()
                .mapToInt(Review::getRating)
                .average();
        return average.isPresent() ? average.getAsDouble() : null;
    }

    private boolean matchesType(Service s, ServiceSearchFilter f) {
        return f.getType() == null || s.getServiceType() == f.getType();
    }

    private boolean matchesPrice(Service s, ServiceSearchFilter f) {
        return (f.getMinPrice() == null || s.getPrice() >= f.getMinPrice())
                && (f.getMaxPrice() == null || s.getPrice() <= f.getMaxPrice());
    }

    private boolean matchesCity(Service s, ServiceSearchFilter f) {
        if (f.getCity() == null || f.getCity().isBlank()) return true;
        Company company = s.getCompany();
        return company != null && company.getAddress() != null
                && normalize(f.getCity()).equals(normalize(company.getAddress().getCity()));
    }

    private String normalize(String text) {
        if (text == null) return "";
        return Normalizer.normalize(text.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
    }

    private boolean matchesSpecies(Service s, ServiceSearchFilter f) {
        return f.getSpecies() == null || s.getPetSpecies().contains(f.getSpecies());
    }

    private boolean matchesSize(Service s, ServiceSearchFilter f) {
        return f.getSize() == null || s.getPetSizes().contains(f.getSize());
    }

    private boolean matchesDuration(Service s, ServiceSearchFilter f) {
        return f.getDuration() == null || s.getServiceDuration() == f.getDuration();
    }

    private boolean matchesLocation(Service s, ServiceSearchFilter f) {
        return f.getLocation() == null || s.getLocation() == f.getLocation();
    }

    private boolean matchesAvailability(Service s, ServiceSearchFilter f) {
        return !Boolean.TRUE.equals(f.getAvailableOnly()) || !s.isTemporarilyUnavailable();
    }

    private boolean matchesRating(Service s, ServiceSearchFilter f) {
        return f.getMinRating() == null || (s.getRating() != null && s.getRating() >= f.getMinRating());
    }

    private boolean matchesCompany(Service s, ServiceSearchFilter f) {
        return f.getCompanyId() == null || (s.getCompany() != null && s.getCompany().getId() == f.getCompanyId());
    }

    private Comparator<Service> getComparator(String sort) {
        if ("price".equals(sort)) {
            return Comparator.comparing(Service::getPrice);
        }
        if ("rating".equals(sort)) {
            return Comparator.comparing(Service::getRating, Comparator.nullsLast(Comparator.reverseOrder()));
        }
        if ("popularity".equals(sort)) {
            return Comparator.comparing(Service::getReservationCount).reversed();
        }
        return Comparator.comparing(Service::getId);
    }
}