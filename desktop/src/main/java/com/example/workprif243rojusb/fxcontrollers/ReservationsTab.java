package com.example.workprif243rojusb.fxcontrollers;

import com.example.workprif243rojusb.HelloApplication;
import com.example.workprif243rojusb.hibernate.CustomHibernate;
import com.example.workprif243rojusb.model.*;
import com.example.workprif243rojusb.model.enums.*;
import com.example.workprif243rojusb.utils.FxUtils;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class ReservationsTab {

    @FXML private ComboBox<Client> clientFilter;
    @FXML private ComboBox<ReservationStatus> statusFilter;
    @FXML private TableView<Reservation> reservationTable;
    @FXML private TableColumn<Reservation, String> idCol, clientCol, petCol, serviceCol, caregiverCol, startCol, endCol, priceCol, statusCol, actualStartCol, actualEndCol;

    @FXML private ComboBox<Client> clientField;
    @FXML private ComboBox<Pet> petField;
    @FXML private ComboBox<Service> serviceField;
    @FXML private ComboBox<Employee> caregiverField;
    @FXML private DatePicker startDateField, endDateField;
    @FXML private TextField startTimeField, endTimeField, priceField;
    @FXML private ComboBox<ReservationStatus> statusField;
    @FXML private TextArea notesField;

    private final CustomHibernate hibernate = new CustomHibernate(HelloApplication.entityManagerFactory);
    private List<Employee> allEmployees = new ArrayList<>();
    @Setter
    private User currentUser;

    @FXML
    public void initialize() {
        statusFilter.getItems().setAll(ReservationStatus.values());
        statusField.getItems().setAll(ReservationStatus.values());
        statusField.setValue(ReservationStatus.CREATED);

        column(idCol, Reservation::getId);
        column(clientCol, Reservation::getClient);
        column(petCol, Reservation::getPet);
        column(serviceCol, r -> r.getService() == null ? null : r.getService().getTitle());
        column(caregiverCol, Reservation::getCaregiver);
        column(startCol, Reservation::getStartTime);
        column(endCol, Reservation::getEndTime);
        column(priceCol, r -> String.format("%.2f", r.getPrice()));
        column(statusCol, Reservation::getStatus);
        column(actualStartCol, Reservation::getActualStart);
        column(actualEndCol, Reservation::getActualEnd);

        clientField.valueProperty().addListener((obs, old, client) -> loadPetsOf(client));
        serviceField.valueProperty().addListener((obs, old, service) -> loadCaregiversOf(service));
        reservationTable.getSelectionModel().selectedItemProperty().addListener((obs, old, r) -> fillForm(r));
    }

    private void column(TableColumn<Reservation, String> col, Function<Reservation, Object> value) {
        col.setCellValueFactory(c -> new SimpleStringProperty(FxUtils.text(value.apply(c.getValue()))));
    }

    public void refresh() {
        List<Client> clients = hibernate.getAll(Client.class);
        clientFilter.getItems().setAll(clients);
        clientField.getItems().setAll(clients);
        allEmployees = hibernate.getAll(Employee.class);
        serviceField.getItems().setAll(hibernate.getAll(Service.class).stream()
                .filter(s -> !(currentUser instanceof Company) || (s.getCompany() != null && s.getCompany().getId() == currentUser.getId()))
                .toList());
        loadCaregiversOf(serviceField.getValue());
        loadReservations();
    }

    @FXML
    public void loadReservations() {
        reservationTable.getItems().setAll(hibernate.getFilteredReservations(clientFilter.getValue(), statusFilter.getValue()).stream()
                .filter(this::canSee)
                .toList());
    }

    @FXML
    public void showAllReservations() {
        clientFilter.setValue(null);
        statusFilter.setValue(null);
        loadReservations();
    }

    private boolean canSee(Reservation reservation) {
        if (currentUser == null || currentUser.isAdmin()) return true;
        if (currentUser instanceof Company) {
            Company company = reservation.getService().getCompany();
            return company != null && company.getId() == currentUser.getId();
        }
        if (currentUser instanceof Employee) {
            return reservation.getCaregiver() != null && reservation.getCaregiver().getId() == currentUser.getId();
        }
        return false;
    }

    private void loadPetsOf(Client client) {
        petField.setValue(null);
        petField.getItems().clear();
        if (client != null) petField.getItems().setAll(hibernate.getPetsByOwner(client));
    }

    private void loadCaregiversOf(Service service) {
        caregiverField.setValue(null);
        boolean hasAssigned = service != null && !service.getAssignedCaregivers().isEmpty();
        caregiverField.getItems().setAll(hasAssigned ? service.getAssignedCaregivers() : allEmployees);
        if (service != null && FxUtils.isBlank(priceField.getText())) priceField.setText(String.valueOf(service.getPrice()));
    }

    private void fillForm(Reservation r) {
        if (r == null) return;
        FxUtils.selectById(clientField, r.getClient(), User::getId);
        FxUtils.selectById(petField, r.getPet(), Pet::getId);
        FxUtils.selectById(serviceField, r.getService(), Service::getId);
        FxUtils.selectById(caregiverField, r.getCaregiver(), User::getId);
        FxUtils.setDateTime(startDateField, startTimeField, r.getStartTime());
        FxUtils.setDateTime(endDateField, endTimeField, r.getEndTime());
        priceField.setText(String.valueOf(r.getPrice()));
        statusField.setValue(r.getStatus());
        notesField.setText(r.getClientNotes());
    }

    @FXML
    public void clearForm() {
        reservationTable.getSelectionModel().clearSelection();
        clientField.setValue(null);
        serviceField.setValue(null);
        startDateField.setValue(null);
        startTimeField.clear();
        endDateField.setValue(null);
        endTimeField.clear();
        priceField.clear();
        statusField.setValue(ReservationStatus.CREATED);
        notesField.clear();
    }

    private boolean fillReservationFromForm(Reservation reservation, boolean creating) {
        List<String> errors = new ArrayList<>();

        Client client = clientField.getValue();
        Pet pet = petField.getValue();
        Service service = serviceField.getValue();

        if (client == null) errors.add("Pasirinkite klientą.");
        if (pet == null) errors.add("Pasirinkite augintinį.");
        if (service == null) errors.add("Pasirinkite paslaugą.");
        if (statusField.getValue() == null) errors.add("Pasirinkite būseną.");

        LocalDateTime start = FxUtils.readDateTime(startDateField, startTimeField, "Pradžios", errors);
        LocalDateTime end = FxUtils.readDateTime(endDateField, endTimeField, "Pabaigos", errors);
        if (start != null && end != null && !end.isAfter(start)) errors.add("Pabaiga turi būti vėliau nei pradžia.");

        Double price = FxUtils.parseNumber(priceField.getText());
        if (price == null || price < 0) errors.add("Kaina turi būti neneigiamas skaičius (pvz. 25.00).");

        if (creating && service != null && service.isTemporarilyUnavailable()) errors.add("Paslauga laikinai neteikiama.");
        if (creating && service != null && service.isInactive()) errors.add("Paslauga neaktyvi.");
        if (creating && service != null && pet != null && !service.getPetSpecies().isEmpty()
                && !service.getPetSpecies().contains(pet.getSpecies())) errors.add("Ši paslauga augintinio rūšiai neteikiama.");
        if (creating && pet != null && !pet.isActive()) errors.add("Augintinis pažymėtas kaip neaktyvus.");

        ReservationStatus status = statusField.getValue();
        if (creating && status != null && status != ReservationStatus.CREATED) errors.add("Nauja rezervacija turi būti CREATED būsenos.");
        if (!creating && status != null && status != reservation.getStatus() && !reservation.getStatus().canChangeTo(status)) {
            errors.add("Būsenos " + reservation.getStatus() + " negalima pakeisti į " + status + ".");
        }

        if (FxUtils.showErrorsIfAny(errors)) return false;

        if (status != reservation.getStatus() && status == ReservationStatus.IN_PROGRESS) reservation.setActualStart(LocalDateTime.now());
        if (status != reservation.getStatus() && status == ReservationStatus.COMPLETED) reservation.setActualEnd(LocalDateTime.now());

        reservation.setClient(client);
        reservation.setPet(pet);
        reservation.setService(service);
        reservation.setCaregiver(caregiverField.getValue());
        reservation.setStartTime(start);
        reservation.setEndTime(end);
        reservation.setPrice(price.floatValue());
        reservation.setStatus(statusField.getValue());
        reservation.setClientNotes(notesField.getText());
        return true;
    }

    @FXML
    public void createReservation() {
        Reservation reservation = new Reservation();
        if (!fillReservationFromForm(reservation, true)) return;
        reservation.setDateCreated(LocalDateTime.now());

        if (hibernate.create(reservation)) {
            FxUtils.showInfo("Rezervacija sukurta", "Rezervacija augintiniui \"" + reservation.getPet().getName() + "\" išsaugota.");
            loadReservations();
            clearForm();
        } else {
            FxUtils.showError("Nepavyko išsaugoti", "Rezervacijos išsaugoti duomenų bazėje nepavyko.");
        }
    }

    @FXML
    public void updateReservation() {
        Reservation selected = reservationTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            FxUtils.showWarning("Nepasirinkta rezervacija", "Pirmiausia lentelėje pasirinkite rezervaciją, kurią norite atnaujinti.");
            return;
        }
        Reservation reservation = hibernate.getEntityById(Reservation.class, selected.getId());
        if (reservation == null) {
            FxUtils.showError("Rezervacija nerasta", "Rezervacija nebeegzistuoja duomenų bazėje.");
            loadReservations();
            return;
        }
        if (!fillReservationFromForm(reservation, false)) return;

        if (hibernate.update(reservation)) {
            FxUtils.showInfo("Rezervacija atnaujinta", "Rezervacija #" + reservation.getId() + " atnaujinta.");
            loadReservations();
            clearForm();
        } else {
            FxUtils.showError("Nepavyko atnaujinti", "Rezervacijos atnaujinti duomenų bazėje nepavyko.");
        }
    }

    @FXML
    public void deleteReservation() {
        Reservation reservation = reservationTable.getSelectionModel().getSelectedItem();
        if (reservation == null) {
            FxUtils.showWarning("Nepasirinkta rezervacija", "Pirmiausia lentelėje pasirinkite rezervaciją, kurią norite ištrinti.");
            return;
        }
        if (!FxUtils.showConfirmation("Ištrinti rezervaciją?",
                "Ar tikrai norite ištrinti rezervaciją #" + reservation.getId()
                        + "? Kartu bus ištrintos jos žinutės, atsiliepimai ir incidentai.")) return;

        if (!hibernate.delete(reservation)) {
            FxUtils.showError("Nepavyko ištrinti", "Rezervacijos ištrinti nepavyko.");
        }
        loadReservations();
        clearForm();
    }
}
