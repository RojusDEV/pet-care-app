package com.example.workprif243rojusb.utils;

import com.example.workprif243rojusb.hibernate.CustomHibernate;
import com.example.workprif243rojusb.model.*;
import com.example.workprif243rojusb.model.enums.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ScheduleUtils {
    public static final int SLOT_MINUTES = 30;

    private final CustomHibernate customHibernate;

    public ScheduleUtils(CustomHibernate customHibernate) {
        this.customHibernate = customHibernate;
    }

    public List<String> getFreeSlots(User provider, LocalDate date) {
        List<String> freeSlots = new ArrayList<>();
        WorkSchedule schedule = findScheduleForDay(provider, date.getDayOfWeek());

        if (schedule == null) {
            return freeSlots;
        }

        List<TimeOff> timeOffs = customHibernate.getTimeOffsByProvider(provider);
        List<Reservation> reservations = getActiveReservations(provider);

        LocalDateTime slotStart = LocalDateTime.of(date, schedule.getStartTime());
        LocalDateTime dayEnd = LocalDateTime.of(date, schedule.getEndTime());

        while (!slotStart.plusMinutes(SLOT_MINUTES).isAfter(dayEnd)) {
            LocalDateTime slotEnd = slotStart.plusMinutes(SLOT_MINUTES);

            if (!isBlocked(schedule, timeOffs, slotStart, slotEnd)) {
                long freePlaces = schedule.getMaxPets() - countOverlapping(reservations, slotStart, slotEnd);
                if (freePlaces > 0) {
                    freeSlots.add(formatSlot(slotStart, slotEnd, freePlaces));
                }
            }
            slotStart = slotEnd;
        }
        return freeSlots;
    }

    private WorkSchedule findScheduleForDay(User provider, DayOfWeek day) {
        return customHibernate.getSchedulesByProvider(provider).stream()
                .filter(ws -> ws.getDayOfWeek() == day)
                .findFirst()
                .orElse(null);
    }

    private List<Reservation> getActiveReservations(User provider) {
        return customHibernate.getReservationsOfProvider(provider).stream()
                .filter(r -> r.getStatus() != ReservationStatus.CANCELLED && r.getStatus() != ReservationStatus.REJECTED)
                .toList();
    }

    private boolean isBlocked(WorkSchedule schedule, List<TimeOff> timeOffs, LocalDateTime slotStart, LocalDateTime slotEnd) {
        return isOnBreak(schedule, slotStart, slotEnd) || timeOffs.stream()
                .anyMatch(t -> overlaps(slotStart, slotEnd, t.getStartTime(), t.getEndTime()));
    }

    private boolean isOnBreak(WorkSchedule schedule, LocalDateTime slotStart, LocalDateTime slotEnd) {
        if (schedule.getBreakStart() == null || schedule.getBreakEnd() == null) {
            return false;
        }
        LocalDate date = slotStart.toLocalDate();
        return overlaps(slotStart, slotEnd,
                LocalDateTime.of(date, schedule.getBreakStart()), LocalDateTime.of(date, schedule.getBreakEnd()));
    }

    private long countOverlapping(List<Reservation> reservations, LocalDateTime slotStart, LocalDateTime slotEnd) {
        return reservations.stream()
                .filter(r -> overlaps(slotStart, slotEnd, r.getStartTime(), r.getEndTime()))
                .count();
    }

    private String formatSlot(LocalDateTime start, LocalDateTime end, long freePlaces) {
        return start.format(FxUtils.TIME) + "-" + end.format(FxUtils.TIME) + " (laisva vietų: " + freePlaces + ")";
    }

    private boolean overlaps(LocalDateTime aStart, LocalDateTime aEnd, LocalDateTime bStart, LocalDateTime bEnd) {
        return aStart.isBefore(bEnd) && bStart.isBefore(aEnd);
    }
}
