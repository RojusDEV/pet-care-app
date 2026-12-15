package com.example.workprif243rojusb.fxcontrollers;

import com.example.workprif243rojusb.HelloApplication;
import com.example.workprif243rojusb.hibernate.CustomHibernate;
import com.example.workprif243rojusb.hibernate.GenericHibernate;
import com.example.workprif243rojusb.model.*;
import com.example.workprif243rojusb.model.enums.*;
import com.example.workprif243rojusb.utils.FxUtils;
import javafx.event.ActionEvent;
import javafx.fxml.Initializable;

import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;


import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.ResourceBundle;

public class MainForm implements Initializable {

    public Tab servicesTab;
    public ListView<Service> servicesList;
    public TextField serviceTitleField;
    public TextArea serviceDescriptionField;
    public ComboBox<ServiceType> serviceTypeField;
    public TextField servicePriceField;
    public ComboBox<ServiceDuration> serviceDurationField;
    public CheckBox serviceAvailabilityCheck;
    public CheckBox serviceInactiveCheck;
    public ListView<PetSpecies> serviceSpeciesList;
    public ListView<PetSize> serviceSizesList;
    public ComboBox<ServiceLocation> serviceLocationField;
    public ListView<Reservation> serviceReservationsList;
    public ListView<Employee> serviceAssignedEmployeesList;
    public ListView<Employee> serviceCompanyEmployeeList;
    public ComboBox<Company> serviceCompanyFilterSelect;
    public ComboBox<ServiceType> serviceTypeFilterSelect;
    public Pane servicesFilterPane;
    public TableView<User> usersAdminTable;
    public TableColumn<User, Integer> idCol;
    public TableColumn<User, String> usernameCol;
    public TableColumn<User, String> typeCol;
    public TableColumn<User, String> nameCol;
    public TableColumn<User, String> surnameCol;
    public TableColumn<User, String> dateCreatedCol;
    public TableColumn<User, String> dateModifiedCol;
    public TableColumn<User, Boolean> activeCol;
    public TableColumn<User, Boolean> blockedCol;
    public ListView<User> userList;
    public Tab userTab;
    public Tab reservationsTab;
    public Tab petsTab;
    public Tab messagesTab;
    public PetsTab petsViewController;
    public ReservationsTab reservationsViewController;
    public MessagesTab messagesViewController;
    public Tab commentsTab;
    public CommentsTab commentsViewController;
    public Tab scheduleTab;
    public ScheduleTab scheduleViewController;
    public Button updateBtn;
    public Button createBtn;
    public Button deleteBtn;

    private final GenericHibernate genericHibernate = new GenericHibernate(HelloApplication.entityManagerFactory);
    private CustomHibernate customHibernate;
    private List<Service> allServices = new ArrayList<>();
    private List<Employee> allEmployees = new ArrayList<>();
    private User currentUser;
    private Company editingCompany;


    public void setForUpdate(MouseEvent mouseEvent) {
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
        serviceReservationsList.getItems().setAll(customHibernate.getReservationsByService(service).stream()
                .sorted(Comparator.comparing(Reservation::getStartTime).reversed())
                .toList());
        refreshCompanyEmployees();
    }

    public void setCurrentUser(User user) {
        currentUser = user;
        commentsViewController.setCurrentUser(user);
        reservationsViewController.setCurrentUser(user);
        messagesViewController.setCurrentUser(user);
        scheduleViewController.setCurrentUser(user);
        if (!user.isAdmin()) {
            userTab.getTabPane().getTabs().removeAll(userTab, petsTab);
        }
        editingCompany = ownCompany();
        boolean isCompanyUser = ownCompany() != null;
        serviceCompanyFilterSelect.setVisible(!isCompanyUser);
        serviceCompanyFilterSelect.setManaged(!isCompanyUser);
        loadInfo();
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

    public void assignSelectedEmployees() {
        List<Employee> selected = new ArrayList<>(serviceCompanyEmployeeList.getSelectionModel().getSelectedItems());
        if (selected.isEmpty()) {
            FxUtils.showWarning("Nepasirinktas darbuotojas", "Viršutiniame sąraše pažymėkite darbuotoją, kurį norite priskirti.");
            return;
        }
        selected.stream().filter(e -> !isAssigned(e)).forEach(serviceAssignedEmployeesList.getItems()::add);
        serviceCompanyEmployeeList.getSelectionModel().clearSelection();
    }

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

    public void createNewService(ActionEvent actionEvent) {
        Service service = new Service();
        if (!fillServiceFromForm(service)) return;

        if (genericHibernate.create(service)) {
            FxUtils.showInfo("Paslauga sukurta", "Paslauga \"" + service.getTitle() + "\" išsaugota.");
            refresh();
            clearInputs();
        } else {
            FxUtils.showError("Nepavyko išsaugoti", "Paslaugos išsaugoti duomenų bazėje nepavyko.");
        }
    }

    public void updateService(ActionEvent actionEvent) {
        Service selected = servicesList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            FxUtils.showWarning("Nepasirinkta paslauga", "Pirmiausia sąraše pasirinkite paslaugą, kurią norite atnaujinti.");
            return;
        }

        Service service = genericHibernate.getEntityById(Service.class, selected.getId());
        if (service == null) {
            FxUtils.showError("Paslauga nerasta", "Paslauga nebeegzistuoja duomenų bazėje.");
            refresh();
            return;
        }

        if (!fillServiceFromForm(service)) return;

        if (genericHibernate.update(service)) {
            FxUtils.showInfo("Paslauga atnaujinta", "Paslauga \"" + service.getTitle() + "\" atnaujinta.");
            refresh();
            clearInputs();
        } else {
            FxUtils.showError("Nepavyko atnaujinti", "Paslaugos atnaujinti duomenų bazėje nepavyko.");
        }
    }

