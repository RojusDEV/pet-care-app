package com.example.workprif243rojusb.fxcontrollers;

import com.example.workprif243rojusb.utils.PasswordUtils;
import com.example.workprif243rojusb.HelloApplication;
import com.example.workprif243rojusb.hibernate.GenericHibernate;
import com.example.workprif243rojusb.model.*;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;

import com.example.workprif243rojusb.utils.FxUtils;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class RegistrationForm {

    @FXML private DatePicker vacationStartField;
    @FXML private DatePicker vacationEndField;
    @FXML private ToggleGroup userType;
    @FXML private RadioButton adminRadio, clientRadio, companyRadio, employeeRadio;

    @FXML private VBox accountBox;
    @FXML private VBox clientBox;
    @FXML private VBox employeeBox;
    @FXML private VBox companyBox;
    @FXML private VBox addressBox;

    @FXML private TextField usernameField, nameField, surnameField;
    @FXML private PasswordField passwordField;
    @FXML private CheckBox activeCheck, blockedCheck;

    @FXML private DatePicker bDateField;
    @FXML private TextField clientBankField;

    @FXML private DatePicker employmentDateField;
    @FXML private TextField tabNoField, employeeBankField;

    @FXML private TextField companyCodeField, websiteField;
    @FXML private TextArea descriptionField;

    @FXML private TextField streetField, address2Field, cityField, stateField, postalField, countryField;

    @FXML private Text titleText;
    @FXML private Button saveBtn;

    private User editedUser;

    private final GenericHibernate genericHibernate = new GenericHibernate(HelloApplication.entityManagerFactory);


    @FXML
    public void initialize() {
        for (VBox box : new VBox[]{clientBox, employeeBox, companyBox, addressBox}) {
            box.managedProperty().bind(box.visibleProperty());
        }
        showRelatedFields();
    }

    @FXML
    public void showRelatedFields() {
        boolean client   = clientRadio.isSelected();
        boolean company  = companyRadio.isSelected();
        boolean employee = employeeRadio.isSelected();

        clientBox.setVisible(client);
        employeeBox.setVisible(employee);
        companyBox.setVisible(company);
        addressBox.setVisible(client || company);
    }

    private List<String> validateInput() {
        List<String> errors = new ArrayList<>();

        if (FxUtils.isBlank(usernameField.getText())) errors.add("Vartotojo vardas privalomas.");
        else if (usernameField.getText().trim().length() < 3) errors.add("Vartotojo vardas turi būti bent 3 simbolių.");

        boolean passwordBlank = FxUtils.isBlank(passwordField.getText());
        if (passwordBlank && editedUser == null) errors.add("Slaptažodis privalomas.");
        else if (!passwordBlank && passwordField.getText().length() < 4) errors.add("Slaptažodis turi būti bent 4 simbolių.");

        if (FxUtils.isBlank(nameField.getText())) errors.add("Vardas privalomas.");
        if (FxUtils.isBlank(surnameField.getText())) errors.add("Pavardė privaloma.");

        if (clientRadio.isSelected()) {
            if (bDateField.getValue() == null) errors.add("Gimimo data privaloma.");
            else if (bDateField.getValue().isAfter(LocalDate.now())) errors.add("Gimimo data negali būti ateityje.");
        }

        if (companyRadio.isSelected()) {
            if (FxUtils.isBlank(companyCodeField.getText())) errors.add("Įmonės kodas privalomas.");
            else if (!companyCodeField.getText().trim().matches("\\d+")) errors.add("Įmonės kodas turi būti sudarytas tik iš skaitmenų.");
        }

        if (employeeRadio.isSelected()) {
            if (employmentDateField.getValue() == null) errors.add("Įdarbinimo data privaloma.");
            if (FxUtils.isBlank(tabNoField.getText())) errors.add("Darbuotojo numeris privalomas.");
            LocalDate vStart = vacationStartField.getValue();
            LocalDate vEnd = vacationEndField.getValue();
            if ((vStart == null) != (vEnd == null)) errors.add("Nurodykite ir atostogų pradžią, ir pabaigą.");
            else if (vStart != null && vEnd.isBefore(vStart)) errors.add("Atostogų pabaiga negali būti anksčiau nei pradžia.");
        }

        if (clientRadio.isSelected() || companyRadio.isSelected()) {
            if (FxUtils.isBlank(streetField.getText())) errors.add("Gatvės adresas privalomas.");
            if (FxUtils.isBlank(cityField.getText())) errors.add("Miestas privalomas.");
            if (FxUtils.isBlank(countryField.getText())) errors.add("Šalis privaloma.");
        }

        return errors;
    }

    @FXML
    public void saveUser() {
        List<String> errors = validateInput();
        if (!errors.isEmpty()) {
            FxUtils.showError("Neteisingai užpildyta forma", String.join("\n", errors));
            return;
        }

        boolean editing = editedUser != null;
        User user = editing ? editedUser : newUserOfSelectedType();
        fillUserFromForm(user, editing);

        boolean ok = editing ? genericHibernate.update(user) : genericHibernate.create(user);
        if (ok) {
            FxUtils.showInfo(editing ? "Vartotojas atnaujintas" : "Vartotojas sukurtas",
                    "Vartotojas \"" + user.getUsername() + "\" sėkmingai išsaugotas.");
            ((Stage) usernameField.getScene().getWindow()).close();
        } else {
            FxUtils.showError("Nepavyko išsaugoti",
                    "Vartotojo išsaugoti nepavyko. Galbūt toks vartotojo vardas jau užimtas.");
        }
    }

    private User newUserOfSelectedType() {
        User user;
        if (clientRadio.isSelected()) user = new Client();
        else if (companyRadio.isSelected()) user = new Company();
        else if (employeeRadio.isSelected()) user = new Employee();
        else user = new User();

        user.setAdmin(adminRadio.isSelected());
        user.setDateCreated(LocalDateTime.now());
        return user;
    }

    private void fillUserFromForm(User user, boolean editing) {
        user.setUsername(usernameField.getText().trim());
        user.setName(nameField.getText().trim());
        user.setSurname(surnameField.getText().trim());
        user.setActive(activeCheck.isSelected());
        user.setBlocked(blockedCheck.isSelected());

        if (!FxUtils.isBlank(passwordField.getText())) user.setPassword(PasswordUtils.hash(passwordField.getText()));
        if (editing) user.setDateModified(LocalDateTime.now());

        switch (user) {
            case Client client -> {
                client.setBirthDate(bDateField.getValue());
                client.setBankAccount(clientBankField.getText());
                client.setAddress(readAddress(client.getAddress()));
            }
            case Company company -> {
                company.setCompanyCode(companyCodeField.getText().trim());
                company.setWebsite(websiteField.getText());
                company.setDescription(descriptionField.getText());
                company.setAddress(readAddress(company.getAddress()));
            }
            case Employee employee -> {
                employee.setEmploymentDate(employmentDateField.getValue());
                employee.setTabNo(tabNoField.getText().trim());
                employee.setBankAccount(employeeBankField.getText());
                employee.setVacationStart(vacationStartField.getValue());
                employee.setVacationEnd(vacationEndField.getValue());
            }
            default -> { }
        }
    }

    static void openRegistration() throws IOException {
        showWindow(null);
    }

    static void openForEdit(User user) throws IOException {
        showWindow(user);
    }

    private static void showWindow(User user) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("registrationForm.fxml"));
        Parent parent = fxmlLoader.load();

        if (user != null) {
            RegistrationForm registrationForm = fxmlLoader.getController();
            registrationForm.setData(user);
        }

        Stage stage = new Stage();
        stage.setTitle(user == null ? "Registration" : "Edit user");
        stage.setScene(new Scene(parent));
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.showAndWait();
    }

    private Address readAddress(Address existing) {
        Address address = existing != null ? existing : new Address();
        address.setStreetAddressLine1(streetField.getText());
        address.setStreetAddressLine2(address2Field.getText());
        address.setCity(cityField.getText());
        address.setStateOrProvince(stateField.getText());
        address.setPostalCode(postalField.getText());
        address.setCountry(countryField.getText());
        return address;
    }


    private void fillAddress(Address address) {
        if (address == null) return;
        streetField.setText(address.getStreetAddressLine1());
        address2Field.setText(address.getStreetAddressLine2());
        cityField.setText(address.getCity());
        stateField.setText(address.getStateOrProvince());
        postalField.setText(address.getPostalCode());
        countryField.setText(address.getCountry());
    }

    private void setData(User user) {
        if (user != null) {
            editedUser = user;
            titleText.setText("Edit user");
            saveBtn.setText("Update");
            passwordField.setPromptText("Palikite tuščią, jei nekeičiate");

            usernameField.setText(user.getUsername());
            nameField.setText(user.getName());
            surnameField.setText(user.getSurname());
            activeCheck.setSelected(user.isActive());
            blockedCheck.setSelected(user.isBlocked());
            switch (user) {
                case Client client -> {
                    clientRadio.setSelected(true);
                    bDateField.setValue(client.getBirthDate());
                    clientBankField.setText(client.getBankAccount());
                    fillAddress(client.getAddress());
                }
                case Company company -> {
                    companyRadio.setSelected(true);
                    companyCodeField.setText(company.getCompanyCode());
                    websiteField.setText(company.getWebsite());
                    descriptionField.setText(company.getDescription());
                    fillAddress(company.getAddress());
                }
                case Employee employee -> {
                    employeeRadio.setSelected(true);
                    employmentDateField.setValue(employee.getEmploymentDate());
                    employeeBankField.setText(employee.getBankAccount());
                    tabNoField.setText(employee.getTabNo());
                    vacationStartField.setValue(employee.getVacationStart());
                    vacationEndField.setValue(employee.getVacationEnd());
                }
                default -> adminRadio.setSelected(true);
            }

            disableRadioButtons();
        }
        showRelatedFields();
    }

    private void disableRadioButtons() {
        for (Toggle t : userType.getToggles()) {
            ((RadioButton) t).setDisable(true);
        }
    }
}
