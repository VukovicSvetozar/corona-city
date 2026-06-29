package org.unibl.etf.cc.controller;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

import org.unibl.etf.cc.model.alarm.Alarm;
import org.unibl.etf.cc.model.elementi.Ambulanta;
import org.unibl.etf.cc.model.elementi.AmbulantnoVozilo;
import org.unibl.etf.cc.model.elementi.AmbulantnoVozilo.StanjeVozila;
import org.unibl.etf.cc.model.elementi.KontrolniPunkt;
import org.unibl.etf.cc.model.elementi.Kuca;
import org.unibl.etf.cc.model.grad.Grad;
import org.unibl.etf.cc.simulation.Kreator;
import org.unibl.etf.cc.model.osobe.Dijete;
import org.unibl.etf.cc.model.osobe.OdraslaOsoba;
import org.unibl.etf.cc.model.osobe.Stanovnik;
import org.unibl.etf.cc.model.osobe.StarijaOsoba;
import org.unibl.etf.cc.simulation.Nadzirac;
import org.unibl.etf.cc.utility.Dialog;
import org.unibl.etf.cc.utility.FileLogger;
import org.unibl.etf.cc.utility.FileWatcher;
import org.unibl.etf.cc.utility.FxmlLoader;
import org.unibl.etf.cc.utility.Node;
import org.unibl.etf.cc.utility.PathFile;
import org.unibl.etf.cc.utility.Serialization;

import javafx.animation.Animation;
import javafx.animation.FillTransition;
import javafx.animation.KeyFrame;
import javafx.animation.ParallelTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;

public class SistemZaNadzor implements Initializable, PathFile {

	@FXML
	private Button btnOmoguciKretanje;

	@FXML
	private Button btnZavrsetakSimulacije;

	@FXML
	private Text txtZaustavljanjeSimulacije;

	@FXML
	private HBox zaustaviSimulacijuKontejner;

	@FXML
	private HBox alarmKontejner;

	@FXML
	private HBox dugmeKontejner;

	@FXML
	private Button btnStanjeAmbulanti;

	@FXML
	private Button btnStatistickiPodaci;

	@FXML
	private HBox kontejnerZarazeni;

	@FXML
	private HBox kontejnerAktivni;

	@FXML
	private HBox kontejnerOporavljeni;

	@FXML
	private HBox kontejnerGrada;

	@FXML
	private HBox porukeKontejner;

	private static Pane matricaGrada;
	private static boolean prekidacUkljucen;
	private static Label labelaPoruka;
	private static Button btnPosaljiVozilo;

	private static TableView<Alarm> tblAlarmi;
	private static TableColumn<Alarm, String> tcRedniBroj;
	private static TableColumn<Alarm, String> tcPozicija;
	private static TableColumn<Alarm, String> tcIdKuce;

	private static Label labelaBrojZarazenih;
	private static Label labelaBrojAktivnihSlucajeva;
	private static Label labelaBrojOporavljenih;

	private Prekidac prekidac;

	private static LocalDateTime vrijemePocetkaSimulacije;
	private static LocalDateTime vrijemeZavrsetkaSimulacije;

	@Override
	public void initialize(URL location, ResourceBundle resources) {
		try {
			vrijemePocetkaSimulacije = LocalDateTime.now();
			postaviMatricuGrada();
			postaviElemente();
			kreirajPrekidac();
			kreirajLabelu();
			kreirajDugme();
			kreirajTabelu();
			kreirajBrojac();
			ucitajInformacijeOElementima();
			btnPosaljiVozilo.setOnAction(this::posaljiVozilo);

		} catch (Exception e) {
			FileLogger.log(Level.SEVERE, null, e);
		}
	}

	@FXML
	void omoguciKretanje(ActionEvent event) {
		btnOmoguciKretanje.setDisable(true);
		prekidac.setDisable(false);
		Nadzirac.promjeniTemperaturuStanovnika();
		Nadzirac.pokreniSimulaciju();
	}

