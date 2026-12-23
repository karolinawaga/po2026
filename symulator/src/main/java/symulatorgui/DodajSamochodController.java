package symulatorgui;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import symulator.Pozycja;
import symulator.RodzajSilnika;
import symulator.Samochod;
import symulator.Silnik;
import symulator.SkrzyniaBiegow;
import symulator.Sprzeglo;

public class DodajSamochodController {

    @FXML private TextField modelTextField;
    @FXML private TextField registrationTextField;
    @FXML private ComboBox<RodzajSilnika> engineComboBox;
    @FXML private ComboBox<Integer> gearsComboBox;
    @FXML private Button confirmButton;
    @FXML private Button cancelButton;

    private SamochodController mainController;

    public void setMainController(SamochodController mainController) {
        this.mainController = mainController;
    }

    @FXML
    public void initialize() {
        engineComboBox.getItems().addAll(RodzajSilnika.values());
        engineComboBox.getSelectionModel().selectFirst();

        gearsComboBox.getItems().addAll(5, 6);
        gearsComboBox.getSelectionModel().select(Integer.valueOf(6));
    }

    @FXML
    private void onConfirmButton() {
        String model = modelTextField.getText().trim();
        if (model.isEmpty()) {
            new Alert(Alert.AlertType.ERROR, "Podaj model").showAndWait();
            return;
        }

        String registration = registrationTextField.getText().trim();
        if (registration.isEmpty()) {
            new Alert(Alert.AlertType.ERROR, "Podaj rejestrację").showAndWait();
            return;
        }

        if (mainController != null && mainController.czyRejestracjaIstnieje(registration)) {
            new Alert(Alert.AlertType.ERROR, "Taka rejestracja już istnieje").showAndWait();
            return;
        }

        int liczbaBiegow = gearsComboBox.getValue() != null ? gearsComboBox.getValue() : 6;
        Silnik silnik = engineComboBox.getValue().utworz();
        Sprzeglo sprzeglo = new Sprzeglo("Standard", "OEM");
        SkrzyniaBiegow skrzynia = new SkrzyniaBiegow("Manual", liczbaBiegow + "-Speed", liczbaBiegow, sprzeglo);
        Samochod nowy = new Samochod(registration, model, 220.0, silnik, skrzynia, sprzeglo, new Pozycja(0, 0));

        if (mainController != null) {
            mainController.dodajSamochod(nowy);
        }

        ((Stage) confirmButton.getScene().getWindow()).close();
    }

    @FXML
    private void onCancelButton() {
        ((Stage) cancelButton.getScene().getWindow()).close();
    }
}