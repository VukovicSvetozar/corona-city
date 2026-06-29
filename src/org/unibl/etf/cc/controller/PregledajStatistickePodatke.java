package org.unibl.etf.cc.controller;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Level;

import org.unibl.etf.cc.model.osobe.OdraslaOsoba;
import org.unibl.etf.cc.model.osobe.Stanovnik;
import org.unibl.etf.cc.model.osobe.StarijaOsoba;
import org.unibl.etf.cc.model.osobe.Stanovnik.Pol;
import org.unibl.etf.cc.simulation.Nadzirac;
import org.unibl.etf.cc.utility.CSVUtils;
import org.unibl.etf.cc.utility.Dialog;
import org.unibl.etf.cc.utility.FileLogger;
import org.unibl.etf.cc.utility.FileWatcher;
import org.unibl.etf.cc.utility.PathFile;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import javafx.stage.FileChooser.ExtensionFilter;
import javafx.stage.Stage;

public class PregledajStatistickePodatke implements PathFile {

	@FXML
	private Button btnSacuvajIzvjestaje;

	@FXML
	private Button btnIzlaz;

	@FXML
	private HBox hbKontejnerBrojZarazenih;

	@FXML
	private HBox hbKontejnerPremaStarostiZarazeni;

	@FXML
	private HBox hbKontejnerPremaStarostiOporavljeni;

	@FXML
	private HBox hbKontejnerPremaPoluZarazeni;

	@FXML
	private HBox hbKontejnerPremaPoluOporavljeni;

	private CategoryAxis xAxis;
	private NumberAxis yAxis;
	private BarChart<String, Number> bc;

	private ObservableList<PieChart.Data> pieChartData;

	@FXML
	void sacuvajIzvjestaje(ActionEvent event) {

		FileChooser fileChooser = new FileChooser();
		fileChooser.setTitle("Snimi odabrani izvjestaj");
		fileChooser.getExtensionFilters().addAll(new ExtensionFilter("CSV Files", "*.csv"));
		fileChooser.setInitialDirectory(new File(PUTANJA_DO_STATISTICKIH_PODATAKA));
		File odaberiFajl = fileChooser.showSaveDialog((Stage) btnSacuvajIzvjestaje.getScene().getWindow());

		if (odaberiFajl != null) {
			try (OutputStreamWriter out = new OutputStreamWriter(new FileOutputStream(odaberiFajl),
					StandardCharsets.UTF_8)) {

				CSVUtils.napisiLiniju(out, Arrays.asList("Datum: ", LocalDateTime.now().toString()));
				CSVUtils.napisiLiniju(out, Arrays.asList("\n\n"));

				CSVUtils.napisiLiniju(out, Arrays.asList("Lista zarazenih osoba: "));
				CSVUtils.napisiLiniju(out, Arrays.asList("Ime", "Prezime", "Pol", "Godiste"));

				for (Stanovnik pacijent : Nadzirac.getListaZarazenih()) {

					List<String> lista = new ArrayList<>();
					lista.add(pacijent.getIme());
					lista.add(pacijent.getPrezime());
					lista.add(pacijent.getPol().toString());
					lista.add(pacijent.getGodinaRodjenja().toString());
					CSVUtils.napisiLiniju(out, lista);
				}

				CSVUtils.napisiLiniju(out, Arrays.asList("\n\n"));

				CSVUtils.napisiLiniju(out, Arrays.asList("Lista oporavljenih osoba: "));
				CSVUtils.napisiLiniju(out, Arrays.asList("Ime", "Prezime", "Pol", "Godiste"));

				for (Stanovnik oporavljeni : Nadzirac.getListaOporavljenih()) {

					List<String> lista = new ArrayList<>();
					lista.add(oporavljeni.getIme());
					lista.add(oporavljeni.getPrezime());
					lista.add(oporavljeni.getPol().toString());
					lista.add(oporavljeni.getGodinaRodjenja().toString());
					CSVUtils.napisiLiniju(out, lista);
				}

			} catch (IOException e) {
				FileLogger.log(Level.SEVERE, null, e);
				String greska = "Greska tokom snimanja fajla na lokaciji: \n" + odaberiFajl.getAbsolutePath() + "\n";
				Dialog.showErrorDialog("Upozorenje", greska, "Ne moze se snimiti fajl!:");
			}
		}
	}

	@FXML
	void izadji(ActionEvent event) {
		Stage stage = (Stage) btnIzlaz.getScene().getWindow();
		stage.close();
	}

	@FXML
	public void initialize() {
		FileWatcher.ucitajPodatkeOBrojuZarazenihIOporavljenih();
		
		kreirajDijagramBrojaZarazenih();
		kreirajDijagramPremaStarostiZarazeni();
		kreirajDijagramPremaStarostiOporavljeni();
		kreirajDijagramPremaPoluZarazeni();
		kreirajDijagramPremaPoluOporavljeni();
	}

