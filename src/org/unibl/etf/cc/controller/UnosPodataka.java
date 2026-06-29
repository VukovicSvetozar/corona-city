package org.unibl.etf.cc.controller;

import org.unibl.etf.cc.model.grad.Grad;
import org.unibl.etf.cc.simulation.Kreator;
import org.unibl.etf.cc.utility.FxmlLoader;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;

public class UnosPodataka {

	@FXML
	private TextField tfStari;

	@FXML
	private Button btnInkrementStari;

	@FXML
	private Button btnDekrementStari;

	@FXML
	private TextField tfOdrasli;

	@FXML
	private Button btnInkrementOdrasli;

	@FXML
	private Button btnDekrementOdrasli;

	@FXML
	private TextField tfDjeca;

	@FXML
	private Button btnInkrementDjeca;

	@FXML
	private Button btnDekrementDjeca;

	@FXML
	private TextField tfKuce;

	@FXML
	private Button btnInkrementKuce;

	@FXML
	private Button btnDekrementKuce;

	@FXML
	private TextField tfKontrolniPunktovi;

	@FXML
	private Button btnInkrementKontrolniPunktovi;

	@FXML
	private Button btnDekrementKontrolniPunktovi;

	@FXML
	private TextField tfAmbulantnaVozila;

	@FXML
	private Button btnInkrementAmbulantnaVozila;

	@FXML
	private Button btnDekrementAmbulantnaVozila;

	@FXML
	private SplitPane spInkrementStari;

	@FXML
	private SplitPane spDekrementStari;

	@FXML
	private SplitPane spInkrementOdrasli;

	@FXML
	private SplitPane spDekrementOdrasli;

	@FXML
	private SplitPane spInkrementDjeca;

	@FXML
	private SplitPane spDekrementDjeca;

	@FXML
	private SplitPane spInkrementKuce;

	@FXML
	private SplitPane spDekrementKuce;

	@FXML
	private SplitPane spInkrementKontrolniPunktovi;

	@FXML
	private SplitPane spDekrementKontrolniPunktovi;

	@FXML
	private SplitPane spInkrementAmbulantnaVozila;

	@FXML
	private SplitPane spDekrementAmbulantnaVozila;

	@FXML
	private Button btnStart;

	@FXML
	private Button btnIzlaz;

	private int minimalanBrojStarih;
	private int maksimalanBrojStarih;
	private int minimalanBrojOdraslih;
	private int maksimalanBrojOdraslih;
	private int minimalanBrojDjece;
	private int maksimalanBrojDjece;
	private int minimalanBrojKuca;
	private int maksimalanBrojKuca;
	private int minimalanBrojKontrolnihPunktova;
	private int maksimalanBrojKontrolnihPunktova;
	private int minimalanBrojAmbulantnihVozila;
	private int maksimalanBrojAmbulantnihVozila;

	private Tooltip statusMin;
	private Tooltip statusMax;

	@FXML
	void initialize() {
		Grad.kreirajGrad();
		int dimenzija = Grad.getDIMENZIJA_GRADA();
		int brojSlobodnihPozicija = (int) Math.pow(dimenzija - 2, 2);

		postaviOgranicenja(dimenzija, brojSlobodnihPozicija);

		tfStari.setText("" + minimalanBrojStarih);
		tfOdrasli.setText("" + minimalanBrojOdraslih);
		tfDjeca.setText("" + minimalanBrojDjece);
		tfKuce.setText("" + minimalanBrojKuca);
		tfKontrolniPunktovi.setText("" + minimalanBrojKontrolnihPunktova);
		tfAmbulantnaVozila.setText("" + minimalanBrojAmbulantnihVozila);

		kreirajPorukeOOgranicenju();

		tfStari.setEditable(true);
		tfStari.setDisable(true);
		tfOdrasli.setEditable(true);
		tfOdrasli.setDisable(true);
		tfDjeca.setEditable(true);
		tfDjeca.setDisable(true);
		tfKuce.setEditable(true);
		tfKuce.setDisable(true);
		tfKontrolniPunktovi.setEditable(true);
		tfKontrolniPunktovi.setDisable(true);
		tfAmbulantnaVozila.setEditable(true);
		tfAmbulantnaVozila.setDisable(true);

		btnDekrementStari.setDisable(true);
		btnDekrementOdrasli.setDisable(true);
		btnDekrementDjeca.setDisable(true);
		btnDekrementKuce.setDisable(true);
		btnDekrementKontrolniPunktovi.setDisable(true);
		btnDekrementAmbulantnaVozila.setDisable(true);

		spDekrementStari.setTooltip(statusMin);
		spDekrementOdrasli.setTooltip(statusMin);
		spDekrementDjeca.setTooltip(statusMin);
		spDekrementKuce.setTooltip(statusMin);
		spDekrementKontrolniPunktovi.setTooltip(statusMin);
		spDekrementAmbulantnaVozila.setTooltip(statusMin);
	}

