package symulatorgui;

import java.io.IOException;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import symulator.Pozycja;
import symulator.Samochod;
import symulator.SamochodListener;
import symulator.Silnik;
import symulator.SkrzyniaBiegow;
import symulator.Sprzeglo;

public class SamochodController implements SamochodListener {
    // Góra
    @FXML
    private ComboBox<Samochod> carComboBox;
    @FXML
    private Button addCarButton;
    @FXML
    private Button removeCarButton;

    // Samochód
    @FXML
    private TextField modelTextField;
    @FXML
    private TextField registrationTextField;
    @FXML
    private TextField weightTextField;
    @FXML
    private TextField speedTextField;
    @FXML
    private TextField stateTextField;
    @FXML
    private Button startButton;
    @FXML
    private Button stopButton;

    // Skrzynia biegów
    @FXML
    private TextField gearboxNameTextField;
    @FXML
    private TextField gearboxPriceTextField;
    @FXML
    private TextField gearboxWeightTextField;
    @FXML
    private TextField gearTextField;
    @FXML
    private Button gearUpButton;
    @FXML
    private Button gearDownButton;

    // Silnik
    @FXML
    private TextField engineNameTextField;
    @FXML
    private TextField enginePriceTextField;
    @FXML
    private TextField engineWeightTextField;
    @FXML
    private TextField rpmTextField;
    @FXML
    private Button throttleUpButton;
    @FXML
    private Button throttleDownButton;

    // Sprzęgło
    @FXML
    private TextField clutchNameTextField;
    @FXML
    private TextField clutchPriceTextField;
    @FXML
    private TextField clutchWeightTextField;
    @FXML
    private TextField clutchStateTextField;
    @FXML
    private Button clutchPressButton;
    @FXML
    private Button clutchReleaseButton;

    // Mapa
    @FXML
    private Pane mapPane;
    @FXML
    private ImageView carImageView;

    private Samochod samochod;
    private final ObservableList<Samochod> samochody = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        Sprzeglo sprzeglo1 = new Sprzeglo("ZF", "Sachs");
        SkrzyniaBiegow skrzynia1 = new SkrzyniaBiegow("ZF", "8HP51", 6, sprzeglo1);
        Silnik silnik1 = new Silnik("Toyota", "B58-3.0-Turbo", 7000);
        Samochod auto1 = new Samochod("K7 WAGA", "Toyota Supra", 250.0, silnik1, skrzynia1, sprzeglo1, new Pozycja(0, 0));

        Sprzeglo sprzeglo2 = new Sprzeglo("Sachs", "911-TwinDisc");
        SkrzyniaBiegow skrzynia2 = new SkrzyniaBiegow("Getrag", "7SpeedManual", 7, sprzeglo2);
        Silnik silnik2 = new Silnik("Porsche", "3.0-Boxer-TwinTurbo", 7500);
        Samochod auto2 = new Samochod("K8 9911", "Porsche 911", 308.0, silnik2, skrzynia2, sprzeglo2, new Pozycja(0, 0));

        Sprzeglo sprzeglo3 = new Sprzeglo("LUK", "C7-TwinDisc");
        SkrzyniaBiegow skrzynia3 = new SkrzyniaBiegow("Tremec", "TR-6070", 7, sprzeglo3);
        Silnik silnik3 = new Silnik("Chevrolet", "LT1-6.2-V8", 6600);
        Samochod auto3 = new Samochod("K9 VETTE", "Chevrolet Corvette", 306.0, silnik3, skrzynia3, sprzeglo3, new Pozycja(0, 0));

        samochody.addAll(auto1, auto2, auto3);
        carComboBox.setItems(samochody);

        carComboBox.setOnAction(event ->
                ustawAktywny(carComboBox.getSelectionModel().getSelectedItem()));

        if (!samochody.isEmpty()) {
            carComboBox.getSelectionModel().selectFirst();
            ustawAktywny(carComboBox.getSelectionModel().getSelectedItem());
        } else {
            ustawAktywny(null);
        }