	@FXML
	void zavrsiSimulaciju(ActionEvent event) {
		vrijemeZavrsetkaSimulacije = LocalDateTime.now();
		sacuvajPodatkeNaFajlSistemu();
		FileWatcher.ponistiPodatkeOBrojuZarazenihIOporavljenih();
		if (Nadzirac.isIzvrsavajProgram())
			prekiniIzvrsavanje();
		Platform.exit();
	}

	@FXML
	void pregledajStanjeAmbulanti(ActionEvent event) {
		FxmlLoader.load(getClass(), "/org/unibl/etf/cc/view/PregledajStanjeAmbulanti.fxml",
				"Pregledaj stanje ambulanti");
	}

	@FXML
	void pregledajStatistickePodatke(ActionEvent event) {
		FxmlLoader.load(getClass(), "/org/unibl/etf/cc/view/PregledajStatistickePodatke.fxml",
				"Pregledaj statisticke podatke");
	}

	private void postaviMatricuGrada() {
		kontejnerGrada.setAlignment(Pos.CENTER);
		matricaGrada = new Pane();
		matricaGrada.setPrefHeight(540.0);
		matricaGrada.setMinHeight(540.0);
		matricaGrada.setMaxHeight(540.0);
		matricaGrada.setPrefWidth(540.0);
		matricaGrada.setMinWidth(540.0);
		matricaGrada.setMaxWidth(540.0);
		kontejnerGrada.getChildren().add(matricaGrada);
	}

	private void postaviElemente() {

		double velicina = 540. / Grad.getDIMENZIJA_GRADA();

		for (Stanovnik stanovnik : Kreator.getListaStanovnika()) {
			stanovnik.getSlika().setFitHeight(velicina);
			stanovnik.getSlika().setFitWidth(velicina);
			stanovnik.getSlika().setTranslateX(velicina * stanovnik.getPozicijaY());
			stanovnik.getSlika().setTranslateY(velicina * stanovnik.getPozicijaX());
			matricaGrada.getChildren().add(stanovnik.getSlika());
		}

		for (Kuca kuca : Kreator.getListaKuca()) {
			kuca.getSlika().setFitHeight(velicina);
			kuca.getSlika().setFitWidth(velicina);
			kuca.getSlika().setTranslateX(velicina * kuca.getPozicijaY());
			kuca.getSlika().setTranslateY(velicina * kuca.getPozicijaX());
			matricaGrada.getChildren().add(kuca.getSlika());
		}

		for (Ambulanta ambulanta : Kreator.getListaAmbulanti()) {
			ambulanta.getSlika().setFitHeight(velicina);
			ambulanta.getSlika().setFitWidth(velicina);
			ambulanta.getSlika().setTranslateX(velicina * ambulanta.getPozicijaY());
			ambulanta.getSlika().setTranslateY(velicina * ambulanta.getPozicijaX());
			matricaGrada.getChildren().add(ambulanta.getSlika());
		}

		for (AmbulantnoVozilo ambulantnoVozilo : Kreator.getListaAmbulantnihVozila()) {
			ambulantnoVozilo.getSlika().setFitHeight(velicina);
			ambulantnoVozilo.getSlika().setFitWidth(velicina);
			ambulantnoVozilo.getSlika().setTranslateX(velicina * ambulantnoVozilo.getPozicijaY());
			ambulantnoVozilo.getSlika().setTranslateY(velicina * ambulantnoVozilo.getPozicijaX());
			ambulantnoVozilo.getSlika().setVisible(false);
			if (!matricaGrada.getChildren().contains(ambulantnoVozilo.getSlika()))
				matricaGrada.getChildren().add(ambulantnoVozilo.getSlika());
		}

		for (KontrolniPunkt kontrolniPunkt : Kreator.getListaKontrolnihPunktova()) {
			kontrolniPunkt.getSlika().setFitHeight(velicina);
			kontrolniPunkt.getSlika().setFitWidth(velicina);
			kontrolniPunkt.getSlika().setTranslateX(velicina * kontrolniPunkt.getPozicijaY());
			kontrolniPunkt.getSlika().setTranslateY(velicina * kontrolniPunkt.getPozicijaX());
			matricaGrada.getChildren().add(kontrolniPunkt.getSlika());
		}
	}

