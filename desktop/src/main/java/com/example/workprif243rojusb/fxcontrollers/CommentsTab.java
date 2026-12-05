package com.example.workprif243rojusb.fxcontrollers;

import com.example.workprif243rojusb.HelloApplication;
import com.example.workprif243rojusb.hibernate.CustomHibernate;
import com.example.workprif243rojusb.model.Comment;
import com.example.workprif243rojusb.model.Company;
import com.example.workprif243rojusb.model.Employee;
import com.example.workprif243rojusb.model.User;
import com.example.workprif243rojusb.utils.FxUtils;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CommentsTab {

    private static final int MAX_TEXT_LENGTH = 2000;

    @FXML private ComboBox<User> providerField;
    @FXML private TreeView<Comment> commentTree;
    @FXML private TextArea textField;

    private final CustomHibernate hibernate = new CustomHibernate(HelloApplication.entityManagerFactory);
    private User currentUser;

    @FXML
    public void initialize() {
        commentTree.setRoot(new TreeItem<>());
        commentTree.getSelectionModel().selectedItemProperty()
                .addListener((obs, oldItem, newItem) -> {
                    if (newItem != null && newItem.getValue() != null && !newItem.getValue().isRemoved()) {
                        textField.setText(newItem.getValue().getText());
                    }
                });
    }

    public void setCurrentUser(User user) {
        currentUser = user;
    }

    public void refresh() {
        providerField.getItems().setAll(hibernate.getAll(Company.class));
        providerField.getItems().addAll(hibernate.getAll(Employee.class));
        if (currentUser instanceof Company || currentUser instanceof Employee) {
            FxUtils.selectById(providerField, currentUser, User::getId);
        }
        loadComments();
    }

    @FXML
    public void loadComments() {
        commentTree.getRoot().getChildren().clear();
        if (providerField.getValue() == null) return;

        List<Comment> comments = hibernate.getCommentsByProvider(providerField.getValue());
        Map<Integer, TreeItem<Comment>> items = new HashMap<>();
        for (Comment comment : comments) {
            TreeItem<Comment> item = new TreeItem<>(comment);
            item.setExpanded(true);
            items.put(comment.getId(), item);
        }
        for (Comment comment : comments) {
            TreeItem<Comment> parent = comment.getParentId() == null ? commentTree.getRoot() : items.get(comment.getParentId());
            parent.getChildren().add(items.get(comment.getId()));
        }
    }

    @FXML
    public void createComment() {
        if (providerField.getValue() == null) {
            FxUtils.showWarning("Nepasirinktas profilis", "Pirmiausia pasirinkite paslaugų teikėją.");
            return;
        }
        if (!isTextValid()) return;

        Comment comment = new Comment(currentUser, providerField.getValue(), null, textField.getText().trim());
        saveNew(comment);
    }

    @FXML
    public void replyToComment() {
        Comment parent = getSelectedCommentOrWarn("atsakyti");
        if (parent == null || !isTextValid()) return;
        if (parent.isRemoved()) {
            FxUtils.showWarning("Negalima atsakyti", "Į pašalintą komentarą atsakyti negalima.");
            return;
        }

        Comment comment = new Comment(currentUser, parent.getProvider(), parent, textField.getText().trim());
        saveNew(comment);
    }

    @FXML
    public void updateComment() {
        Comment comment = getSelectedCommentOrWarn("redaguoti");
        if (comment == null || !isTextValid()) return;
        if (comment.getAuthor().getId() != currentUser.getId() || comment.isRemoved()) {
            FxUtils.showWarning("Negalima redaguoti", "Redaguoti galima tik savo komentarus.");
            return;
        }

        comment.setText(textField.getText().trim());
        comment.setEdited(true);
        comment.setDateModified(LocalDateTime.now());
        if (hibernate.update(comment)) {
            reloadAndClear();
        } else {
            FxUtils.showError("Nepavyko atnaujinti", "Komentaro atnaujinti nepavyko.");
        }
    }

    @FXML
    public void removeComment() {
        Comment comment = getSelectedCommentOrWarn("pašalinti");
        if (comment == null) return;
        if (!currentUser.isAdmin()) {
            FxUtils.showWarning("Negalima pašalinti", "Komentarus šalinti gali tik administratorius.");
            return;
        }
        if (!FxUtils.showConfirmation("Pašalinti komentarą?", "Ar tikrai norite pašalinti pasirinktą komentarą?")) return;

        comment.setRemoved(true);
        comment.setDateModified(LocalDateTime.now());
        if (!hibernate.update(comment)) {
            FxUtils.showError("Nepavyko pašalinti", "Komentaro pašalinti nepavyko.");
        }
        reloadAndClear();
    }

    @FXML
    public void clearForm() {
        commentTree.getSelectionModel().clearSelection();
        textField.clear();
    }

    private void saveNew(Comment comment) {
        if (hibernate.create(comment)) {
            reloadAndClear();
        } else {
            FxUtils.showError("Nepavyko išsaugoti", "Komentaro išsaugoti nepavyko.");
        }
    }

    private Comment getSelectedCommentOrWarn(String action) {
        TreeItem<Comment> selected = commentTree.getSelectionModel().getSelectedItem();
        if (selected == null) {
            FxUtils.showWarning("Nepasirinktas komentaras",
                    "Pirmiausia pasirinkite komentarą, kurį norite " + action + ".");
            return null;
        }
        return selected.getValue();
    }

    private boolean isTextValid() {
        String text = textField.getText();
        if (FxUtils.isBlank(text)) {
            FxUtils.showWarning("Tuščias komentaras", "Įveskite komentaro tekstą.");
            return false;
        }
        if (text.trim().length() > MAX_TEXT_LENGTH) {
            FxUtils.showWarning("Per ilgas komentaras", "Komentaras negali būti ilgesnis nei " + MAX_TEXT_LENGTH + " simbolių.");
            return false;
        }
        return true;
    }

    private void reloadAndClear() {
        loadComments();
        clearForm();
    }
}
