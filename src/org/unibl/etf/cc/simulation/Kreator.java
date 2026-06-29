package org.unibl.etf.cc.simulation;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import javafx.collections.ObservableList;

import org.unibl.etf.cc.controller.SistemZaNadzor;
import org.unibl.etf.cc.model.elementi.Ambulanta;
import org.unibl.etf.cc.model.elementi.AmbulantnoVozilo;
import org.unibl.etf.cc.model.elementi.KontrolniPunkt;
import org.unibl.etf.cc.model.elementi.Kuca;
import org.unibl.etf.cc.model.grad.Grad;
import org.unibl.etf.cc.model.osobe.Stanovnik;
import org.unibl.etf.cc.model.osobe.Dijete;
import org.unibl.etf.cc.model.osobe.OdraslaOsoba;
import org.unibl.etf.cc.model.osobe.StarijaOsoba;
import org.unibl.etf.cc.utility.PathFile;

public final class Kreator implements PathFile {

	private static List<Stanovnik> listaStanovnika;
	private static List<Kuca> listaKuca;
	private static List<KontrolniPunkt> listaKontrolnihPunktova;
	private static List<Ambulanta> listaAmbulanti;
	private static List<AmbulantnoVozilo> listaAmbulantnihVozila;

	private static List<String> putanjeDoSlikaStarijaOsobaMuskarac;
	private static List<String> putanjeDoSlikaStarijaOsobaZena;
	private static List<String> putanjeDoSlikaOdraslaOsobaMuskarac;
	private static List<String> putanjeDoSlikaOdraslaOsobaZena;
	private static List<String> putanjeDoSlikaDjecak;
	private static List<String> putanjeDoSlikaDjevojcica;
	private static List<String> putanjeDoSlikaKuca;
	private static List<String> putanjeDoSlikaAmbulanta;
	private static List<String> putanjeDoSlikaAmbulantnoVozilo;
	private static List<String> putanjeDoSlikaKontrolniPunkt;

	public Kreator() {
		super();
	}

	/**
	 * Kreiraj elemente matrice grada.
	 *
	 * @param brojPojedinihElemenata 
	 * 		- lista ciji elementi u tacno utvrdjenom redoslijedu predstavljaju broj elemenata matrice grada koje je potrebno kreirati.
	 * 		  Prosledjuje se od strane klase UnosPodataka.
	 */
	public static void kreirajElemente(ObservableList<Integer> brojPojedinihElemenata) {
		inicijalizujAtribute();
		ucitajPutanjeSlika();
		kreirajStareOsobe(brojPojedinihElemenata.get(0));
		kreirajOdrasleOsobe(brojPojedinihElemenata.get(1));
		kreirajDjecu(brojPojedinihElemenata.get(2));
		kreirajKuce(brojPojedinihElemenata.get(3));
		rasporediStanovnikePoKucama(brojPojedinihElemenata.get(0), brojPojedinihElemenata.get(1),
				brojPojedinihElemenata.get(2), brojPojedinihElemenata.get(3));
		kreirajKontrolnePunktove(brojPojedinihElemenata.get(4));
		kreirajAmbulante(brojPojedinihElemenata.get(5));

	}

	private static void inicijalizujAtribute() {
		listaStanovnika = Collections.synchronizedList(new ArrayList<Stanovnik>());
		listaKuca = Collections.synchronizedList(new ArrayList<Kuca>());
		listaKontrolnihPunktova = Collections.synchronizedList(new ArrayList<KontrolniPunkt>());
		listaAmbulanti = Collections.synchronizedList(new ArrayList<Ambulanta>());
		listaAmbulantnihVozila = Collections.synchronizedList(new ArrayList<AmbulantnoVozilo>());
	}

	private static void kreirajStareOsobe(int brojStarihOsoba) {
		Stanovnik stanovnik = null;
		for (int i = 0; i < brojStarihOsoba; i++) {
			stanovnik = new StarijaOsoba();
			if (Stanovnik.Pol.MUSKI.equals(stanovnik.getPol()))
				stanovnik.postaviSliku(putanjeDoSlikaStarijaOsobaMuskarac, false);
			else
				stanovnik.postaviSliku(putanjeDoSlikaStarijaOsobaZena, false);
			listaStanovnika.add(stanovnik);
		}
	}

	private static void kreirajOdrasleOsobe(int brojOdraslihOsoba) {
		Stanovnik stanovnik = null;
		for (int i = 0; i < brojOdraslihOsoba; i++) {
			stanovnik = new OdraslaOsoba();
			if (Stanovnik.Pol.MUSKI.equals(stanovnik.getPol()))
				stanovnik.postaviSliku(putanjeDoSlikaOdraslaOsobaMuskarac, false);
			else
				stanovnik.postaviSliku(putanjeDoSlikaOdraslaOsobaZena, false);
			listaStanovnika.add(stanovnik);
		}
	}

