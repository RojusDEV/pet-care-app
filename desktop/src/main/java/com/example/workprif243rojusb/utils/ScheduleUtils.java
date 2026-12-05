package com.example.workprif243rojusb.utils;

import com.example.workprif243rojusb.hibernate.CustomHibernate;
import com.example.workprif243rojusb.model.*;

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

        WorkSchedule schedule = null;
        for (WorkSchedule ws : customHibernate.getSchedulesByProvider(provider)) {
            if (ws.getDayOfWeek() == date.getDayOfWeek()) {
                schedule = ws;
                break;
            }
        }
        if (schedule == null) {
            return freeSlots;
        }

        List<TimeOff> timeOffs = customHibernate.getTimeOffsByProvider(provider);
        List<Reservation> reservations = new ArrayList<>();
        for (Reservation r : customHibernate.getReservationsOfProvider(provider)) {
            if (r.getStatus() != ReservationStatus.CANCELLED && r.getStatus() != ReservationStatus.REJECTED) {
                reservations.add(r);
            }
        }

        LocalDateTime dayEnd = LocalDateTime.of(date, schedule.getEndTime());
        LocalDateTime slotStart = LocalDateTime.of(date, schedule.getStartTime());

        while (!slotStart.plusMinutes(SLOT_MINUTES).isAfter(dayEnd)) {
            LocalDateTime slotEnd = slotStart.plusMinutes(SLOT_MINUTES);

            boolean blocked = false;
            if (schedule.getBreakStart() != null && schedule.getBreakEnd() != null) {
                blocked = overlaps(slotStart, slotEnd,
                        LocalDateTime.of(date, schedule.getBreakStart()), LocalDateTime.of(date, schedule.getBreakEnd()));
            }
            for (TimeOff timeOff : timeOffs) {
                if (overlaps(slotStart, slotEnd, timeOff.getStartTime(), timeOff.getEndTime())) {
                    blocked = true;
                }
            }

            if (!blocked) {
                int taken = 0;
                for (Reservation r : reservations) {
                    if (overlaps(slotStart, slotEnd, r.getStartTime(), r.getEndTime())) {
                        taken++;
                    }
                }
                if (taken < schedule.getMaxPets()) {
                    freeSlots.add(slotStart.format(FxUtils.TIME) + "-" + slotEnd.format(FxUtils.TIME)
                            + " (laisva vietų: " + (schedule.getMaxPets() - taken) + ")");
                }
            }

            slotStart = slotEnd;
        }
        return freeSlots;
    }

    private boolean overlaps(LocalDateTime aStart, LocalDateTime aEnd, LocalDateTime bStart, LocalDateTime bEnd) {
        return aStart.isBefore(bEnd) && bStart.isBefore(aEnd);
    }
}