	private void kreirajPrekidac() {
		prekidac = new Prekidac();
		prekidac.setDisable(true);
		Text tekst = new Text();
		txtZaustavljanjeSimulacije.setFont(Font.font("Verdana", FontPosture.ITALIC, 14));
		txtZaustavljanjeSimulacije.setFill(Color.DODGERBLUE);
		txtZaustavljanjeSimulacije.textProperty().bind(Bindings.when(prekidac.switchedOnProperty())
				.then("Simulacija je zaustavljena.").otherwise("Zaustavljanje simulacije nije aktivirano."));
		zaustaviSimulacijuKontejner.getChildren().addAll(prekidac, tekst);
		setPrekidacUkljucen(true);
	}

	private class Prekidac extends Parent {

		private BooleanProperty switchedOn = new SimpleBooleanProperty(false);

		private TranslateTransition translateAnimation = new TranslateTransition(Duration.seconds(0.25));
		private FillTransition fillAnimation = new FillTransition(Duration.seconds(0.25));

		private ParallelTransition animation = new ParallelTransition(translateAnimation, fillAnimation);

		private BooleanProperty switchedOnProperty() {
			return switchedOn;
		}

		private Prekidac() {

			Rectangle background = new Rectangle(120, 50);
			background.setArcWidth(50);
			background.setArcHeight(50);
			background.setFill(Color.LIGHTGREEN);

			Circle trigger = new Circle(25);
			trigger.setCenterX(25);
			trigger.setCenterY(25);
			trigger.setFill(Color.POWDERBLUE);

			DropShadow shadow = new DropShadow();
			shadow.setRadius(2);
			trigger.setEffect(shadow);

			translateAnimation.setNode(trigger);
			fillAnimation.setShape(background);

			getChildren().addAll(background, trigger);

			switchedOn.addListener((obs, oldState, newState) -> {
				boolean isOn = newState.booleanValue();
				translateAnimation.setToX(isOn ? 70 : 0);
				fillAnimation.setFromValue(isOn ? Color.LIGHTGREEN : Color.LIGHTSALMON);
				fillAnimation.setToValue(isOn ? Color.LIGHTSALMON : Color.LIGHTGREEN);

				animation.play();
			});

			setOnMouseClicked(event -> {
				switchedOn.set(!switchedOn.get());
				if (switchedOnProperty().getValue()) {
					setPrekidacUkljucen(true);
					Nadzirac.setPauziraj(true);
					sacuvajPodatke();
				} else {
					ucitajPodatke();
					setPrekidacUkljucen(false);
				}

			});
		}
	}

	private void kreirajLabelu() {
		labelaPoruka = new Label();
		labelaPoruka.setText("Nema novih podataka");
		labelaPoruka.setTextFill(Color.AZURE);
		labelaPoruka.setFont(Font.font("System Bold Italic", FontPosture.ITALIC, 18));
		porukeKontejner.getChildren().add(labelaPoruka);
	}

	private void kreirajDugme() {
		btnPosaljiVozilo = new Button("Posalji vozilo");
		btnPosaljiVozilo.setAlignment(Pos.CENTER);
		btnPosaljiVozilo.setDisable(true);
		btnPosaljiVozilo.setMnemonicParsing(false);
		btnPosaljiVozilo.setPrefHeight(60.0);
		btnPosaljiVozilo.setMinHeight(60.0);
		btnPosaljiVozilo.setMaxHeight(60.0);
		btnPosaljiVozilo.setPrefWidth(90.0);
		btnPosaljiVozilo.setMinWidth(90.0);
		btnPosaljiVozilo.setMaxWidth(90.0);
		btnPosaljiVozilo.getStyleClass().add("btnPrikazi");
		btnPosaljiVozilo.setTextAlignment(TextAlignment.CENTER);
		btnPosaljiVozilo.setWrapText(true);
		btnPosaljiVozilo.setPadding(new Insets(0, 3, 0, 0));
		dugmeKontejner.getChildren().add(btnPosaljiVozilo);
	}