	@FXML
	void uvecajBrojStarihOsoba(ActionEvent event) {
		inkrement(tfStari, spInkrementStari, spDekrementStari, btnInkrementStari, btnDekrementStari,
				maksimalanBrojStarih);
	}

	@FXML
	void smanjiBrojStarihOsoba(ActionEvent event) {
		dekrement(tfStari, spInkrementStari, spDekrementStari, btnDekrementStari, btnInkrementStari,
				minimalanBrojStarih);
	}

	@FXML
	void uvecajBrojOdraslihOsoba(ActionEvent event) {
		inkrement(tfOdrasli, spInkrementOdrasli, spDekrementOdrasli, btnInkrementOdrasli, btnDekrementOdrasli,
				maksimalanBrojOdraslih);
	}

	@FXML
	void smanjiBrojOdraslihOsoba(ActionEvent event) {
		dekrement(tfOdrasli, spInkrementOdrasli, spDekrementOdrasli, btnDekrementOdrasli, btnInkrementOdrasli,
				minimalanBrojOdraslih);
	}

	@FXML
	void uvecajBrojDjece(ActionEvent event) {
		inkrement(tfDjeca, spInkrementDjeca, spDekrementDjeca, btnInkrementDjeca, btnDekrementDjeca,
				maksimalanBrojDjece);
	}

	@FXML
	void smanjiBrojDjece(ActionEvent event) {
		dekrement(tfDjeca, spInkrementDjeca, spDekrementDjeca, btnDekrementDjeca, btnInkrementDjeca,
				minimalanBrojDjece);
	}

	@FXML
	void uvecajBrojKuca(ActionEvent event) {
		inkrement(tfKuce, spInkrementKuce, spDekrementKuce, btnInkrementKuce, btnDekrementKuce, maksimalanBrojKuca);
	}

	@FXML
	void smanjiBrojKuca(ActionEvent event) {
		dekrement(tfKuce, spInkrementKuce, spDekrementKuce, btnDekrementKuce, btnInkrementKuce, minimalanBrojKuca);
	}

	@FXML
	void uvecajBrojKontrolnihPunktova(ActionEvent event) {
		inkrement(tfKontrolniPunktovi, spInkrementKontrolniPunktovi, spDekrementKontrolniPunktovi,
				btnInkrementKontrolniPunktovi, btnDekrementKontrolniPunktovi, maksimalanBrojKontrolnihPunktova);
	}

	@FXML
	void smanjiBrojKontrolnihPunktova(ActionEvent event) {
		dekrement(tfKontrolniPunktovi, spInkrementKontrolniPunktovi, spDekrementKontrolniPunktovi,
				btnDekrementKontrolniPunktovi, btnInkrementKontrolniPunktovi, minimalanBrojKontrolnihPunktova);
	}

	@FXML
	void uvecajBrojAmbulantnihVozila(ActionEvent event) {
		inkrement(tfAmbulantnaVozila, spInkrementAmbulantnaVozila, spDekrementAmbulantnaVozila,
				btnInkrementAmbulantnaVozila, btnDekrementAmbulantnaVozila, maksimalanBrojAmbulantnihVozila);
	}

	@FXML
	void smanjiBrojAmbulantnihVozila(ActionEvent event) {
		dekrement(tfAmbulantnaVozila, spInkrementAmbulantnaVozila, spDekrementAmbulantnaVozila,
				btnDekrementAmbulantnaVozila, btnInkrementAmbulantnaVozila, minimalanBrojAmbulantnihVozila);
	}

