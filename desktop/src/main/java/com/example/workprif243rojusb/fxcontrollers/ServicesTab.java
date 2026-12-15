package com.example.workprif243rojusb.fxcontrollers;

import com.example.workprif243rojusb.HelloApplication;
import com.example.workprif243rojusb.hibernate.CustomHibernate;
import com.example.workprif243rojusb.model.*;
import com.example.workprif243rojusb.model.enums.*;
import com.example.workprif243rojusb.utils.FxUtils;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;

public class ServicesTab {

    @FXML private ListView<Service> servicesList;
    @FXML private TextField serviceTitleField;
    @FXML private TextArea serviceDescriptionField;
    @FXML private ComboBox<ServiceType> serviceTypeField;
    @FXML private TextField servicePriceField;
    @FXML private ComboBox<ServiceDuration> serviceDurationField;
    @FXML private CheckBox serviceAvailabilityCheck;
    @FXML private CheckBox serviceInactiveCheck;
    @FXML private ListView<PetSpecies> serviceSpeciesList;
    @FXML private ListView<PetSize> serviceSizesList;
    @FXML private ComboBox<ServiceLocation> serviceLocationField;
    @FXML private ListView<Reservation> serviceReservationsList;
    @FXML private ListView<Employee> serviceAssignedEmployeesList;
    @FXML private ListView<Employee> serviceCompanyEmployeeList;
    @FXML private ComboBox<Company> serviceCompanyFilterSelect;
    @FXML private ComboBox<ServiceType> serviceTypeFilterSelect;

    private final CustomHibernate hibernate = new CustomHibernate(HelloApplication.entityManagerFactory);
    private List<Service> allServices = new ArrayList<>();
    private List<Employee> allEmployees = new ArrayList<>();
    private User currentUser;
    private Company editingCompany;

    @FXML
    public void initialize() {
        serviceTypeField.getItems().setAll(ServiceType.values());
        serviceDurationField.getItems().setAll(ServiceDuration.values());
        serviceTypeFilterSelect.getItems().setAll(ServiceType.values());
        serviceCompanyEmployeeList.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        serviceAssignedEmployeesList.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        serviceCompanyEmployeeList.setPlaceholder(new Label("Įmonė neturi darbuotojų"));
        serviceAssignedEmployeesList.setPlaceholder(new Label("Niekas nepriskirtas"));
        serviceSpeciesList.getItems().setAll(PetSpecies.values());
        serviceSpeciesList.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        serviceSizesList.getItems().setAll(PetSize.values());
        serviceSizesList.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        serviceLocationField.getItems().setAll(ServiceLocation.values());
        serviceReservationsList.setPlaceholder(new Label("Rezervacijų nėra"));
    }

    public void setCurrentUser(User user) {
        currentUser = user;
        editingCompany = ownCompany();
        boolean isCompanyUser = ownCompany() != null;
        serviceCompanyFilterSelect.setVisible(!isCompanyUser);
        serviceCompanyFilterSelect.setManaged(!isCompanyUser);
    }

    public void refresh() {
        serviceCompanyFilterSelect.getItems().setAll(hibernate.getAll(Company.class));
        allEmployees = hibernate.getAll(Employee.class);
        refreshCompanyEmployees();
        reloadServices();
    }

    private void reloadServices() {
        allServices = hibernate.getAll(Service.class);
        filterServices();
    }

    @FXML
    public void filterServices() {
        Company company = ownCompany() != null ? ownCompany() : serviceCompanyFilterSelect.getValue();
        ServiceType type = serviceTypeFilterSelect.getValue();
        servicesList.getItems().setAll(allServices.stream()
                .filter(s -> company == null || (s.getCompany() != null && s.getCompany().getId() == company.getId()))
                .filter(s -> type == null || s.getServiceType() == type)
                .toList());
    }

    @FXML
    public void clearServiceFilters() {
        serviceCompanyFilterSelect.setValue(null);
        serviceTypeFilterSelect.setValue(null);
        filterServices();
    }

    @FXML
    public void setForUpdate() {
        Service selected = servicesList.getSelectionModel().getSelectedItem();
        if (selected != null) fillServiceForm(selected);
    }