	@SuppressWarnings("unchecked")
	private void kreirajTabelu() {
		tblAlarmi = new TableView<Alarm>();
		tblAlarmi.setId("tblAlarmi");
		tblAlarmi.setMaxHeight(200.0);
		tblAlarmi.setPrefHeight(200.0);
		tblAlarmi.setMinHeight(200.0);
		tblAlarmi.setPlaceholder(new Label("Nema alarma"));

		tblAlarmi.getStyleClass().add("table-alarm");

		tcRedniBroj = new TableColumn<Alarm, String>();
		tcPozicija = new TableColumn<Alarm, String>();
		tcIdKuce = new TableColumn<Alarm, String>();

		tcRedniBroj.setCellValueFactory(new PropertyValueFactory<>("redniBroj"));
		tcPozicija.setCellValueFactory(new PropertyValueFactory<>("prikazPozicijeUTabeli"));
		tcIdKuce.setCellValueFactory(new PropertyValueFactory<>("idKuce"));

		tcRedniBroj.setId("tcRedniBroj");
		tcRedniBroj.setEditable(false);
		tcRedniBroj.setMaxWidth(65.0);
		tcRedniBroj.setMinWidth(65.0);
		tcRedniBroj.setPrefWidth(65.0);
		tcRedniBroj.setText("Broj");

		tcPozicija.setId("tcPozicija");
		tcPozicija.setEditable(false);
		tcPozicija.setMaxWidth(110.0);
		tcPozicija.setMinWidth(110.0);
		tcPozicija.setPrefWidth(110.0);
		tcPozicija.setText("Pozicija");

		tcIdKuce.setId("tcIdKuce");
		tcIdKuce.setEditable(false);
		tcIdKuce.setMaxWidth(120.0);
		tcIdKuce.setMinWidth(120.0);
		tcIdKuce.setPrefWidth(120.0);
		tcIdKuce.setText("Id kuce");

		tblAlarmi.getColumns().addAll(tcRedniBroj, tcPozicija, tcIdKuce);
		tblAlarmi.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);