	@SuppressWarnings("unchecked")
	private void kreirajDijagramBrojaZarazenih() {
		String podatak = "Podatak";
		xAxis = new CategoryAxis();
		yAxis = new NumberAxis();
		bc = new BarChart<String, Number>(xAxis, yAxis);

		yAxis.setLabel("BrojStanovnika");

		XYChart.Series<String, Number> zarazeni = new XYChart.Series<String, Number>();
		zarazeni.setName("Ukupno zarazeni");
		zarazeni.getData().add(new XYChart.Data<String, Number>(podatak, FileWatcher.getUkupanBrojZarazenih()));

		XYChart.Series<String, Number> aktivni = new XYChart.Series<String, Number>();
		aktivni.setName("Aktivni slucajevi");
		aktivni.getData().add(new XYChart.Data<String, Number>(podatak, FileWatcher.getBrojAktivnihSlucajeva()));

		XYChart.Series<String, Number> oporavljeni = new XYChart.Series<String, Number>();
		oporavljeni.setName("Oporavljeni");
		oporavljeni.getData().add(new XYChart.Data<String, Number>(podatak, FileWatcher.getBrojOporavljenih()));

		bc.getData().addAll(zarazeni, aktivni, oporavljeni);
		hbKontejnerBrojZarazenih.getChildren().addAll(bc);

	}

	private void kreirajDijagramPremaStarostiZarazeni() {
		int stari = 0;
		int odrasli = 0;
		int djeca = 0;

		for (Stanovnik zarazeni : Nadzirac.getListaZarazenih()) {
			if (zarazeni instanceof StarijaOsoba)
				stari++;
			else if (zarazeni instanceof OdraslaOsoba)
				odrasli++;
			else
				djeca++;
		}

		pieChartData = FXCollections.observableArrayList(new PieChart.Data("Stari", stari),
				new PieChart.Data("Odrasli", odrasli), new PieChart.Data("Djeca", djeca));
		PieChart chart = new PieChart(pieChartData);
		chart.setTitle("Zarazeni prema starosti");
		chart.setLabelLineLength(10);

		kreirajTooltip(chart);

		hbKontejnerPremaStarostiZarazeni.getChildren().add(chart);
	}

	private void kreirajDijagramPremaStarostiOporavljeni() {
		int stari = 0;
		int odrasli = 0;
		int djeca = 0;

		for (Stanovnik oporavljeni : Nadzirac.getListaOporavljenih()) {
			if (oporavljeni instanceof StarijaOsoba)
				stari++;
			else if (oporavljeni instanceof OdraslaOsoba)
				odrasli++;
			else
				djeca++;
		}

		pieChartData = FXCollections.observableArrayList(new PieChart.Data("Stari", stari),
				new PieChart.Data("Odrasli", odrasli), new PieChart.Data("Djeca", djeca));
		PieChart chart = new PieChart(pieChartData);
		chart.setTitle("Oporavljeni prema starosti");
		chart.setLabelLineLength(10);

		kreirajTooltip(chart);

		hbKontejnerPremaStarostiOporavljeni.getChildren().add(chart);
	}

	private void kreirajDijagramPremaPoluZarazeni() {
		int zenski = 0;
		int muski = 0;

		for (Stanovnik zarazeni : Nadzirac.getListaZarazenih()) {
			if (Pol.MUSKI.equals(zarazeni.getPol()))
				muski++;
			else
				zenski++;
		}

		pieChartData = FXCollections.observableArrayList(new PieChart.Data("Muski pol", muski),
				new PieChart.Data("Zenski pol", zenski));
		PieChart chart = new PieChart(pieChartData);
		chart.setTitle("Zarazeni prema polu");
		chart.setLabelLineLength(10);

		kreirajTooltip(chart);

		hbKontejnerPremaPoluZarazeni.getChildren().add(chart);
	}

	private void kreirajDijagramPremaPoluOporavljeni() {
		int zenski = 0;
		int muski = 0;

		for (Stanovnik oporavljeni : Nadzirac.getListaOporavljenih()) {
			if (Pol.MUSKI.equals(oporavljeni.getPol()))
				muski++;
			else
				zenski++;
		}

		pieChartData = FXCollections.observableArrayList(new PieChart.Data("Muski pol", muski),
				new PieChart.Data("Zenski pol", zenski));
		PieChart chart = new PieChart(pieChartData);
		chart.setTitle("Oporavljeni prema polu");
		chart.setLabelLineLength(10);

		kreirajTooltip(chart);

		hbKontejnerPremaPoluOporavljeni.getChildren().add(chart);
	}

	private void kreirajTooltip(PieChart chart) {
		for (final PieChart.Data data : chart.getData()) {
			Tooltip info = new Tooltip(String.valueOf((int)data.getPieValue()));
			info.setStyle("-fx-background-color:POWDERBLUE; -fx-text-fill: black; "
					+ "    -fx-background-radius: 10px; -fx-background-insets: 0; "
					+ "    -fx-padding: 0.8em 0.8em 0.8em 0.8em; "
					+ "    -fx-effect: dropshadow( three-pass-box , rgba(0,0,0,0.5) , 10, 0.0 , 0 , 3 ); "
					+ "    -fx-font-weight: bold;" + "    -fx-font-style: italic;" + "    -fx-font-size: 0.85em;");
			Tooltip.install(data.getNode(), info);
		}
	}

}