    private void fillServiceForm(Service service) {
        serviceTitleField.setText(service.getTitle());
        serviceDescriptionField.setText(service.getDescription());
        serviceTypeField.setValue(service.getServiceType());
        servicePriceField.setText(String.valueOf(service.getPrice()));
        serviceDurationField.setValue(service.getServiceDuration());
        serviceAvailabilityCheck.setSelected(service.isTemporarilyUnavailable());
        editingCompany = ownCompany() != null ? ownCompany() : service.getCompany();
        serviceAssignedEmployeesList.getItems().setAll(service.getAssignedCaregivers());
        serviceInactiveCheck.setSelected(service.isInactive());
        serviceSpeciesList.getSelectionModel().clearSelection();
        service.getPetSpecies().forEach(serviceSpeciesList.getSelectionModel()::select);
        serviceSizesList.getSelectionModel().clearSelection();
        service.getPetSizes().forEach(serviceSizesList.getSelectionModel()::select);
        serviceLocationField.setValue(service.getLocation());
        serviceReservationsList.getItems().setAll(hibernate.getReservationsByService(service).stream()
                .sorted(Comparator.comparing(Reservation::getStartTime).reversed())
                .toList());
        refreshCompanyEmployees();
    }

    private Company ownCompany() {
        if (currentUser instanceof Company company) return company;
        if (currentUser instanceof Employee employee) return employee.getCompany();
        return null;
    }

    private boolean belongsTo(Employee employee, Company company) {
        return company != null && employee.getCompany() != null && employee.getCompany().getId() == company.getId();
    }

    private boolean isAssigned(Employee employee) {
        return serviceAssignedEmployeesList.getItems().stream().anyMatch(e -> e.getId() == employee.getId());
    }

    private void refreshCompanyEmployees() {
        serviceCompanyEmployeeList.getItems().setAll(allEmployees.stream()
                .filter(e -> belongsTo(e, editingCompany))
                .toList());
    }

    @FXML
    public void assignSelectedEmployees() {
        List<Employee> selected = new ArrayList<>(serviceCompanyEmployeeList.getSelectionModel().getSelectedItems());
        if (selected.isEmpty()) {
            FxUtils.showWarning("Nepasirinktas darbuotojas", "Viršutiniame sąraše pažymėkite darbuotoją, kurį norite priskirti.");
            return;
        }
        selected.stream().filter(e -> !isAssigned(e)).forEach(serviceAssignedEmployeesList.getItems()::add);
        serviceCompanyEmployeeList.getSelectionModel().clearSelection();
    }

    @FXML
    public void unassignSelectedEmployees() {
        List<Employee> selected = new ArrayList<>(serviceAssignedEmployeesList.getSelectionModel().getSelectedItems());
        if (selected.isEmpty()) {
            FxUtils.showWarning("Nepasirinktas darbuotojas", "Apatiniame sąraše pažymėkite darbuotoją, kurį norite pašalinti.");
            return;
        }
        serviceAssignedEmployeesList.getItems().removeAll(selected);
        serviceAssignedEmployeesList.getSelectionModel().clearSelection();
    }

    private void clearInputs() {
        serviceTitleField.clear();
        serviceDescriptionField.clear();
        serviceTypeField.setValue(null);
        servicePriceField.clear();
        serviceDurationField.setValue(null);
        serviceAvailabilityCheck.setSelected(false);
        serviceInactiveCheck.setSelected(false);
        serviceSpeciesList.getSelectionModel().clearSelection();
        serviceSizesList.getSelectionModel().clearSelection();
        serviceLocationField.setValue(null);
        serviceReservationsList.getItems().clear();
        editingCompany = ownCompany();
        serviceAssignedEmployeesList.getItems().clear();
        refreshCompanyEmployees();
        servicesList.getSelectionModel().clearSelection();
    }

