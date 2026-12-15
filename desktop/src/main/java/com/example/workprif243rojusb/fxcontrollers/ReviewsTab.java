package com.example.workprif243rojusb.fxcontrollers;

import com.example.workprif243rojusb.HelloApplication;
import com.example.workprif243rojusb.hibernate.CustomHibernate;
import com.example.workprif243rojusb.model.Review;
import com.example.workprif243rojusb.utils.FxUtils;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.function.Function;

public class ReviewsTab {

    @FXML private TableView<Review> reviewTable;
    @FXML private TableColumn<Review, String> idCol, senderCol, receiverCol, reservationCol, ratingCol, petRatingCol, textCol, dateCol, activeCol;

    private final CustomHibernate hibernate = new CustomHibernate(HelloApplication.entityManagerFactory);

    @FXML
    public void initialize() {
        column(idCol, Review::getId);
        column(senderCol, Review::getSender);
        column(receiverCol, Review::getReceiver);
        column(reservationCol, r -> r.getReservation() == null ? null : "#" + r.getReservation().getId());
        column(ratingCol, Review::getRating);
        column(petRatingCol, Review::getPetBehaviorRating);
        column(textCol, Review::getMessageBody);
        column(dateCol, Review::getDataCreated);
        column(activeCol, r -> r.isActive() ? "Taip" : "Paslėptas");
    }

    private void column(TableColumn<Review, String> col, Function<Review, Object> value) {
        col.setCellValueFactory(c -> new SimpleStringProperty(FxUtils.text(value.apply(c.getValue()))));
    }

    public void refresh() {
        reviewTable.getItems().setAll(hibernate.getAll(Review.class));
    }

    @FXML
    public void toggleActive() {
        Review review = reviewTable.getSelectionModel().getSelectedItem();
        if (review == null) {
            FxUtils.showWarning("Nepasirinktas atsiliepimas", "Pirmiausia lentelėje pasirinkite atsiliepimą.");
            return;
        }
        review.setActive(!review.isActive());
        if (!hibernate.update(review)) {
            FxUtils.showError("Nepavyko atnaujinti", "Atsiliepimo būsenos pakeisti nepavyko.");
        }
        refresh();
    }

    @FXML
    public void deleteReview() {
        Review review = reviewTable.getSelectionModel().getSelectedItem();
        if (review == null) {
            FxUtils.showWarning("Nepasirinktas atsiliepimas", "Pirmiausia lentelėje pasirinkite atsiliepimą, kurį norite ištrinti.");
            return;
        }
        if (!FxUtils.showConfirmation("Ištrinti atsiliepimą?", "Ar tikrai norite ištrinti atsiliepimą #" + review.getId() + "?")) return;

        if (!hibernate.delete(review)) {
            FxUtils.showError("Nepavyko ištrinti", "Atsiliepimo ištrinti nepavyko.");
        }
        refresh();
    }
}