	private static void kreirajDjecu(int brojDjece) {
		Stanovnik stanovnik = null;
		for (int i = 0; i < brojDjece; i++) {
			stanovnik = new Dijete();
			if (Stanovnik.Pol.MUSKI.equals(stanovnik.getPol()))
				stanovnik.postaviSliku(putanjeDoSlikaDjecak, false);
			else
				stanovnik.postaviSliku(putanjeDoSlikaDjevojcica, false);
			listaStanovnika.add(stanovnik);
		}
	}

	private static void kreirajKuce(int brojKuca) {
		Kuca kuca = null;
		for (int i = 0; i < brojKuca; i++) {
			kuca = new Kuca();
			while (true) {
				int pozicijaX = ThreadLocalRandom.current().nextInt(1, Grad.getDIMENZIJA_GRADA() - 1);
				int pozicijaY = ThreadLocalRandom.current().nextInt(1, Grad.getDIMENZIJA_GRADA() - 1);
				if (Grad.praznoPoljeZaPostavljanjeElementa(pozicijaX, pozicijaY)) {
					Grad.postaviElement(pozicijaX, pozicijaY, kuca);
					kuca.postaviPozicijuElementu(pozicijaX, pozicijaY);
					kuca.postaviSliku(putanjeDoSlikaKuca, true);
					listaKuca.add(kuca);
					break;
				}
			}
		}
	}

	private static void rasporediStanovnikePoKucama(int brojStarih, int brojOdraslih, int brojDjece, int brojKuca) {
		int brojStanovnika = listaStanovnika.size();
		int brojac = 0;
		while (brojac < brojStanovnika) {
			int slucajanIzborKuce = ThreadLocalRandom.current().nextInt(0, brojKuca);
			Stanovnik stanovnik = listaStanovnika.get(brojac);
			Kuca kuca = listaKuca.get(slucajanIzborKuce);
			if (!(stanovnik instanceof Dijete && kuca.getUkucani().isEmpty())) {
				kuca.getUkucani().add(stanovnik.getId());
				kuca.povecajBrojUkucana();
				stanovnik.setIdKuca(kuca.getId());
				stanovnik.setPozicijaX(kuca.getPozicijaX());
				stanovnik.setPozicijaY(kuca.getPozicijaY());
				stanovnik.postaviRadijusKretanja();
				brojac++;
			}
		}
	}

	private static void kreirajKontrolnePunktove(int brojKontrolnihPunktova) {
		KontrolniPunkt kontrolniPunkt = null;
		for (int i = 0; i < brojKontrolnihPunktova; i++) {
			kontrolniPunkt = new KontrolniPunkt("Kontrolni punkt: " + (i + 1));
			while (true) {
				int pozicijaX = ThreadLocalRandom.current().nextInt(1, Grad.getDIMENZIJA_GRADA() - 1);
				int pozicijaY = ThreadLocalRandom.current().nextInt(1, Grad.getDIMENZIJA_GRADA() - 1);
				if (Grad.praznoPoljeZaPostavljanjeElementa(pozicijaX, pozicijaY)) {
					Grad.postaviElement(pozicijaX, pozicijaY, kontrolniPunkt);
					kontrolniPunkt.postaviPozicijuElementu(pozicijaX, pozicijaY);
					kontrolniPunkt.postaviSliku(putanjeDoSlikaKontrolniPunkt, false);
					listaKontrolnihPunktova.add(kontrolniPunkt);
					Grad.postaviPoljeUDometKontrolnogPunkta(pozicijaX, pozicijaY, true);
					postaviRadijusOkoKontrolnogPunkta(pozicijaX, pozicijaY);
					break;
				}
			}
		}
	}

	private static void postaviRadijusOkoKontrolnogPunkta(int x, int y) {
		for (int i = x - 1; i < x + 2; i++)
			for (int j = y - 1; j < y + 2; j++)
				if (Grad.uGranicamaDozvoljenogKretanjaStanovnika(i, j) && Grad.praznoPoljeZaPostavljanjeElementa(i, j))
					Grad.postaviPoljeUDometKontrolnogPunkta(i, j, true);
	}

