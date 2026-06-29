package org.unibl.etf.cc.utility;

import java.io.*;
import java.util.*;
import java.util.logging.Level;

public class FileWatcher implements PathFile {

	private static int ukupanBrojZarazenih;
	private static int brojAktivnihSlucajeva;
	private static int brojOporavljenih;

	public static void ucitajPodatkeOBrojuZarazenihIOporavljenih() {
		Properties properties = new Properties();

		try (InputStream ulaz = new FileInputStream(PUTANJA_DO_PODATAKA_O_BROJU_ZARAZENIH)) {
			properties.load(ulaz);
			ukupanBrojZarazenih = Integer.parseInt(properties.getProperty("UKUPAN_BROJ_ZARAZENIH"));
			brojAktivnihSlucajeva = Integer.parseInt(properties.getProperty("BROJ_AKTIVNIH_SLUCAJEVA"));
			brojOporavljenih = Integer.parseInt(properties.getProperty("BROJ_OPORAVLJENIH"));
		} catch (IOException ex) {
			FileLogger.log(Level.SEVERE, "Navedena putanja nije odgovarajuca.", ex);
		}
	}

	public static void upisiPodatkeONovomZarazenom() {
		Properties properties = new Properties();
		try (FileOutputStream izlaz = new FileOutputStream(PUTANJA_DO_PODATAKA_O_BROJU_ZARAZENIH)) {
			properties.setProperty("UKUPAN_BROJ_ZARAZENIH", String.valueOf(ukupanBrojZarazenih + 1));
			properties.setProperty("BROJ_AKTIVNIH_SLUCAJEVA", String.valueOf(brojAktivnihSlucajeva + 1));
			properties.setProperty("BROJ_OPORAVLJENIH", String.valueOf(brojOporavljenih));
			properties.store(izlaz, "Podaci o broju zarazenih, broju oporavljenih i broju aktivnih slucajeva");
		} catch (IOException ex) {
			FileLogger.log(Level.SEVERE, "Navedena putanja nije odgovarajuca.", ex);
		} 
	}

	public static void upisiPodatkeONovomOporavljenom() {
		Properties properties = new Properties();
		try (FileOutputStream izlaz = new FileOutputStream(PUTANJA_DO_PODATAKA_O_BROJU_ZARAZENIH)) {
			properties.setProperty("UKUPAN_BROJ_ZARAZENIH", String.valueOf(ukupanBrojZarazenih));
			properties.setProperty("BROJ_AKTIVNIH_SLUCAJEVA", String.valueOf(brojAktivnihSlucajeva - 1));
			properties.setProperty("BROJ_OPORAVLJENIH", String.valueOf(brojOporavljenih + 1));
			properties.store(izlaz, "Podaci o broju zarazenih, broju oporavljenih i broju aktivnih slucajeva");
		} catch (IOException ex) {
			FileLogger.log(Level.SEVERE, "Navedena putanja nije odgovarajuca.", ex);
		}
	}
	
	public static void ponistiPodatkeOBrojuZarazenihIOporavljenih() {
		Properties properties = new Properties();
		try (FileOutputStream izlaz = new FileOutputStream(PUTANJA_DO_PODATAKA_O_BROJU_ZARAZENIH)) {
			properties.setProperty("UKUPAN_BROJ_ZARAZENIH", String.valueOf(0));
			properties.setProperty("BROJ_AKTIVNIH_SLUCAJEVA", String.valueOf(0));
			properties.setProperty("BROJ_OPORAVLJENIH", String.valueOf(0));
			properties.store(izlaz, "Podaci o broju zarazenih, broju oporavljenih i broju aktivnih slucajeva");
		} catch (IOException ex) {
			FileLogger.log(Level.SEVERE, "Navedena putanja nije odgovarajuca.", ex);
		}
	}

	public static int getUkupanBrojZarazenih() {
		return ukupanBrojZarazenih;
	}

	public static void setUkupanBrojZarazenih(int ukupanBrojZarazenih) {
		FileWatcher.ukupanBrojZarazenih = ukupanBrojZarazenih;
	}

	public static int getBrojAktivnihSlucajeva() {
		return brojAktivnihSlucajeva;
	}

	public static void setBrojAktivnihSlucajeva(int brojAktivnihSlucajeva) {
		FileWatcher.brojAktivnihSlucajeva = brojAktivnihSlucajeva;
	}

	public static int getBrojOporavljenih() {
		return brojOporavljenih;
	}

	public static void setBrojOporavljenih(int brojOporavljenih) {
		FileWatcher.brojOporavljenih = brojOporavljenih;
	}

}
