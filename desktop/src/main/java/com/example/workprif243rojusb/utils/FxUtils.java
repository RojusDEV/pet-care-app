package com.example.workprif243rojusb.utils;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.function.ToIntFunction;

public class FxUtils {

    public static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    public static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    public static void showError(String header, String content) {
        showAlert(Alert.AlertType.ERROR, "Klaida", header, content);
    }

    public static void showWarning(String header, String content) {
        showAlert(Alert.AlertType.WARNING, "Įspėjimas", header, content);
    }

    public static void showInfo(String header, String content) {
        showAlert(Alert.AlertType.INFORMATION, "Informacija", header, content);
    }

    public static boolean showConfirmation(String header, String content) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Patvirtinimas");
        alert.setHeaderText(header);
        alert.setContentText(content);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    public static boolean showErrorsIfAny(List<String> errors) {
        if (errors.isEmpty()) return false;
        showError("Neteisingai užpildyta forma", String.join("\n", errors));
        return true;
    }

    private static void showAlert(Alert.AlertType type, String title, String header, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }


    public static <T> void selectById(ComboBox<T> box, T value, ToIntFunction<T> idOf) {
        box.setValue(null);
        if (value == null) return;
        int id = idOf.applyAsInt(value);
        for (T item : box.getItems()) {
            if (idOf.applyAsInt(item) == id) {
                box.setValue(item);
                return;
            }
        }
    }

    public static LocalTime parseTime(String text) {
        if (isBlank(text)) return null;
        try {
            return LocalTime.parse(text.trim(), DateTimeFormatter.ofPattern("H:mm"));
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public static void setDateTime(DatePicker date, TextField time, LocalDateTime value) {
        date.setValue(value == null ? null : value.toLocalDate());
        time.setText(value == null ? "" : value.format(TIME));
    }

    public static LocalDateTime readDateTime(DatePicker date, TextField time, String label, List<String> errors) {
        if (date.getValue() == null) {
            errors.add(label + " data privaloma.");
            return null;
        }
        LocalTime t = parseTime(time.getText());
        if (t == null) {
            errors.add(label + " laikas turi būti formatu HH:mm (pvz. 09:30).");
            return null;
        }
        return LocalDateTime.of(date.getValue(), t);
    }

    public static Double parseNumber(String text) {
        if (isBlank(text)) return null;
        try {
            return Double.parseDouble(text.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static String text(Object value) {
        if (value == null) return "";
        if (value instanceof LocalDateTime dateTime) return dateTime.format(DATE_TIME);
        return value.toString();
    }
}