		alarmKontejner.getChildren().add(tblAlarmi);
	}

	private void kreirajBrojac() {
		labelaBrojZarazenih = new Label();
		labelaBrojZarazenih.getStyleClass().add("labela-statistika");
		labelaBrojZarazenih.setText("0");
		kontejnerZarazeni.getChildren().add(labelaBrojZarazenih);

		labelaBrojAktivnihSlucajeva = new Label();
		labelaBrojAktivnihSlucajeva.getStyleClass().add("labela-statistika");
		labelaBrojAktivnihSlucajeva.setText("0");
		kontejnerAktivni.getChildren().add(labelaBrojAktivnihSlucajeva);

		labelaBrojOporavljenih = new Label();
		labelaBrojOporavljenih.getStyleClass().add("labela-statistika");
		labelaBrojOporavljenih.setText("0");
		kontejnerOporavljeni.getChildren().add(labelaBrojOporavljenih);
		azurirajPodatkeOZarazenimLicima();
	}

	private static void azurirajPodatkeOZarazenimLicima() {
		Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(0), new EventHandler<ActionEvent>() {
			@Override
			public void handle(ActionEvent actionEvent) {
				labelaBrojZarazenih.setText(String.valueOf(FileWatcher.getUkupanBrojZarazenih()));
				labelaBrojAktivnihSlucajeva.setText(String.valueOf(FileWatcher.getBrojAktivnihSlucajeva()));
				labelaBrojOporavljenih.setText(String.valueOf(FileWatcher.getBrojOporavljenih()));
			}
		}), new KeyFrame(Duration.seconds(1)));
		timeline.setCycleCount(Animation.INDEFINITE);
		timeline.play();
	}

	private static void ucitajInformacijeOElementima() {
		Kreator.getListaKuca().forEach(kuca -> {
			kuca.prikazPodataka();
		});

		Kreator.getListaKontrolnihPunktova().forEach(kontrolniPunkt -> {
			kontrolniPunkt.prikazPodataka();
		});

		Kreator.getListaAmbulanti().forEach(ambulanta -> {
			ambulanta.prikazPodataka();
		});
	}

	private void posaljiVozilo(ActionEvent event) {
		try {
			if (!Nadzirac.getAktivniAlarmi().isEmpty()) {
				Alarm alarm = Nadzirac.getAktivniAlarmi().peek();
				Ambulanta ambulanta = vratiNajblizuDostupnuAmbulantu(alarm);
				if (ambulanta == null) {
					Thread th = new Thread() {
						@Override
						public void run() {
							String info = "Trenutno nema slobodnih vozila ili su kapaciteti ambulanta popunjeni!";
							Dialog.showInfoDialog("Info", "Ambulantno vozilo nije poslato po pacijenta!", info);
						}
					};
					th.setDaemon(true);
					Platform.runLater(th);
				} else {
					AmbulantnoVozilo ambulantnoVozilo = ambulanta.vratiDostupnoVozilo();
					Node polaziste = new Node(ambulantnoVozilo.getPozicijaX(), ambulantnoVozilo.getPozicijaY());
					Node odrediste = new Node(alarm.getPozicijaXZaraze(), alarm.getPozicijaYZaraze());
					ambulantnoVozilo.setIdAktivniAlarm(alarm.getId());
					ambulantnoVozilo.setPolaziste(polaziste);
					ambulantnoVozilo.setOdrediste(odrediste);
					if (ambulantnoVozilo.odrediNajkracuPutanju(polaziste, odrediste)) {
						String idPacijenta = Nadzirac.getAktivniAlarmi().poll().getIdPacijenta();
						ambulantnoVozilo.setIdPacijenta(idPacijenta);
						ambulantnoVozilo.setStanjeVozila(StanjeVozila.POKUPI_PACIJENTA);
						ambulanta.popuniSlobodnoMjesto();
						osvjeziTabelu();
						ispisiPoruku("Vozilo je poslato po pacijenta");
					} else {
						Nadzirac.getAktivniAlarmi().offerLast(Nadzirac.getAktivniAlarmi().pollFirst());
						osvjeziTabelu();
						ambulantnoVozilo.setPronadjenaPutanja(true);
						String info = "Trenutno ne postoji slobodna putanja do pacijenta. Sacekajte.";
						Dialog.showInfoDialog("Info", "Ambulantno vozilo nije poslato po pacijenta!", info);
					}
				}
			}
		} catch (Exception e) {
			FileLogger.log(Level.SEVERE, null, e);
		}
	}

	/**
	 * Pronalazi ambulantu fizicki najblizu mjestu zaraze. Potrebno je da ambulanta
	 * ima slobodno vozilo i da kapaciteti ambulante nisu popunjeni
	 *
	 * @param alarm - koristi se za dobijanje pozicije zarazene osobe.
	 * @return vraca se instanca najblize dostupne ambulante ili null u slucaju da
	 *         takva ambulanta ne postoji.
	 */
	private static Ambulanta vratiNajblizuDostupnuAmbulantu(Alarm alarm) {
		HashMap<Ambulanta, Integer> udaljenosti = new HashMap<Ambulanta, Integer>();
		Ambulanta najblizaAmbulanta = null;
		int odredisteX = alarm.getPozicijaXZaraze();
		int odredisteY = alarm.getPozicijaYZaraze();
		int udaljenost = 0;

		for (Ambulanta ambulanta : Kreator.getListaAmbulanti()) {
			if (ambulanta.imaTrenutnoSlobodnoVozilo() && ambulanta.getBrojSlobodnihMjesta() > 0) {
				int polazisteX = ambulanta.getPozicijaX();
				int polazisteY = ambulanta.getPozicijaY();
				udaljenost = Math.abs(polazisteX - odredisteX) + Math.abs(polazisteY - odredisteY);
				udaljenosti.put(ambulanta, udaljenost);
			}
		}
		if (!udaljenosti.isEmpty())
			najblizaAmbulanta = Collections.min(udaljenosti.entrySet(), Map.Entry.comparingByValue()).getKey();
		return najblizaAmbulanta;
	}

	public static void osvjeziTabelu() {
		ArrayList<Alarm> listaAlarma = new ArrayList<Alarm>(Nadzirac.getAktivniAlarmi());
		for (int i = 0; i < Nadzirac.getAktivniAlarmi().size(); i++)
			listaAlarma.get(i).setRedniBroj(i + 1);
		tblAlarmi.setItems(FXCollections.observableList(listaAlarma));
		if (listaAlarma.isEmpty())
			btnPosaljiVozilo.setDisable(true);
		else
			btnPosaljiVozilo.setDisable(false);
		tblAlarmi.refresh();
	}

	public static void dodajUMapuNovuAmbulantu(Ambulanta ambulanta) {
		double velicina = 540. / Grad.getDIMENZIJA_GRADA();
		ambulanta.getSlika().setFitHeight(velicina);
		ambulanta.getSlika().setFitWidth(velicina);
		ambulanta.getSlika().setTranslateX(velicina * ambulanta.getPozicijaY());
		ambulanta.getSlika().setTranslateY(velicina * ambulanta.getPozicijaX());
		ambulanta.prikazPodataka();
		matricaGrada.getChildren().add(ambulanta.getSlika());

		for (String idAmbulantnoVozilo : ambulanta.getListaIdAmbulantnihVozila()) {
			AmbulantnoVozilo ambulantnoVozilo = ambulanta.vratiAmbulantnoVoziloNaOsnovuId(idAmbulantnoVozilo);
			ambulantnoVozilo.getSlika().setFitHeight(velicina);
			ambulantnoVozilo.getSlika().setFitWidth(velicina);
			ambulantnoVozilo.getSlika().setTranslateX(velicina * ambulantnoVozilo.getPozicijaY());
			ambulantnoVozilo.getSlika().setTranslateY(velicina * ambulantnoVozilo.getPozicijaX());
			ambulantnoVozilo.getSlika().setVisible(false);
			matricaGrada.getChildren().add(ambulantnoVozilo.getSlika());
		}
	}

	public static void ispisiPoruku(String poruka) {
		final KeyFrame kf1 = new KeyFrame(Duration.seconds(0), e -> getLabelaPoruka().setText(poruka));
		final KeyFrame kf2 = new KeyFrame(Duration.seconds(15),
				e -> getLabelaPoruka().setText("Nema novih dogadjaja."));
		final Timeline timeline = new Timeline(kf1, kf2);
		Platform.runLater(timeline::play);
	}

	private void sacuvajPodatke() {
		Serialization.sacuvajGrad(Grad.getGrad(), PathFile.PUTANJA_DO_SERIJALIZOVANOG_GRADA);
		Serialization.sacuvajElemente(Kreator.getListaKuca(), PathFile.PUTANJA_DO_SERIJALIZOVANIH_KUCA);
		Serialization.sacuvajElemente(Kreator.getListaStanovnika(), PathFile.PUTANJA_DO_SERIJALIZOVANIH_STANOVNIKA);
		Serialization.sacuvajElemente(Kreator.getListaKontrolnihPunktova(),
				PathFile.PUTANJA_DO_SERIJALIZOVANIH_KONTROLNIH_PUNKTOVA);
		Serialization.sacuvajElemente(Kreator.getListaAmbulanti(), PathFile.PUTANJA_DO_SERIJALIZOVANIH_AMBULANTI);
		Serialization.sacuvajElemente(Kreator.getListaAmbulantnihVozila(),
				PathFile.PUTANJA_DO_SERIJALIZOVANIH_AMBULANTNIH_VOZILA);
		Serialization.sacuvajAlarme(Nadzirac.getAktivniAlarmi(), PathFile.PUTANJA_DO_SERIJALIZOVANIH_ALARMA);

		snimiSlike();

		matricaGrada.getChildren().clear();
		Grad.setGrad(null);
		Kreator.getListaKuca().forEach(kuca -> kuca.getUkucani().clear());
		Kreator.getListaStanovnika().clear();
		Kreator.getListaKuca().clear();
		Kreator.getListaKontrolnihPunktova().clear();
		Kreator.getListaAmbulanti().clear();
		Kreator.getListaAmbulantnihVozila().clear();
		Nadzirac.getAktivniAlarmi().clear();
	}

	private HashMap<String, ImageView> slikeStanovnika = new HashMap<String, ImageView>();
	private HashMap<String, ImageView> slikeKuca = new HashMap<String, ImageView>();
	private HashMap<String, ImageView> slikeKontrolnihPunktova = new HashMap<String, ImageView>();
	private HashMap<String, ImageView> slikeAmbulanti = new HashMap<String, ImageView>();
	private HashMap<String, ImageView> slikeAmbulantnihVozila = new HashMap<String, ImageView>();
	private HashMap<String, ImageView> slikePacijenata = new HashMap<String, ImageView>();

	private void snimiSlike() {
		Kreator.getListaStanovnika().forEach(f -> slikeStanovnika.put(f.getId(), f.getSlika()));
		Kreator.getListaKuca().forEach(f -> slikeKuca.put(f.getId(), f.getSlika()));
		Kreator.getListaKontrolnihPunktova().forEach(f -> slikeKontrolnihPunktova.put(f.getIme(), f.getSlika()));
		Kreator.getListaAmbulanti().forEach(f -> slikeAmbulanti.put(f.getId(), f.getSlika()));
		Kreator.getListaAmbulantnihVozila().forEach(f -> slikeAmbulantnihVozila.put(f.getId(), f.getSlika()));
	}

	@SuppressWarnings("unchecked")
	private void ucitajPodatke() {
		Grad.setGrad(Serialization.ucitajGrad(PUTANJA_DO_SERIJALIZOVANOG_GRADA));
		Kreator.setListaKuca((List<Kuca>) Serialization.ucitajElemente(PathFile.PUTANJA_DO_SERIJALIZOVANIH_KUCA));
		Kreator.setListaStanovnika(
				(List<Stanovnik>) Serialization.ucitajElemente(PathFile.PUTANJA_DO_SERIJALIZOVANIH_STANOVNIKA));
		Kreator.setListaKontrolnihPunktova((List<KontrolniPunkt>) Serialization
				.ucitajElemente(PathFile.PUTANJA_DO_SERIJALIZOVANIH_KONTROLNIH_PUNKTOVA));
		Kreator.setListaAmbulanti(
				(List<Ambulanta>) Serialization.ucitajElemente(PathFile.PUTANJA_DO_SERIJALIZOVANIH_AMBULANTI));
		Kreator.setListaAmbulantnihVozila((List<AmbulantnoVozilo>) Serialization
				.ucitajElemente(PathFile.PUTANJA_DO_SERIJALIZOVANIH_AMBULANTNIH_VOZILA));
		Nadzirac.setAktivniAlarmi(Serialization.ucitajAlarme(PathFile.PUTANJA_DO_SERIJALIZOVANIH_ALARMA));

		vratiSlike();
		postaviElemente();
		Nadzirac.setPauziraj(false);
	}

	private void vratiSlike() {
		Kreator.getListaStanovnika().forEach(f -> {
			f.setSlika(slikeStanovnika.get(f.getId()));
		});
		Kreator.getListaKuca().forEach(f -> {
			f.setSlika(slikeKuca.get(f.getId()));
		});
		Kreator.getListaKontrolnihPunktova().forEach(f -> {
			f.setSlika(slikeKontrolnihPunktova.get(f.getIme()));
		});
		Kreator.getListaAmbulanti().forEach(f -> {
			f.setSlika(slikeAmbulanti.get(f.getId()));
		});
		Kreator.getListaAmbulantnihVozila().forEach(f -> {
			f.setSlika(slikeAmbulantnihVozila.get(f.getId()));
		});

		slikeStanovnika.clear();
		slikeKuca.clear();
		slikeKontrolnihPunktova.clear();
		slikeAmbulanti.clear();
		slikeAmbulantnihVozila.clear();
		slikePacijenata.clear();
	}

	private static void prekiniIzvrsavanje() {
		Nadzirac.getIzvrsiteljPokretanjaSimulacije().shutdown();
		try {
			if (!Nadzirac.getIzvrsiteljPokretanjaSimulacije().awaitTermination(1000, TimeUnit.MILLISECONDS)) {
				Nadzirac.getIzvrsiteljPokretanjaSimulacije().shutdownNow();
				System.exit(0);
			}
		} catch (InterruptedException e) {
			Nadzirac.getIzvrsiteljPokretanjaSimulacije().shutdownNow();
			FileLogger.log(Level.SEVERE, "Greska pri prekidu izvrsavanja", e);
		}
	}

	private void sacuvajPodatkeNaFajlSistemu() {
		String trenutnoVrjeme = LocalDateTime.now().toString();
		String imeFajla = "SIM-JavaKov-20-"
				+ trenutnoVrjeme.substring(0, trenutnoVrjeme.indexOf('.')).replaceAll("[-:T]", "_");
		String putanja = PUTANJA_DO_PODATAKA_O_APLIKACIJI + File.separator + imeFajla + ".txt";
		String podaci = kreirajPodatkeZaUpis();
		try {
			Files.write(Paths.get(putanja), podaci.getBytes());
		} catch (IOException e) {
			FileLogger.log(Level.SEVERE, "Greska pri upisu podataka", e);
		}
	}

	private String kreirajPodatkeZaUpis() {
		StringBuilder sb = new StringBuilder();
		sb.append("\tPodaci o realizovanoj simulaciji.\n\n");
		sb.append("Vrijeme trajanja simulacije (hh:mm:ss): " + izracunajVrijemeTrajanjaSimulacije() + "\n\n");
		sb.append("Broj kreiranih objekata:\n");
		sb.append(String.format("\t%-20s %3d\n", "Stanovnici:", Kreator.getListaStanovnika().size()));
		int[] stanovnici = izracunajBrojStanovnikaPoUzrastu();
		sb.append(String.format("\t\t%-16s %3d\n", "Dijeca:", stanovnici[0]));
		sb.append(String.format("\t\t%-16s %3d\n", "Odrasli:", stanovnici[1]));
		sb.append(String.format("\t\t%-16s %3d\n", "Stariji:", stanovnici[2]));
		sb.append(String.format("\t%-20s %3d\n", "Kuce:", Kreator.getListaKuca().size()));
		sb.append(String.format("\t%-20s %3d\n", "Kontrolni punktovi:", Kreator.getListaKontrolnihPunktova().size()));
		sb.append(String.format("\t%-20s %3d\n", "Ambulante:", Kreator.getListaAmbulanti().size()));
		sb.append(String.format("\t%-20s %3d\n\n", "Ambulantna vozila:", Kreator.getListaAmbulantnihVozila().size()));
		sb.append("Podaci o broju zarazenih osoba:\n");
		sb.append(String.format("\t%-20s %3d\n", "Ukupno:", FileWatcher.getUkupanBrojZarazenih()));
		sb.append(String.format("\t%-20s %3d\n", "Aktivno:", FileWatcher.getBrojAktivnihSlucajeva()));
		sb.append(String.format("\t%-20s %3d\n", "Oporavljeno:", FileWatcher.getBrojOporavljenih()));
		return sb.toString();
	}

	private String izracunajVrijemeTrajanjaSimulacije() {
		long ukupnoSekundi = ChronoUnit.SECONDS.between(vrijemePocetkaSimulacije, vrijemeZavrsetkaSimulacije);
		long sati = ukupnoSekundi / 3600;
		Long minute = (ukupnoSekundi % 3600) / 60;
		long sekunde = ukupnoSekundi % 60;
		return String.format("%02d:%02d:%02d", sati, minute, sekunde);
	}

	private int[] izracunajBrojStanovnikaPoUzrastu() {
		int[] stanovnici = new int[3];
		Kreator.getListaStanovnika().forEach(s -> {
			if (s instanceof Dijete)
				stanovnici[0] += 1;
			else if (s instanceof OdraslaOsoba)
				stanovnici[1] += 1;
			else if (s instanceof StarijaOsoba)
				stanovnici[2] += 1;
		});
		return stanovnici;
	}

	public static Pane getMatricaGrada() {
		return matricaGrada;
	}

	public static void setMatricaGrada(Pane matricaGrada) {
		SistemZaNadzor.matricaGrada = matricaGrada;
	}

	public static boolean isPrekidacUkljucen() {
		return prekidacUkljucen;
	}

	public static void setPrekidacUkljucen(boolean prekidacUkljucen) {
		SistemZaNadzor.prekidacUkljucen = prekidacUkljucen;
	}

	public static Label getLabelaPoruka() {
		return labelaPoruka;
	}

	public static void setLabelaPoruka(Label labelaPoruka) {
		SistemZaNadzor.labelaPoruka = labelaPoruka;
	}

}