    private boolean fillServiceFromForm(Service service) {
        List<String> errors = new ArrayList<>();

        String title = serviceTitleField.getText().trim();
        String description = serviceDescriptionField.getText();
        ServiceType serviceType = serviceTypeField.getValue();
        ServiceDuration serviceDuration = serviceDurationField.getValue();
        ServiceLocation location = serviceLocationField.getValue();

        if (FxUtils.isBlank(title)) errors.add("Paslaugos pavadinimas privalomas.");
        if (serviceType == null) errors.add("Pasirinkite paslaugos tipą.");
        if (serviceDuration == null) errors.add("Pasirinkite paslaugos trukmę.");
        if (editingCompany == null) errors.add("Paslaugą gali sukurti tik įmonės vadovas (prisijunkite kaip įmonė).");
        if (serviceSpeciesList.getSelectionModel().getSelectedItems().isEmpty()) errors.add("Pasirinkite, kokiems gyvūnams teikiama paslauga.");
        if (serviceSizesList.getSelectionModel().getSelectedItems().isEmpty()) errors.add("Pasirinkite, kokio dydžio gyvūnams teikiama paslauga.");
        if (location == null) errors.add("Pasirinkite paslaugos teikimo vietą.");

        float price = 0;
        String priceText = servicePriceField.getText();

        if (FxUtils.isBlank(priceText)) {
            errors.add("Kaina privaloma.");
        } else {
            try {
                price = Float.parseFloat(priceText.trim().replace(',', '.'));
                if (price <= 0) errors.add("Kaina turi būti didesnė už 0.");
            } catch (NumberFormatException e) {
                errors.add("Kaina turi būti skaičius (pvz. 12.50).");
            }
        }

        if (!errors.isEmpty()) {
            FxUtils.showError("Neteisingai užpildyta forma", String.join("\n", errors));
            return false;
        }

        service.setTitle(title);
        service.setDescription(description);
        service.setServiceType(serviceType);
        service.setPrice(price);
        service.setServiceDuration(serviceDuration);
        service.setTemporarilyUnavailable(serviceAvailabilityCheck.isSelected());
        service.setInactive(serviceInactiveCheck.isSelected());
        service.setPetSpecies(new HashSet<>(serviceSpeciesList.getSelectionModel().getSelectedItems()));
        service.setPetSizes(new HashSet<>(serviceSizesList.getSelectionModel().getSelectedItems()));
        service.setLocation(location);
        service.setCompany(editingCompany);
        service.setAssignedCaregivers(new ArrayList<>(serviceAssignedEmployeesList.getItems()));
        return true;
    }

    @FXML
    public void createNewService() {
        Service service = new Service();
        if (!fillServiceFromForm(service)) return;

        if (hibernate.create(service)) {
            FxUtils.showInfo("Paslauga sukurta", "Paslauga \"" + service.getTitle() + "\" išsaugota.");
            reloadServices();
            clearInputs();
        } else {
            FxUtils.showError("Nepavyko išsaugoti", "Paslaugos išsaugoti duomenų bazėje nepavyko.");
        }
    }

    @FXML
    public void updateService() {
        Service selected = servicesList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            FxUtils.showWarning("Nepasirinkta paslauga", "Pirmiausia sąraše pasirinkite paslaugą, kurią norite atnaujinti.");
            return;
        }

        Service service = hibernate.getEntityById(Service.class, selected.getId());
        if (service == null) {
            FxUtils.showError("Paslauga nerasta", "Paslauga nebeegzistuoja duomenų bazėje.");
            reloadServices();
            return;
        }

        if (!fillServiceFromForm(service)) return;

        if (hibernate.update(service)) {
            FxUtils.showInfo("Paslauga atnaujinta", "Paslauga \"" + service.getTitle() + "\" atnaujinta.");
            reloadServices();
            clearInputs();
        } else {
            FxUtils.showError("Nepavyko atnaujinti", "Paslaugos atnaujinti duomenų bazėje nepavyko.");
        }
    }

    @FXML
    public void deleteService() {
        Service service = servicesList.getSelectionModel().getSelectedItem();
        if (service == null) {
            FxUtils.showWarning("Nepasirinkta paslauga", "Pirmiausia sąraše pasirinkite paslaugą, kurią norite ištrinti.");
            return;
        }
        int reservationCount = hibernate.getReservationsByService(service).size();
        if (reservationCount > 0) {
            markServiceInactive(service, reservationCount);
        } else if (FxUtils.showConfirmation("Ištrinti paslaugą?", "Ar tikrai norite ištrinti \"" + service.getTitle() + "\"?")
                && !hibernate.delete(service)) {
            FxUtils.showError("Nepavyko ištrinti", "Paslaugos ištrinti nepavyko.");
        }
        reloadServices();
        clearInputs();
    }

    private void markServiceInactive(Service service, int reservationCount) {
        if (service.isInactive()) {
            FxUtils.showInfo("Paslauga jau neaktyvi", "Paslauga turi rezervacijų, todėl jos ištrinti negalima.");
            return;
        }
        if (!FxUtils.showConfirmation("Paslaugos ištrinti negalima",
                "Paslauga turi rezervacijų (" + reservationCount + "), todėl ji bus tik pažymėta kaip neaktyvi. Tęsti?")) {
            return;
        }
        service.setInactive(true);
        if (!hibernate.update(service)) {
            FxUtils.showError("Nepavyko atnaujinti", "Paslaugos pažymėti neaktyvia nepavyko.");
        }
    }
}
