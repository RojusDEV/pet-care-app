package com.example.workprif243rojusb.fxcontrollers;

import com.example.workprif243rojusb.HelloApplication;
import com.example.workprif243rojusb.hibernate.CustomHibernate;
import com.example.workprif243rojusb.model.*;
import com.example.workprif243rojusb.model.enums.*;
import com.example.workprif243rojusb.utils.FxUtils;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PetsTab {

    @FXML private ComboBox<Client> ownerFilter;
    @FXML private ListView<Pet> petList;
    @FXML private TextField nameField;
    @FXML private TextField breedField;
    @FXML private TextField weightField;
    @FXML private ComboBox<Client> ownerField;
    @FXML private ComboBox<PetSpecies> speciesField;
    @FXML private ComboBox<PetSize> sizeField;
    @FXML private DatePicker birthDateField;
    @FXML private TextArea healthField;
    @FXML private TextArea careField;
    @FXML private TextArea behaviorField;

    private final CustomHibernate hibernate = new CustomHibernate(HelloApplication.entityManagerFactory);

    @FXML
    public void initialize() {
        speciesField.getItems().setAll(PetSpecies.values());
        sizeField.getItems().setAll(PetSize.values());
        petList.getSelectionModel().selectedItemProperty()
                .addListener((obs, oldPet, newPet) -> {
                    if (newPet != null) fillFormFromPet(newPet);
                });
    }

    public void refresh() {
        List<Client> clients = hibernate.getAll(Client.class);
        ownerFilter.getItems().setAll(clients);
        ownerField.getItems().setAll(clients);
        loadPets();
    }

    @FXML
    public void loadPets() {
        petList.getItems().setAll(findPetsBySelectedOwner());
    }

    private List<Pet> findPetsBySelectedOwner() {
        Client owner = ownerFilter.getValue();
        if (owner == null) return hibernate.getAll(Pet.class);
        return hibernate.getPetsByOwner(owner);
    }

    @FXML
    public void showAllPets() {
        ownerFilter.setValue(null);
        loadPets();
    }

    private void fillFormFromPet(Pet pet) {
        nameField.setText(pet.getName());
        FxUtils.selectById(ownerField, pet.getOwner(), User::getId);
        speciesField.setValue(pet.getSpecies());
        breedField.setText(pet.getBreed());
        birthDateField.setValue(pet.getBirthDate());
        sizeField.setValue(pet.getSize());
        weightField.setText(formatWeight(pet.getWeightKg()));
        healthField.setText(pet.getHealthNotes());
        careField.setText(pet.getCareInstructions());
        behaviorField.setText(pet.getBehaviorNotes());
    }

    private String formatWeight(Double weightKg) {
        return weightKg == null ? "" : String.valueOf(weightKg);
    }

    @FXML
    public void clearForm() {
        petList.getSelectionModel().clearSelection();
        nameField.clear();
        ownerField.setValue(null);
        speciesField.setValue(null);
        breedField.clear();
        birthDateField.setValue(null);
        sizeField.setValue(null);
        weightField.clear();
        healthField.clear();
        careField.clear();
        behaviorField.clear();
    }

    @FXML
    public void createPet() {
        Pet pet = new Pet();
        if (!trySaveFormToPet(pet)) return;

        if (hibernate.create(pet)) {
            FxUtils.showInfo("Augintinis sukurtas", "Augintinis \"" + pet.getName() + "\" išsaugotas.");
            reloadAndClear();
        } else {
            FxUtils.showError("Nepavyko išsaugoti", "Augintinio išsaugoti duomenų bazėje nepavyko.");
        }
    }

    @FXML
    public void updatePet() {
        Pet selected = getSelectedPetOrWarn("atnaujinti");
        if (selected == null) return;

        Pet pet = hibernate.getEntityById(Pet.class, selected.getId());
        if (pet == null) {
            FxUtils.showError("Augintinis nerastas", "Augintinis nebeegzistuoja duomenų bazėje.");
            loadPets();
            return;
        }
        if (!trySaveFormToPet(pet)) return;

        if (hibernate.update(pet)) {
            FxUtils.showInfo("Augintinis atnaujintas", "Augintinis \"" + pet.getName() + "\" atnaujintas.");
            reloadAndClear();
        } else {
            FxUtils.showError("Nepavyko atnaujinti", "Augintinio atnaujinti duomenų bazėje nepavyko.");
        }
    }

    @FXML
    public void deletePet() {
        Pet pet = getSelectedPetOrWarn("ištrinti");
        if (pet == null) return;

        if (hasReservations(pet)) {
            FxUtils.showWarning("Negalima ištrinti", "Augintinis \"" + pet.getName()
                    + "\" turi rezervacijų. Pirmiausia ištrinkite jas arba pažymėkite augintinį kaip neaktyvų.");
            return;
        }
        if (!FxUtils.showConfirmation("Ištrinti augintinį?", "Ar tikrai norite ištrinti \"" + pet.getName() + "\"?")) return;

        if (!hibernate.delete(pet)) {
            FxUtils.showError("Nepavyko ištrinti", "Augintinio ištrinti nepavyko.");
        }
        reloadAndClear();
    }

    private Pet getSelectedPetOrWarn(String action) {
        Pet selected = petList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            FxUtils.showWarning("Nepasirinktas augintinis",
                    "Pirmiausia sąraše pasirinkite augintinį, kurį norite " + action + ".");
        }
        return selected;
    }

    private boolean hasReservations(Pet pet) {
        return !hibernate.getReservationsByPet(pet).isEmpty();
    }

    private void reloadAndClear() {
        loadPets();
        clearForm();
    }


    private boolean trySaveFormToPet(Pet pet) {
        List<String> errors = validatePetForm();
        if (FxUtils.showErrorsIfAny(errors)) return false;

        fillPetFromForm(pet);
        return true;
    }

    private List<String> validatePetForm() {
        List<String> errors = new ArrayList<>();
        validateRequiredFields(errors);
        validateBirthDate(errors);
        validateWeight(errors);
        return errors;
    }

    private void validateRequiredFields(List<String> errors) {
        if (FxUtils.isBlank(nameField.getText())) errors.add("Augintinio vardas privalomas.");
        if (ownerField.getValue() == null) errors.add("Pasirinkite savininką.");
        if (speciesField.getValue() == null) errors.add("Pasirinkite rūšį.");
        if (sizeField.getValue() == null) errors.add("Pasirinkite dydį.");
    }

    private void validateBirthDate(List<String> errors) {
        LocalDate birthDate = birthDateField.getValue();
        if (birthDate != null && birthDate.isAfter(LocalDate.now())) {
            errors.add("Gimimo data negali būti ateityje.");
        }
    }

    private void validateWeight(List<String> errors) {
        if (isWeightEntered() && !isPositive(parseWeight())) {
            errors.add("Svoris turi būti teigiamas skaičius (pvz. 4.5).");
        }
    }

    private boolean isWeightEntered() {
        return !FxUtils.isBlank(weightField.getText());
    }

    private Double parseWeight() {
        return isWeightEntered() ? FxUtils.parseNumber(weightField.getText()) : null;
    }

    private boolean isPositive(Double number) {
        return number != null && number > 0;
    }

    private void fillPetFromForm(Pet pet) {
        pet.setName(nameField.getText().trim());
        pet.setOwner(ownerField.getValue());
        pet.setSpecies(speciesField.getValue());
        pet.setBreed(breedField.getText().trim());
        pet.setBirthDate(birthDateField.getValue());
        pet.setSize(sizeField.getValue());
        pet.setWeightKg(parseWeight());
        pet.setHealthNotes(healthField.getText());
        pet.setCareInstructions(careField.getText());
        pet.setBehaviorNotes(behaviorField.getText());
    }
}