	private static void kreirajAmbulante(int brojAmbulantnihVozila) {

		int klc = brojAmbulantnihVozila / 4;
		int ost = brojAmbulantnihVozila % 4;
		int[] brojVozilaPoAmbulanti = { klc, klc, klc, klc };
		for (int i = 0; i < ost; i++)
			brojVozilaPoAmbulanti[i]++;

		int dimenzija = Grad.getDIMENZIJA_GRADA();

		Ambulanta ambulanta1 = new Ambulanta();
		Grad.postaviElement(0, 0, ambulanta1);
		ambulanta1.postaviPozicijuElementu(0, 0);
		ambulanta1.kreirajAmbulantnaVozila(brojVozilaPoAmbulanti[0], false);
		ambulanta1.postaviSliku(putanjeDoSlikaAmbulanta, false);
		listaAmbulanti.add(ambulanta1);

		Ambulanta ambulanta2 = new Ambulanta();
		Grad.postaviElement(0, dimenzija - 1, ambulanta2);
		ambulanta2.postaviPozicijuElementu(0, dimenzija - 1);
		ambulanta2.kreirajAmbulantnaVozila(brojVozilaPoAmbulanti[1], false);
		ambulanta2.postaviSliku(putanjeDoSlikaAmbulanta, false);
		listaAmbulanti.add(ambulanta2);

		Ambulanta ambulanta3 = new Ambulanta();
		Grad.postaviElement(dimenzija - 1, 0, ambulanta3);
		ambulanta3.postaviPozicijuElementu(dimenzija - 1, 0);
		ambulanta3.kreirajAmbulantnaVozila(brojVozilaPoAmbulanti[2], false);
		ambulanta3.postaviSliku(putanjeDoSlikaAmbulanta, false);
		listaAmbulanti.add(ambulanta3);

		Ambulanta ambulanta4 = new Ambulanta();
		Grad.postaviElement(dimenzija - 1, dimenzija - 1, ambulanta4);
		ambulanta4.postaviPozicijuElementu(dimenzija - 1, dimenzija - 1);
		ambulanta4.kreirajAmbulantnaVozila(brojVozilaPoAmbulanti[3], false);
		ambulanta4.postaviSliku(putanjeDoSlikaAmbulanta, false);
		listaAmbulanti.add(ambulanta4);

		ucitajAmbulantnaVozilaNaMapu();
	}

	private static void ucitajAmbulantnaVozilaNaMapu() {
		listaAmbulanti.forEach(ambulanta -> {
			for (String idAmbulantnoVozilo : ambulanta.getListaIdAmbulantnihVozila()) {
				AmbulantnoVozilo ambulantnoVozilo = ambulanta.vratiAmbulantnoVoziloNaOsnovuId(idAmbulantnoVozilo);
				ambulantnoVozilo.postaviSliku(putanjeDoSlikaAmbulantnoVozilo, true);
			}
		});
	}

	public static void kreirajNovuAmbulantu() {
		int brojVozila = ThreadLocalRandom.current().nextInt(1, 4);
		Ambulanta ambulanta = new Ambulanta();

		while (true) {
			int[] pozicije = odaberiPozicijeZaAmbulantu();
			int slucajnaPozicijaX = pozicije[0];
			int slucajnaPozicijaY = pozicije[1];

			if (Grad.praznoPoljeZaPostavljanjeElementa(slucajnaPozicijaX, slucajnaPozicijaY)) {
				Grad.postaviElement(slucajnaPozicijaX, slucajnaPozicijaY, ambulanta);
				ambulanta.postaviPozicijuElementu(slucajnaPozicijaX, slucajnaPozicijaY);
				ambulanta.postaviSliku(putanjeDoSlikaAmbulanta, false);
				ambulanta.kreirajAmbulantnaVozila(brojVozila, true);
				listaAmbulanti.add(ambulanta);

				for (String idAmbulantnoVozilo : ambulanta.getListaIdAmbulantnihVozila()) {
					AmbulantnoVozilo ambulantnoVozilo = ambulanta.vratiAmbulantnoVoziloNaOsnovuId(idAmbulantnoVozilo);
					ambulantnoVozilo.postaviSliku(putanjeDoSlikaAmbulantnoVozilo, true);
					listaAmbulantnihVozila.add(ambulantnoVozilo);
				}
				break;
			}
		}
		SistemZaNadzor.dodajUMapuNovuAmbulantu(ambulanta);

	}

	private static int[] odaberiPozicijeZaAmbulantu() {
		int[] pozicije = new int[2];
		int slucajnaStranaGrada = ThreadLocalRandom.current().nextInt(0, 4);
		switch (slucajnaStranaGrada) {
		case 0:
			pozicije[0] = 0;
			pozicije[1] = ThreadLocalRandom.current().nextInt(1, Grad.getDIMENZIJA_GRADA() - 1);
			break;
		case 1:
			pozicije[0] = Grad.getDIMENZIJA_GRADA() - 1;
			pozicije[1] = ThreadLocalRandom.current().nextInt(1, Grad.getDIMENZIJA_GRADA() - 1);
			break;
		case 2:
			pozicije[0] = ThreadLocalRandom.current().nextInt(1, Grad.getDIMENZIJA_GRADA() - 1);
			pozicije[1] = 0;
			break;
		case 3:
			pozicije[0] = ThreadLocalRandom.current().nextInt(1, Grad.getDIMENZIJA_GRADA() - 1);
			pozicije[1] = Grad.getDIMENZIJA_GRADA() - 1;
			break;
		}
		return pozicije;
	}