	@FXML
	void pokreni(ActionEvent event) {
		ObservableList<Integer> brojOdabranihElemenata = FXCollections.observableArrayList();
		brojOdabranihElemenata.add(Integer.parseInt(tfStari.getText()));
		brojOdabranihElemenata.add(Integer.parseInt(tfOdrasli.getText()));
		brojOdabranihElemenata.add(Integer.parseInt(tfDjeca.getText()));
		brojOdabranihElemenata.add(Integer.parseInt(tfKuce.getText()));
		brojOdabranihElemenata.add(Integer.parseInt(tfKontrolniPunktovi.getText()));
		brojOdabranihElemenata.add(Integer.parseInt(tfAmbulantnaVozila.getText()));
		Kreator.kreirajElemente(brojOdabranihElemenata);

		FxmlLoader.load(getClass(), "/org/unibl/etf/cc/view/SistemZaNadzor.fxml", "Sistem za nadzor");
		Stage stage = (Stage) btnStart.getScene().getWindow();
		stage.close();
	}

	@FXML
	void izadji(ActionEvent event) {
		Platform.exit();
	}

	/**
	 * Postavi minimalno i maksimalno ogranicenje broja kreiranih elemenata matrice grada. 
	 * Broj elemenata odredjuje korisnik u zavisnosti od dimenzije grada.
	 * Prilikom odredjivanja gornje i donje granice uzeta je u obzir distanca koju moraju postovati elementi.
	 *
	 * @param dimenzija             - dimenzija kvadratne matrice koja prestavlja grad.
	 * @param brojSlobodnihPozicija - ukupan broj polja u matrici grada, ako se izostave prva i poslednja kolona i red.
	 */
	private void postaviOgranicenja(int dimenzija, int brojSlobodnihPozicija) {
		int gornjaGranica = (int) Math.round(brojSlobodnihPozicija / 25.);
		int donjaGranica = gornjaGranica / 2;

		minimalanBrojStarih = (int) Math.round(donjaGranica / 3.);
		maksimalanBrojStarih = gornjaGranica / 3;
		minimalanBrojOdraslih = (int) Math.round(donjaGranica / 3.);
		maksimalanBrojOdraslih = (int) Math.round(gornjaGranica / 3.);
		minimalanBrojDjece = (int) Math.round(donjaGranica / 3.);
		maksimalanBrojDjece = minimalanBrojStarih + minimalanBrojOdraslih;
		minimalanBrojKuca = donjaGranica - 1;
		maksimalanBrojKuca = gornjaGranica - 1;
		minimalanBrojKontrolnihPunktova = donjaGranica;
		maksimalanBrojKontrolnihPunktova = gornjaGranica;
		minimalanBrojAmbulantnihVozila = 4;
		maksimalanBrojAmbulantnihVozila = (dimenzija - 2) / 2;
	}

	private boolean inkrement(TextField tf, SplitPane sp1, SplitPane sp2, Button btn1, Button btn2, int ogranicenje) {
		sp2.setTooltip(null);
		int broj = Integer.parseInt(tf.getText());
		if (broj < ogranicenje) {
			tf.setText(broj + 1 + "");
			if (broj == ogranicenje - 1) {
				btn1.setDisable(true);
				sp1.setTooltip(statusMax);
			}
			if (btn2.isDisabled()) {
				btn2.setDisable(false);
			}
			return true;
		}
		return false;
	}

	private boolean dekrement(TextField tf, SplitPane sp1, SplitPane sp2, Button btn1, Button btn2, int ogranicenje) {
		sp1.setTooltip(null);
		int broj = Integer.parseInt(tf.getText());
		if (broj > ogranicenje) {
			tf.setText(broj - 1 + "");
			if (broj == ogranicenje + 1) {
				btn1.setDisable(true);
				sp2.setTooltip(statusMin);
			}
			if (btn2.isDisabled()) {
				btn2.setDisable(false);
			}
			return true;
		}
		return false;
	}

	private void kreirajPorukeOOgranicenju() {
		statusMin = new Tooltip("Dostigli ste minimum.");
		statusMin.setTextAlignment(TextAlignment.CENTER);
		statusMax = new Tooltip("Dostigli ste maksimum.");
		statusMax.setTextAlignment(TextAlignment.CENTER);
	}

}
