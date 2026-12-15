package com.example.demo.services;


import com.example.demo.model.*;
import com.example.demo.model.enums.ReservationStatus;
import com.example.demo.repos.ReservationRepo;
import com.example.demo.repos.TimeOffRepo;
import com.example.demo.repos.WorkScheduleRepo;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class ScheduleService {
    private WorkScheduleRepo workScheduleRepo;
    private TimeOffRepo timeOffRepo;
    private ReservationRepo reservationRepo;

    public ScheduleService(WorkScheduleRepo workScheduleRepo, TimeOffRepo timeOffRepo, ReservationRepo reservationRepo) {
        this.workScheduleRepo = workScheduleRepo;
        this.timeOffRepo = timeOffRepo;
        this.reservationRepo = reservationRepo;
    }

    public boolean isProviderAvailable(User provider, LocalDateTime startTime, LocalDateTime endTime) {
        WorkSchedule schedule = findScheduleForDay(provider, startTime.getDayOfWeek());
        if(schedule == null) return false;
        return isInWorkHours(schedule, startTime, endTime)
                && !isOnBreak(schedule, startTime, endTime)
                && !isOnTimeOff(provider, startTime, endTime)
                && countOverLapping(provider, startTime, endTime) < schedule.getMaxPets();
    }

    private WorkSchedule findScheduleForDay(User provider, DayOfWeek day) {
        return workScheduleRepo.findByProvider_Id(provider.getId()).stream()
                .filter(ws -> ws.getDayOfWeek() == day)
                .findFirst()
                .orElse(null);
    }

    private boolean isInWorkHours(WorkSchedule schedule, LocalDateTime startTime, LocalDateTime endTime) {
        LocalDate date = startTime.toLocalDate();
        return !startTime.isBefore(LocalDateTime.of(date, schedule.getStartTime()))
                && !endTime.isAfter(LocalDateTime.of(date, schedule.getEndTime()));
    }

    private boolean isOnBreak(WorkSchedule schedule, LocalDateTime startTime, LocalDateTime endTime) {
        if(schedule.getBreakStart() == null || schedule.getBreakEnd() == null) return false;
        LocalDate date = startTime.toLocalDate();
        return overlaps(startTime, endTime,
                LocalDateTime.of(date, schedule.getBreakStart()),
                LocalDateTime.of(date, schedule.getBreakEnd()));
    }

    private boolean isOnTimeOff(User provider, LocalDateTime startTime, LocalDateTime endTime) {
        return timeOffRepo.findByProvider_Id(provider.getId())
                .stream()
                .anyMatch(
                        t -> overlaps(
                                startTime,
                                endTime,
                                t.getStartTime(),
                                t.getEndTime()
                        )
                );
    }

    private long countOverLapping(User provider, LocalDateTime startTime, LocalDateTime endTime) {
        return getReservationsOf(provider)
                .stream()
                .filter(
                        r ->
                                r.getStatus() != ReservationStatus.CANCELLED &&
                                        r.getStatus() != ReservationStatus.REJECTED)
                .filter(r -> overlaps(startTime,
                        endTime,
                        r.getStartTime(),
                        r.getEndTime()))
                .count();
    }

    private List<Reservation> getReservationsOf(User provider) {
        if(provider instanceof Employee) return reservationRepo.getAllByCaregiver_Id(provider.getId());
        if(provider instanceof Company) return reservationRepo.getAllByService_Company_Id(provider.getId());
        return List.of();
    }

    private boolean overlaps(LocalDateTime aStart, LocalDateTime aEnd, LocalDateTime bStart, LocalDateTime bEnd) {
        return aStart.isBefore(bEnd) && bStart.isBefore(aEnd);
    }
}
