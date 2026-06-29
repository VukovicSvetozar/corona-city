package org.unibl.etf.cc.controller;

import java.util.Arrays;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import org.unibl.etf.cc.model.elementi.Ambulanta;
import org.unibl.etf.cc.simulation.Kreator;

import javafx.application.Platform;
import javafx.collections.FXCollections;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.StackedBarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;

import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class PregledajStanjeAmbulanti {

	@FXML
	private Button btnIzlaz;

	@FXML
	private Button btnKreirajNovuAmbulantu;

	@FXML
	private ListView<Ambulanta> lvListaAmbulatni;

	@FXML
	private VBox vbDijagramKontejner;

	private CategoryAxis xAxis;
	private NumberAxis yAxis;
	private StackedBarChart<String, Number> sbc;
	private XYChart.Series<String, Number> zauzeto;
	private XYChart.Series<String, Number> slobodno;

	private static ScheduledThreadPoolExecutor izvrsiteljPracenjaPopunjenostiAmbulanti;

	@FXML
	public void initialize() {
		pratiPopunjenostAmbulanti();
		kreirajDijagram();
		popunjavanjeListeAmbulanti();
		prikaziPodatke();
		btnKreirajNovuAmbulantu.setDisable(false);
	}

	@FXML
	void kreirajNovuAmbulantu(ActionEvent event) {
		Kreator.kreirajNovuAmbulantu();
		osvjeziListu();
		btnKreirajNovuAmbulantu.setDisable(false);
	}

	@FXML
	void izadji(ActionEvent event) {
		Stage stage = (Stage) btnIzlaz.getScene().getWindow();
		stage.close();
	}

	private void kreirajDijagram() {
		xAxis = new CategoryAxis();
		yAxis = new NumberAxis();
		sbc = new StackedBarChart<String, Number>(xAxis, yAxis);
		zauzeto = new XYChart.Series<String, Number>();
		slobodno = new XYChart.Series<String, Number>();
		yAxis.setLabel("Broj stanovnika");
		zauzeto.setName("Zauzeto");
		slobodno.setName("Slobodno");
		postaviMaksimalnuSirinu(40, 10);
		sbc.widthProperty().addListener((obs, b, b1) -> {
			Platform.runLater(() -> postaviMaksimalnuSirinu(40, 10));
		});
	}

	private void postaviMaksimalnuSirinu(double maxCategoryWidth, double minCategoryGap) {
		double catSpace = xAxis.getCategorySpacing();
		sbc.setCategoryGap(catSpace - Math.min(maxCategoryWidth, catSpace - minCategoryGap));
	}

	private void popunjavanjeListeAmbulanti() {
		Kreator.getListaAmbulanti().forEach(ambulanta -> lvListaAmbulatni.getItems().add(ambulanta));
	}

	private void prikaziPodatke() {
		prikaziDetalje(null);
		lvListaAmbulatni.getSelectionModel().selectedItemProperty()
				.addListener((observable, oldValue, newValue) -> prikaziDetalje(newValue));
	}

	@SuppressWarnings("unchecked")
	private void prikaziDetalje(Ambulanta ambulanta) {
		if (ambulanta != null) {
			String imeAmbulante = String.valueOf(ambulanta.getId());
			xAxis.setCategories(FXCollections.<String>observableArrayList(Arrays.asList(imeAmbulante)));

			Number brojSlobodnih = ambulanta.getBrojSlobodnihMjesta();
			Number brojZauzetih = ambulanta.getKapacitet() - ambulanta.getBrojSlobodnihMjesta();

			zauzeto.getData().clear();
			slobodno.getData().clear();
			sbc.getData().clear();
			vbDijagramKontejner.getChildren().clear();

			zauzeto.getData().add(new XYChart.Data<String, Number>(imeAmbulante, brojZauzetih));
			slobodno.getData().add(new XYChart.Data<String, Number>(imeAmbulante, brojSlobodnih));
			sbc.getData().addAll(zauzeto, slobodno);
			vbDijagramKontejner.getChildren().add(sbc);

		} else {
			sbc.getData().clear();
			vbDijagramKontejner.getChildren().clear();
		}
	}

	private void osvjeziListu() {
		lvListaAmbulatni.getItems().clear();
		popunjavanjeListeAmbulanti();
		prikaziPodatke();
	}

	private void pratiPopunjenostAmbulanti() {
		Thread radnaNit = new Thread() {
			@Override
			public void run() {
				if (daliJePopunjenKapacitet())
					btnKreirajNovuAmbulantu.setDisable(false);
			}
		};
		radnaNit.setDaemon(true);
		izvrsiteljPracenjaPopunjenostiAmbulanti = new ScheduledThreadPoolExecutor(1);
		izvrsiteljPracenjaPopunjenostiAmbulanti.scheduleAtFixedRate(radnaNit, 0, 1000, TimeUnit.MILLISECONDS);
	}

	private boolean daliJePopunjenKapacitet() {
		for (Ambulanta ambulanta : Kreator.getListaAmbulanti())
			if (ambulanta.getBrojSlobodnihMjesta() != 0)
				return false;
		return true;
	}

}