	private static void ucitajPutanjeSlika() {

		putanjeDoSlikaStarijaOsobaMuskarac = new ArrayList<>();
		putanjeDoSlikaStarijaOsobaMuskarac.add(new File(PUTANJA_DO_SLIKE_STARIJA_OSOBA_MUSKARAC).toURI().toString());

		putanjeDoSlikaStarijaOsobaZena = new ArrayList<>();
		putanjeDoSlikaStarijaOsobaZena.add(new File(PUTANJA_DO_SLIKE_STARIJA_OSOBA_ZENA).toURI().toString());

		putanjeDoSlikaOdraslaOsobaMuskarac = new ArrayList<>();
		putanjeDoSlikaOdraslaOsobaMuskarac.add(new File(PUTANJA_DO_SLIKE_ODRASLA_OSOBA_MUSKARAC).toURI().toString());

		putanjeDoSlikaOdraslaOsobaZena = new ArrayList<>();
		putanjeDoSlikaOdraslaOsobaZena.add(new File(PUTANJA_DO_SLIKE_ODRASLA_OSOBA_ZENA).toURI().toString());

		putanjeDoSlikaDjecak = new ArrayList<>();
		putanjeDoSlikaDjecak.add(new File(PUTANJA_DO_SLIKE_DJECAK).toURI().toString());

		putanjeDoSlikaDjevojcica = new ArrayList<>();
		putanjeDoSlikaDjevojcica.add(new File(PUTANJA_DO_SLIKE_DJEVOJCICA).toURI().toString());

		putanjeDoSlikaKuca = new ArrayList<>();
		putanjeDoSlikaKuca.add(new File(PUTANJA_DO_SLIKE_KUCA_1).toURI().toString());
		putanjeDoSlikaKuca.add(new File(PUTANJA_DO_SLIKE_KUCA_2).toURI().toString());
		putanjeDoSlikaKuca.add(new File(PUTANJA_DO_SLIKE_KUCA_3).toURI().toString());

		putanjeDoSlikaAmbulanta = new ArrayList<>();
		putanjeDoSlikaAmbulanta.add(new File(PUTANJA_DO_SLIKE_AMBULANTA).toURI().toString());

		putanjeDoSlikaAmbulantnoVozilo = new ArrayList<>();
		putanjeDoSlikaAmbulantnoVozilo.add(new File(PUTANJA_DO_SLIKE_AMBULANTNO_VOZILO_ISTOK).toURI().toString());
		putanjeDoSlikaAmbulantnoVozilo.add(new File(PUTANJA_DO_SLIKE_AMBULANTNO_VOZILO_ZAPAD).toURI().toString());
		putanjeDoSlikaAmbulantnoVozilo.add(new File(PUTANJA_DO_SLIKE_AMBULANTNO_VOZILO_SJEVER).toURI().toString());
		putanjeDoSlikaAmbulantnoVozilo.add(new File(PUTANJA_DO_SLIKE_AMBULANTNO_VOZILO_JUG).toURI().toString());

		putanjeDoSlikaKontrolniPunkt = new ArrayList<>();
		putanjeDoSlikaKontrolniPunkt.add(new File(PUTANJA_DO_SLIKE_KONTROLNI_PUNKT).toURI().toString());

	}

	public static List<Stanovnik> getListaStanovnika() {
		return listaStanovnika;
	}

	public static void setListaStanovnika(List<Stanovnik> listaStanovnika) {
		Kreator.listaStanovnika = listaStanovnika;
	}

	public static List<Kuca> getListaKuca() {
		return listaKuca;
	}

	public static void setListaKuca(List<Kuca> listaKuca) {
		Kreator.listaKuca = listaKuca;
	}

	public static List<KontrolniPunkt> getListaKontrolnihPunktova() {
		return listaKontrolnihPunktova;
	}

	public static void setListaKontrolnihPunktova(List<KontrolniPunkt> listaKontrolnihPunktova) {
		Kreator.listaKontrolnihPunktova = listaKontrolnihPunktova;
	}

	public static List<Ambulanta> getListaAmbulanti() {
		return listaAmbulanti;
	}

	public static void setListaAmbulanti(List<Ambulanta> listaAmbulanti) {
		Kreator.listaAmbulanti = listaAmbulanti;
	}

	public static List<AmbulantnoVozilo> getListaAmbulantnihVozila() {
		return listaAmbulantnihVozila;
	}

	public static void setListaAmbulantnihVozila(List<AmbulantnoVozilo> listaAmbulantnihVozila) {
		Kreator.listaAmbulantnihVozila = listaAmbulantnihVozila;
	}

}