    public void deleteService() {
        Service service = servicesList.getSelectionModel().getSelectedItem();
        if (service == null) {
            FxUtils.showWarning("Nepasirinkta paslauga", "Pirmiausia sąraše pasirinkite paslaugą, kurią norite ištrinti.");
            return;
        }
        int reservationCount = customHibernate.getReservationsByService(service).size();
        if (reservationCount > 0) {
            markServiceInactive(service, reservationCount);
        } else if (FxUtils.showConfirmation("Ištrinti paslaugą?", "Ar tikrai norite ištrinti \"" + service.getTitle() + "\"?")
                && !genericHibernate.delete(service)) {
            FxUtils.showError("Nepavyko ištrinti", "Paslaugos ištrinti nepavyko.");
        }
        refresh();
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
        if (!genericHibernate.update(service)) {
            FxUtils.showError("Nepavyko atnaujinti", "Paslaugos pažymėti neaktyvia nepavyko.");
        }
    }

    private void refresh() {
        allServices = genericHibernate.getAll(Service.class);
        filterServices();
    }

    public void filterServices() {
        Company company = ownCompany() != null ? ownCompany() : serviceCompanyFilterSelect.getValue();
        ServiceType type = serviceTypeFilterSelect.getValue();
        servicesList.getItems().setAll(allServices.stream()
                .filter(s -> company == null || (s.getCompany() != null && s.getCompany().getId() == company.getId()))
                .filter(s -> type == null || s.getServiceType() == type)
                .toList());
    }

    public void clearServiceFilters() {
        serviceCompanyFilterSelect.setValue(null);
        serviceTypeFilterSelect.setValue(null);
        filterServices();
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        customHibernate = new CustomHibernate(HelloApplication.entityManagerFactory);
        setupUsersTable();
        refreshUsers();
        serviceTypeField.getItems().addAll(ServiceType.values());
        serviceDurationField.getItems().addAll(ServiceDuration.values());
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

    public void loadInfo() {
        if (isSelected(petsTab)) petsViewController.refresh();
        if (isSelected(reservationsTab)) reservationsViewController.refresh();
        if (isSelected(messagesTab)) messagesViewController.refresh();
        if (isSelected(commentsTab)) commentsViewController.refresh();
        if (isSelected(scheduleTab)) scheduleViewController.refresh();
        if (isSelected(servicesTab)) {
            serviceCompanyFilterSelect.getItems().setAll(genericHibernate.getAll(Company.class));
            allEmployees = genericHibernate.getAll(Employee.class);
            refreshCompanyEmployees();
            refresh();
        }
    }

    private boolean isSelected(Tab tab) {
        return tab != null && tab.isSelected();
    }

    private void setupUsersTable() {
        usersAdminTable.setEditable(true);

        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        usernameCol.setCellValueFactory(new PropertyValueFactory<>("username"));
        typeCol.setCellValueFactory(new PropertyValueFactory<>("userType"));
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        surnameCol.setCellValueFactory(new PropertyValueFactory<>("surname"));
        dateCreatedCol.setCellValueFactory(new PropertyValueFactory<>("dateCreated"));
        dateModifiedCol.setCellValueFactory(new PropertyValueFactory<>("dateModified"));
        activeCol.setCellValueFactory(new PropertyValueFactory<>("active"));
        blockedCol.setCellValueFactory(new PropertyValueFactory<>("blocked"));


        usersAdminTable.getSelectionModel().selectedItemProperty().addListener((obs, old, user) -> {
            if (user != null) userList.getSelectionModel().select(user);
        });
    }

    private void refreshUsers() {
        List<User> users = customHibernate.getAllUsers();
        userList.getItems().setAll(users);
        usersAdminTable.getItems().setAll(users);
    }

    public void openRegistration(ActionEvent actionEvent) throws IOException {
        RegistrationForm.openRegistration();
        refreshUsers();
    }

    public void updateUserByCredentials() throws IOException {
        User selectedUser = userList.getSelectionModel().getSelectedItem();
        if (selectedUser == null) {
            FxUtils.showWarning("Nepasirinktas vartotojas", "Pirmiausia sąraše pasirinkite vartotoją, kurį norite redaguoti.");
            return;
        }

        RegistrationForm.openForEdit(selectedUser);
        refreshUsers();
    }

    public void deleteUserByCredentials() {
        User selectedUser = userList.getSelectionModel().getSelectedItem();
        if (selectedUser == null) {
            FxUtils.showWarning("Nepasirinktas vartotojas", "Pirmiausia sąraše pasirinkite vartotoją, kurį norite ištrinti.");
            return;
        }
        if (!FxUtils.showConfirmation("Ištrinti vartotoją?",
                "Ar tikrai norite ištrinti vartotoją \"" + selectedUser.getUsername() + "\"?")) {
            return;
        }

        if (!genericHibernate.delete(selectedUser)) {
            FxUtils.showError("Nepavyko ištrinti", "Vartotojo ištrinti nepavyko.");
        }
        refreshUsers();
    }
}