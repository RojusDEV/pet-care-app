package com.example.workprif243rojusb.fxcontrollers;

import com.example.workprif243rojusb.HelloApplication;
import com.example.workprif243rojusb.hibernate.CustomHibernate;
import com.example.workprif243rojusb.model.Client;
import com.example.workprif243rojusb.model.User;
import com.example.workprif243rojusb.utils.FxUtils;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginForm {
    public TextField usernameField;
    public TextField passwordField;

    public void validateAndLogin(ActionEvent actionEvent) throws IOException {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (FxUtils.isBlank(username) || FxUtils.isBlank(password)) {
            FxUtils.showWarning("Neužpildyti laukai", "Įveskite vartotojo vardą ir slaptažodį.");
            return;
        }

        CustomHibernate customHibernate = new CustomHibernate(HelloApplication.entityManagerFactory);
        User currentUser = customHibernate.getUserByCredentials(username.trim(), password);

        if (currentUser == null) {
            FxUtils.showError("Prisijungti nepavyko", "Neteisingas vartotojo vardas arba slaptažodis.");
            passwordField.clear();
            return;
        }
        if (currentUser.isBlocked()) {
            FxUtils.showError("Paskyra užblokuota", "Jūsų paskyra užblokuota. Kreipkitės į administratorių.");
            return;
        }
        if (!currentUser.isActive()) {
            FxUtils.showWarning("Paskyra neaktyvi", "Jūsų paskyra neaktyvi.");
            return;
        }
        if (currentUser instanceof Client && !currentUser.isAdmin()) {
            FxUtils.showError("Prisijungti negalima", "Desktop programa skirta administratoriams ir paslaugų įmonėms. Naudokite Android programėlę.");
            return;
        }

        Stage stage = (Stage) passwordField.getScene().getWindow();
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("main-form.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        MainForm mainForm = fxmlLoader.getController();
        mainForm.setCurrentUser(currentUser);
        stage.setTitle("PetCare - " + currentUser.getUsername());
        stage.setScene(scene);
        stage.show();
    }

    public void openRegistration(ActionEvent actionEvent) throws IOException {
        RegistrationForm.openRegistration();
    }
}
