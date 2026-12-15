package com.example.workprif243rojusb.fxcontrollers;

import com.example.workprif243rojusb.HelloApplication;
import com.example.workprif243rojusb.hibernate.CustomHibernate;
import com.example.workprif243rojusb.hibernate.GenericHibernate;
import com.example.workprif243rojusb.model.*;
import com.example.workprif243rojusb.utils.FxUtils;
import javafx.event.ActionEvent;
import javafx.fxml.Initializable;

import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;


import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class MainForm implements Initializable {

    public Tab servicesTab;
    public ServicesTab servicesViewController;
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
    public Tab reviewsTab;
    public ReviewsTab reviewsViewController;
    public Button updateBtn;
    public Button createBtn;
    public Button deleteBtn;

    private final GenericHibernate genericHibernate = new GenericHibernate(HelloApplication.entityManagerFactory);
    private CustomHibernate customHibernate;

    public void setCurrentUser(User user) {
        servicesViewController.setCurrentUser(user);
        commentsViewController.setCurrentUser(user);
        reservationsViewController.setCurrentUser(user);
        messagesViewController.setCurrentUser(user);
        scheduleViewController.setCurrentUser(user);
        if (!user.isAdmin()) {
            userTab.getTabPane().getTabs().removeAll(userTab, petsTab, reviewsTab);
        }
        loadInfo();
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        customHibernate = new CustomHibernate(HelloApplication.entityManagerFactory);
        setupUsersTable();
        refreshUsers();
    }

    public void loadInfo() {
        if (isSelected(servicesTab)) servicesViewController.refresh();
        if (isSelected(petsTab)) petsViewController.refresh();
        if (isSelected(reservationsTab)) reservationsViewController.refresh();
        if (isSelected(messagesTab)) messagesViewController.refresh();
        if (isSelected(commentsTab)) commentsViewController.refresh();
        if (isSelected(scheduleTab)) scheduleViewController.refresh();
        if (isSelected(reviewsTab)) reviewsViewController.refresh();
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
