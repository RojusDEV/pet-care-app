package com.example.workprif243rojusb.fxcontrollers;

import com.example.workprif243rojusb.HelloApplication;
import com.example.workprif243rojusb.hibernate.CustomHibernate;
import com.example.workprif243rojusb.model.*;
import com.example.workprif243rojusb.model.enums.*;
import com.example.workprif243rojusb.utils.FxUtils;
import com.example.workprif243rojusb.utils.ScheduleUtils;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import lombok.Setter;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ScheduleTab {

    @FXML private ComboBox<User> providerField;
    @FXML private ListView<WorkSchedule> scheduleList;
    @FXML private ComboBox<DayOfWeek> dayField;
    @FXML private TextField startField, endField, breakStartField, breakEndField, maxPetsField;
    @FXML private ListView<TimeOff> timeOffList;
    @FXML private ComboBox<TimeOffType> timeOffTypeField;
    @FXML private DatePicker timeOffStartDateField, timeOffEndDateField;
    @FXML private TextField timeOffStartTimeField, timeOffEndTimeField, reasonField;
    @FXML private DatePicker freeDateField;
    @FXML private ListView<String> freeSlotList;

    private final CustomHibernate hibernate = new CustomHibernate(HelloApplication.entityManagerFactory);
    private final ScheduleUtils scheduleUtils = new ScheduleUtils(hibernate);
    @Setter
    private User currentUser;

    @FXML
    public void initialize() {
        dayField.getItems().setAll(DayOfWeek.values());
        timeOffTypeField.getItems().setAll(TimeOffType.values());
        freeDateField.setValue(LocalDate.now());
        freeSlotList.setPlaceholder(new Label("Laisvų laikų nėra"));
        clearTimeOffForm();

        scheduleList.getSelectionModel().selectedItemProperty()
                .addListener((obs, oldSchedule, newSchedule) -> {
                    if (newSchedule != null) fillScheduleForm(newSchedule);
                });
        timeOffList.getSelectionModel().selectedItemProperty()
                .addListener((obs, oldTimeOff, newTimeOff) -> {
                    if (newTimeOff != null) fillTimeOffForm(newTimeOff);
                });
    }

    public void refresh() {
        User selected = providerField.getValue();
        providerField.getItems().setAll(getVisibleProviders());
        if (selected == null && !currentUser.isAdmin()) {
            selected = currentUser;
        }
        FxUtils.selectById(providerField, selected, User::getId);
        loadSchedule();
    }

    private List<User> getVisibleProviders() {
        List<User> providers = new ArrayList<>();
        if (currentUser.isAdmin()) {
            providers.addAll(hibernate.getAll(Company.class));
            providers.addAll(hibernate.getAll(Employee.class));
        } else if (currentUser instanceof Company company) {
            providers.add(company);
            providers.addAll(hibernate.getAll(Employee.class).stream()
                    .filter(e -> e.getCompany() != null && e.getCompany().getId() == company.getId())
                    .toList());
        } else if (currentUser instanceof Employee) {
            providers.add(currentUser);
        }
        return providers;
    }

    @FXML
    public void loadSchedule() {
        User provider = providerField.getValue();
        if (provider == null) {
            scheduleList.getItems().clear();
            timeOffList.getItems().clear();
            freeSlotList.getItems().clear();
            return;
        }
        scheduleList.getItems().setAll(hibernate.getSchedulesByProvider(provider).stream()
                .sorted(Comparator.comparing(WorkSchedule::getDayOfWeek))
                .toList());
        timeOffList.getItems().setAll(hibernate.getTimeOffsByProvider(provider));
        loadFreeSlots();
    }

    @FXML
    public void loadFreeSlots() {
        freeSlotList.getItems().clear();
        if (providerField.getValue() == null || freeDateField.getValue() == null) return;
        freeSlotList.getItems().setAll(scheduleUtils.getFreeSlots(providerField.getValue(), freeDateField.getValue()));
    }

    @FXML
    public void createSchedule() {
        User provider = getProviderOrWarn();
        if (provider == null) return;

        WorkSchedule schedule = new WorkSchedule();
        schedule.setProvider(provider);
        if (!trySaveFormToSchedule(schedule)) return;
        reloadAfter(hibernate.create(schedule), "Darbo dienos išsaugoti nepavyko.");
    }

    @FXML
    public void updateSchedule() {
        WorkSchedule schedule = getSelectedOrWarn(scheduleList, "darbo dieną");
        if (schedule == null || !trySaveFormToSchedule(schedule)) return;
        reloadAfter(hibernate.update(schedule), "Darbo dienos atnaujinti nepavyko.");
    }

    @FXML
    public void deleteSchedule() {
        WorkSchedule schedule = getSelectedOrWarn(scheduleList, "darbo dieną");
        if (schedule == null) return;
        if (!FxUtils.showConfirmation("Ištrinti darbo dieną?", "Ar tikrai norite ištrinti \"" + schedule + "\"?")) return;
        reloadAfter(hibernate.delete(schedule), "Darbo dienos ištrinti nepavyko.");
    }

    private boolean trySaveFormToSchedule(WorkSchedule schedule) {
        List<String> errors = new ArrayList<>();
        DayOfWeek day = dayField.getValue();
        LocalTime start = readTime(startField, "Pradžia", true, errors);
        LocalTime end = readTime(endField, "Pabaiga", true, errors);
        LocalTime breakStart = readTime(breakStartField, "Pertraukos pradžia", false, errors);
        LocalTime breakEnd = readTime(breakEndField, "Pertraukos pabaiga", false, errors);
        Double maxPets = FxUtils.parseNumber(maxPetsField.getText());

        if (day == null) {
            errors.add("Diena privaloma.");
        } else if (isDayTaken(day, schedule.getId())) {
            errors.add("Šiai dienai grafikas jau yra.");
        }
        if (start != null && end != null && !start.isBefore(end)) {
            errors.add("Pradžia turi būti prieš pabaigą.");
        }
        if ((breakStart == null) != (breakEnd == null)) {
            errors.add("Nurodykite ir pertraukos pradžią, ir pabaigą.");
        } else if (breakStart != null && start != null && end != null
                && (!breakStart.isBefore(breakEnd) || breakStart.isBefore(start) || breakEnd.isAfter(end))) {
            errors.add("Pertrauka turi būti darbo valandų viduje.");
        }
        if (maxPets == null || maxPets < 1 || maxPets % 1 != 0) {
            errors.add("Max gyvūnų turi būti sveikas skaičius, didesnis už 0.");
        }
        if (FxUtils.showErrorsIfAny(errors)) return false;

        schedule.setDayOfWeek(day);
        schedule.setStartTime(start);
        schedule.setEndTime(end);
        schedule.setBreakStart(breakStart);
        schedule.setBreakEnd(breakEnd);
        schedule.setMaxPets(maxPets.intValue());
        return true;
    }

    private LocalTime readTime(TextField field, String label, boolean required, List<String> errors) {
        LocalTime time = FxUtils.parseTime(field.getText());
        if (time == null && (required || !FxUtils.isBlank(field.getText()))) {
            errors.add(label + " turi būti formatu HH:mm (pvz. 09:30).");
        }
        return time;
    }

    private boolean isDayTaken(DayOfWeek day, int scheduleId) {
        return scheduleList.getItems().stream()
                .anyMatch(s -> s.getDayOfWeek() == day && s.getId() != scheduleId);
    }

    @FXML
    public void createTimeOff() {
        User provider = getProviderOrWarn();
        if (provider == null) return;

        List<String> errors = new ArrayList<>();
        TimeOffType type = timeOffTypeField.getValue();
        if (type == null) errors.add("Tipas privalomas.");
        LocalDateTime start = FxUtils.readDateTime(timeOffStartDateField, timeOffStartTimeField, "Pradžios", errors);
        LocalDateTime end = FxUtils.readDateTime(timeOffEndDateField, timeOffEndTimeField, "Pabaigos", errors);
        if (start != null && end != null && !start.isBefore(end)) {
            errors.add("Pradžia turi būti prieš pabaigą.");
        }
        if (FxUtils.showErrorsIfAny(errors)) return;

        TimeOff timeOff = new TimeOff(0, provider, type, start, end, reasonField.getText().trim());
        reloadAfter(hibernate.create(timeOff), "Nedarbo laiko išsaugoti nepavyko.");
    }

    @FXML
    public void deleteTimeOff() {
        TimeOff timeOff = getSelectedOrWarn(timeOffList, "nedarbo laiką");
        if (timeOff == null) return;
        if (!FxUtils.showConfirmation("Ištrinti nedarbo laiką?", "Ar tikrai norite ištrinti \"" + timeOff + "\"?")) return;
        reloadAfter(hibernate.delete(timeOff), "Nedarbo laiko ištrinti nepavyko.");
    }

    private void fillScheduleForm(WorkSchedule schedule) {
        dayField.setValue(schedule.getDayOfWeek());
        startField.setText(formatTime(schedule.getStartTime()));
        endField.setText(formatTime(schedule.getEndTime()));
        breakStartField.setText(formatTime(schedule.getBreakStart()));
        breakEndField.setText(formatTime(schedule.getBreakEnd()));
        maxPetsField.setText(String.valueOf(schedule.getMaxPets()));
    }

    private void fillTimeOffForm(TimeOff timeOff) {
        timeOffTypeField.setValue(timeOff.getType());
        FxUtils.setDateTime(timeOffStartDateField, timeOffStartTimeField, timeOff.getStartTime());
        FxUtils.setDateTime(timeOffEndDateField, timeOffEndTimeField, timeOff.getEndTime());
        reasonField.setText(timeOff.getReason());
    }

    private String formatTime(LocalTime time) {
        return time == null ? "" : time.format(FxUtils.TIME);
    }

    @FXML
    public void clearScheduleForm() {
        scheduleList.getSelectionModel().clearSelection();
        dayField.setValue(null);
        startField.clear();
        endField.clear();
        breakStartField.clear();
        breakEndField.clear();
        maxPetsField.clear();
    }

    @FXML
    public void clearTimeOffForm() {
        timeOffList.getSelectionModel().clearSelection();
        timeOffTypeField.setValue(null);
        timeOffStartDateField.setValue(null);
        timeOffEndDateField.setValue(null);
        timeOffStartTimeField.setText("00:00");
        timeOffEndTimeField.setText("23:59");
        reasonField.clear();
    }

    private User getProviderOrWarn() {
        if (providerField.getValue() == null) {
            FxUtils.showWarning("Nepasirinktas teikėjas", "Pirmiausia pasirinkite paslaugų teikėją.");
        }
        return providerField.getValue();
    }

    private <T> T getSelectedOrWarn(ListView<T> list, String what) {
        T selected = list.getSelectionModel().getSelectedItem();
        if (selected == null) {
            FxUtils.showWarning("Niekas nepasirinkta", "Pirmiausia sąraše pasirinkite " + what + ".");
        }
        return selected;
    }

    private void reloadAfter(boolean success, String errorMessage) {
        if (!success) {
            FxUtils.showError("Veiksmas nepavyko", errorMessage);
        }
        loadSchedule();
        clearScheduleForm();
        clearTimeOffForm();
    }
}