        if (mapPane != null) {
            mapPane.setOnMouseClicked((MouseEvent event) -> {
                if (samochod != null) {
                    Pozycja cel = new Pozycja(event.getX(), event.getY());
                    samochod.jedzDo(cel);
                }
            });
        }
    }

    @Override
    public void update() {
        Platform.runLater(this::refresh);
    }

    private void ustawAktywny(Samochod nowy) {
        if (samochod != null) {
            samochod.removeListener(this);
        }
        samochod = nowy;
        if (samochod != null) {
            samochod.addListener(this);
        }
        refresh();
    }

    @FXML
    private void onStartButton() {
        if (samochod == null) return;
        samochod.wlacz();
    }

    @FXML
    private void onStopButton() {
        if (samochod == null) return;
        samochod.wylacz();
    }

    @FXML
    private void onGearUpButton() {
        if (samochod == null) return;
        try {
            samochod.zwiekszBieg();
        } catch (Exception e) {
            pokazBlad(e.getMessage());
        }
    }

    @FXML
    private void onGearDownButton() {
        if (samochod == null) return;
        try {
            samochod.zmniejszBieg();
        } catch (Exception e) {
            pokazBlad(e.getMessage());
        }
    }

    @FXML
    private void onThrottleUpButton() {
        if (samochod == null) return;
        samochod.zwiekszObroty();
    }

    @FXML
    private void onThrottleDownButton() {
        if (samochod == null) return;
        samochod.zmniejszObroty();
    }

    @FXML
    private void onClutchPressButton() {
        if (samochod == null) return;
        samochod.wcisnijSprzeglo();
    }

    @FXML
    private void onClutchReleaseButton() {
        if (samochod == null) return;
        samochod.zwolnijSprzeglo();
    }

    @FXML
    private void onAddCarButton() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("dodaj-samochod-view.fxml"));
        Stage stage = new Stage();
        stage.setScene(new Scene(loader.load()));
        stage.setTitle("Dodaj nowy samochód");
        DodajSamochodController ctrl = loader.getController();
        ctrl.setMainController(this);
        stage.show();
    }

    public void dodajSamochod(Samochod nowy) {
        samochody.add(nowy);
        carComboBox.getSelectionModel().select(nowy);
        ustawAktywny(nowy);
    }

    public boolean czyRejestracjaIstnieje(String rejestracja) {
        for (Samochod s : samochody) {
            if (s.getNrSamochodu() != null && s.getNrSamochodu().equalsIgnoreCase(rejestracja)) {
                return true;
            }
        }
        return false;
    }

    @FXML
    private void onRemoveCarButton() {
        Samochod wybrany = carComboBox.getSelectionModel().getSelectedItem();
        if (wybrany != null) {
            samochody.remove(wybrany);
            if (!samochody.isEmpty()) {
                carComboBox.getSelectionModel().selectFirst();
                ustawAktywny(carComboBox.getSelectionModel().getSelectedItem());
            } else {
                ustawAktywny(null);
            }
        }
    }

    private void refresh() {
        if (samochod == null) {
            modelTextField.setText("");
            registrationTextField.setText("");
            weightTextField.setText("");
            speedTextField.setText("");
            stateTextField.setText("");

            gearboxNameTextField.setText("");
            gearboxPriceTextField.setText("");
            gearboxWeightTextField.setText("");
            gearTextField.setText("");

            engineNameTextField.setText("");
            enginePriceTextField.setText("");
            engineWeightTextField.setText("");
            rpmTextField.setText("");

            clutchNameTextField.setText("");
            clutchPriceTextField.setText("");
            clutchWeightTextField.setText("");
            clutchStateTextField.setText("");
            return;
        }

        Silnik silnik = samochod.getSilnik();
        SkrzyniaBiegow skrzynia = samochod.getSkrzynia();
        Sprzeglo sprzeglo = samochod.getSprzeglo();

        double wagaSamochodu = 0.0;
        if (silnik != null) wagaSamochodu += silnik.getWaga();
        if (skrzynia != null) wagaSamochodu += skrzynia.getWaga();
        if (sprzeglo != null) wagaSamochodu += sprzeglo.getWaga();

        modelTextField.setText(samochod.getModel());
        registrationTextField.setText(samochod.getNrSamochodu());
        weightTextField.setText(String.valueOf(wagaSamochodu));
        speedTextField.setText(String.format("%.1f", samochod.getPredkosc()));
        stateTextField.setText(samochod.isStanWlaczenia() ? "Włączony" : "Wyłączony");

        if (skrzynia != null) {
            gearboxNameTextField.setText(skrzynia.getNazwa());
            gearboxPriceTextField.setText(String.valueOf(skrzynia.getCena()));
            gearboxWeightTextField.setText(String.valueOf(skrzynia.getWaga()));
            gearTextField.setText(String.valueOf(skrzynia.getAktBieg()));
        }

        if (silnik != null) {
            engineNameTextField.setText(silnik.getNazwa());
            enginePriceTextField.setText(String.valueOf(silnik.getCena()));
            engineWeightTextField.setText(String.valueOf(silnik.getWaga()));
            rpmTextField.setText(String.valueOf(silnik.getObroty()));
        }

        if (sprzeglo != null) {
            clutchNameTextField.setText(sprzeglo.getNazwa());
            clutchPriceTextField.setText(String.valueOf(sprzeglo.getCena()));
            clutchWeightTextField.setText(String.valueOf(sprzeglo.getWaga()));
            clutchStateTextField.setText(sprzeglo.isStanSprzegla() ? "Wciśnięte" : "Zwolnione");
        }

        if (samochod.getAktPozycja() != null && carImageView != null) {
            carImageView.setTranslateX(samochod.getAktPozycja().getX());
            carImageView.setTranslateY(samochod.getAktPozycja().getY());
        }
    }

    private void pokazBlad(String wiadomosc) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Błąd");
        alert.setHeaderText(null);
        alert.setContentText(wiadomosc);
        alert.showAndWait();
    }
}