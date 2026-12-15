package com.example.workprif243rojusb.fxcontrollers;

import com.example.workprif243rojusb.HelloApplication;
import com.example.workprif243rojusb.hibernate.CustomHibernate;
import com.example.workprif243rojusb.model.Message;
import com.example.workprif243rojusb.model.Reservation;
import com.example.workprif243rojusb.model.User;
import com.example.workprif243rojusb.utils.FxUtils;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class MessagesTab {

    private static final int MAX_TITLE_LENGTH = 255;
    private static final int MAX_BODY_LENGTH = 2000;

    @FXML private ListView<Message> messageList;
    @FXML private ComboBox<User> senderField;
    @FXML private ComboBox<User> receiverField;
    @FXML private ComboBox<Reservation> reservationField;
    @FXML private TextField titleField;
    @FXML private TextArea bodyField;
    @FXML private CheckBox readCheck;
    @FXML private Label infoLabel;

    private final CustomHibernate hibernate = new CustomHibernate(HelloApplication.entityManagerFactory);
    private User currentUser;

    @FXML
    public void initialize() {
        messageList.getSelectionModel().selectedItemProperty()
                .addListener((obs, oldMessage, newMessage) -> {
                    if (newMessage == null) return;
                    markReadIfReceiver(newMessage);
                    fillFormFromMessage(newMessage);
                });
        messageList.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Message message, boolean empty) {
                super.updateItem(message, empty);
                setText(empty || message == null ? null : message.toString());
                setStyle(message != null && !message.isRead() ? "-fx-font-weight: bold;" : "");
            }
        });
    }

    private void markReadIfReceiver(Message message) {
        if (message.isRead() || currentUser == null || message.getReceiver() == null
                || message.getReceiver().getId() != currentUser.getId()) return;
        message.setReadAt(LocalDateTime.now());
        hibernate.update(message);
        messageList.refresh();
    }

    public void setCurrentUser(User user) {
        currentUser = user;
    }

    public void refresh() {
        List<User> users = hibernate.getAllUsers();
        senderField.getItems().setAll(users);
        receiverField.getItems().setAll(users);
        reservationField.getItems().setAll(hibernate.getAll(Reservation.class));
        loadMessages();
    }

    private void loadMessages() {
        messageList.getItems().setAll(hibernate.getPlainMessages().stream()
                .filter(m -> currentUser == null || currentUser.isAdmin() || isParticipant(m))
                .toList());
    }

    private boolean isParticipant(Message message) {
        return (message.getSender() != null && message.getSender().getId() == currentUser.getId())
                || (message.getReceiver() != null && message.getReceiver().getId() == currentUser.getId());
    }

    private void fillFormFromMessage(Message message) {
        FxUtils.selectById(senderField, message.getSender(), User::getId);
        FxUtils.selectById(receiverField, message.getReceiver(), User::getId);
        FxUtils.selectById(reservationField, message.getReservation(), Reservation::getId);
        titleField.setText(message.getMessageTitle());
        bodyField.setText(message.getMessageBody());
        readCheck.setSelected(message.isRead());
        infoLabel.setText(buildMessageInfo(message));
    }

    private String buildMessageInfo(Message message) {
        StringBuilder info = new StringBuilder("Sukurta: " + FxUtils.text(message.getDataCreated()));
        if (message.isEdited()) {
            info.append("   Redaguota: ").append(FxUtils.text(message.getDateEdited()));
        }
        if (message.isRead()) {
            info.append("   Perskaityta: ").append(FxUtils.text(message.getReadAt()));
        }
        return info.toString();
    }

    @FXML
    public void clearForm() {
        messageList.getSelectionModel().clearSelection();
        senderField.setValue(null);
        receiverField.setValue(null);
        reservationField.setValue(null);
        titleField.clear();
        bodyField.clear();
        readCheck.setSelected(false);
        infoLabel.setText("");
    }


    @FXML
    public void createMessage() {
        Message message = new Message();
        if (!trySaveFormToMessage(message)) return;
        message.setDataCreated(LocalDateTime.now());

        if (hibernate.create(message)) {
            FxUtils.showInfo("Žinutė sukurta",
                    "Žinutė vartotojui \"" + message.getReceiver().getUsername() + "\" išsaugota.");
            reloadAndClear();
        } else {
            FxUtils.showError("Nepavyko išsaugoti", "Žinutės išsaugoti duomenų bazėje nepavyko.");
        }
    }

    @FXML
    public void updateMessage() {
        Message selected = getSelectedMessageOrWarn("atnaujinti");
        if (selected == null) return;

        Message message = hibernate.getEntityById(Message.class, selected.getId());
        if (message == null) {
            FxUtils.showError("Žinutė nerasta", "Žinutė nebeegzistuoja duomenų bazėje.");
            loadMessages();
            return;
        }
        if (!trySaveFormToMessage(message)) return;
        markAsEdited(message);

        if (hibernate.update(message)) {
            FxUtils.showInfo("Žinutė atnaujinta", "Žinutė atnaujinta.");
            reloadAndClear();
        } else {
            FxUtils.showError("Nepavyko atnaujinti", "Žinutės atnaujinti duomenų bazėje nepavyko.");
        }
    }

    @FXML
    public void deleteMessage() {
        Message message = getSelectedMessageOrWarn("ištrinti");
        if (message == null) return;
        if (!FxUtils.showConfirmation("Ištrinti žinutę?", "Ar tikrai norite ištrinti pasirinktą žinutę?")) return;

        if (!hibernate.delete(message)) {
            FxUtils.showError("Nepavyko ištrinti", "Žinutės ištrinti nepavyko.");
        }
        reloadAndClear();
    }

    private Message getSelectedMessageOrWarn(String action) {
        Message selected = messageList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            FxUtils.showWarning("Nepasirinkta žinutė",
                    "Pirmiausia sąraše pasirinkite žinutę, kurią norite " + action + ".");
        }
        return selected;
    }

    private void markAsEdited(Message message) {
        message.setEdited(true);
        message.setDateEdited(LocalDateTime.now());
    }

    private void reloadAndClear() {
        loadMessages();
        clearForm();
    }


    private boolean trySaveFormToMessage(Message message) {
        List<String> errors = validateMessageForm();
        if (FxUtils.showErrorsIfAny(errors)) return false;

        fillMessageFromForm(message);
        return true;
    }

    private List<String> validateMessageForm() {
        List<String> errors = new ArrayList<>();
        validateParticipants(errors);
        validateTitle(errors);
        validateBody(errors);
        return errors;
    }

    private void validateParticipants(List<String> errors) {
        User sender = senderField.getValue();
        User receiver = receiverField.getValue();

        if (sender == null) errors.add("Pasirinkite siuntėją.");
        if (receiver == null) errors.add("Pasirinkite gavėją.");
        if (sender != null && receiver != null && sender.getId() == receiver.getId()) {
            errors.add("Siuntėjas ir gavėjas negali sutapti.");
        }
    }

    private void validateTitle(List<String> errors) {
        if (titleField.getText().trim().length() > MAX_TITLE_LENGTH) {
            errors.add("Tema negali būti ilgesnė nei " + MAX_TITLE_LENGTH + " simboliai.");
        }
    }

    private void validateBody(List<String> errors) {
        String body = bodyField.getText();
        if (FxUtils.isBlank(body)) {
            errors.add("Žinutės tekstas privalomas.");
        } else if (body.trim().length() > MAX_BODY_LENGTH) {
            errors.add("Žinutės tekstas negali būti ilgesnis nei " + MAX_BODY_LENGTH + " simbolių.");
        }
    }

    private void fillMessageFromForm(Message message) {
        message.setSender(senderField.getValue());
        message.setReceiver(receiverField.getValue());
        message.setReservation(reservationField.getValue());
        message.setMessageTitle(titleField.getText().trim());
        message.setMessageBody(bodyField.getText().trim());
        updateReadStatus(message, readCheck.isSelected());
    }

    private void updateReadStatus(Message message, boolean isRead) {
        if (!isRead) {
            message.setReadAt(null);
        } else if (message.getReadAt() == null) {
            message.setReadAt(LocalDateTime.now());
        }
    }
}