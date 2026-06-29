package org.unibl.etf.cc.simulation;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

import org.unibl.etf.cc.controller.SistemZaNadzor;
import org.unibl.etf.cc.model.alarm.Alarm;
import org.unibl.etf.cc.model.elementi.Ambulanta;
import org.unibl.etf.cc.model.elementi.AmbulantnoVozilo;
import org.unibl.etf.cc.model.elementi.AmbulantnoVozilo.StanjeVozila;
import org.unibl.etf.cc.model.elementi.AmbulantnoVozilo.StranaKretanjaVozila;
import org.unibl.etf.cc.model.elementi.Kuca;
import org.unibl.etf.cc.model.osobe.Stanovnik;
import org.unibl.etf.cc.model.osobe.Stanovnik.StanjeStanovnika;
import org.unibl.etf.cc.model.osobe.Stanovnik.StranaKretanjaStanovnika;
import org.unibl.etf.cc.utility.FileLogger;
import org.unibl.etf.cc.utility.FileWatcher;
import org.unibl.etf.cc.utility.Node;
import org.unibl.etf.cc.utility.RandomEnum;

public class Nadzirac {

	private static ScheduledThreadPoolExecutor izvrsiteljPromjeneTemperature;
	private static ExecutorService izvrsiteljPokretanjaSimulacije;

	private static boolean izvrsavajProgram = false;
	private static boolean pauziraj = false;

	private static ArrayList<Stanovnik> listaZarazenih = new ArrayList<Stanovnik>();
	private static ArrayList<Stanovnik> listaOporavljenih = new ArrayList<Stanovnik>();

	private static ConcurrentLinkedDeque<Alarm> aktivniAlarmi = new ConcurrentLinkedDeque<Alarm>();
	
	public static void promjeniTemperaturuStanovnika() {
		Thread radnaNit = new Thread() {
			@Override
			public void run() {
				Kreator.getListaStanovnika().forEach(stanovnik -> stanovnik.izmjeriTjelesnuTemperaturu());
			}
		};
		radnaNit.setDaemon(true);
		izvrsiteljPromjeneTemperature = new ScheduledThreadPoolExecutor(1);
		izvrsiteljPromjeneTemperature.scheduleAtFixedRate(radnaNit, 30, 30, TimeUnit.SECONDS);
	}	
	
	public static void pokreniSimulaciju() {
		setIzvrsavajProgram(true);
		Thread radnaNit = new Thread() {
			@Override
			public void run() {
				while (izvrsavajProgram) {
					try {
						Kreator.getListaStanovnika().forEach(stanovnik -> {
							if (!pauziraj) {
								switch (stanovnik.getStanjeStanovnika()) {

								case U_KUCI:
								case U_POKRETU:
									RandomEnum<StranaKretanjaStanovnika> r = new RandomEnum<StranaKretanjaStanovnika>(StranaKretanjaStanovnika.class);
									Stanovnik.StranaKretanjaStanovnika stranaKretanja = r.random();
									stanovnik.pomjeriStanovnika(stranaKretanja);
									break;
								
								case CEKANJE_NA_VOZILO:
									break;
								
								case U_VOZILU_KA_AMBULANTI:
									break;
								
								case U_AMBULANTI:
									String brojMjerenja = odrediBrojMjerenja(stanovnik.getRedTjelesnihTemperatura());
									Double prosjecnaTemperatura = izracunajProsjecnuTemperaturuPacijenta(
											stanovnik.getRedTjelesnihTemperatura());

									Ambulanta ambulanta = stanovnik.amublantaUKojojBoraviPacijent();
									if (prosjecnaTemperatura <= 37 && brojMjerenja.contains("tri")
											&& ambulanta.imaTrenutnoSlobodnoVozilo()) {

										Kuca kucaPacijenta = stanovnik.vratiSopstvenuKucu();
										AmbulantnoVozilo ambulantnoVozilo = ambulanta.vratiDostupnoVozilo();
										Node polaziste = new Node(stanovnik.getPozicijaX(), stanovnik.getPozicijaY());
										Node odrediste = new Node(kucaPacijenta.getPozicijaX(),
												kucaPacijenta.getPozicijaY());
										ambulantnoVozilo.setPolaziste(polaziste);
										ambulantnoVozilo.setOdrediste(odrediste);

										if (ambulantnoVozilo.odrediNajkracuPutanju(polaziste, odrediste)) {

											stanovnik.setStanjeStanovnika(StanjeStanovnika.U_VOZILU_KA_KUCI);
											stanovnik.getRedTjelesnihTemperatura().clear();

											kucaPacijenta.prikazPodataka();

											ambulantnoVozilo.setIdPacijenta(stanovnik.getId());
											ambulantnoVozilo.setStanjeVozila(StanjeVozila.POVRATAK_KUCI_PACIJENTA);

											ambulanta.oslobodiSlobodnoMjesto();
											
											ambulanta.getListaIdTrenutnihPacijenata().remove(stanovnik.getId());
											ambulanta.prikazPodataka();
											
											SistemZaNadzor.ispisiPoruku(stanovnik + "je uspjesno izlecen.");
											FileWatcher.upisiPodatkeONovomOporavljenom();
											FileWatcher.ucitajPodatkeOBrojuZarazenihIOporavljenih();
											listaOporavljenih.add(stanovnik);

										}
									}
									break;
									
								case U_VOZILU_KA_KUCI:
									break;
									
								case POVRATAK_KUCI:
									if (stanovnik.getRedStranaKretanjaStanovnika().isEmpty()) {
										Node polaziste = new Node(stanovnik.getPozicijaX(), stanovnik.getPozicijaY());
										Kuca kuca = stanovnik.vratiSopstvenuKucu();
										Node odrediste = new Node(kuca.getPozicijaX(), kuca.getPozicijaY());
										stanovnik.setPolaziste(polaziste);
										stanovnik.setOdrediste(odrediste);
										stanovnik.odrediNajkracuPutanju(stanovnik.getPolaziste(), stanovnik.getOdrediste());
									} else {
										StranaKretanjaStanovnika stranaKretanjaPriOdlaskuUKarantin = stanovnik.getRedStranaKretanjaStanovnika().peek();
										stanovnik.pomjeriStanovnika(stranaKretanjaPriOdlaskuUKarantin);
									}
									break;
								case U_KARANTINU:
									
									stanovnik.getRedStranaKretanjaStanovnika().clear();
									break;
								}
							}
						});

						Kreator.getListaAmbulantnihVozila().forEach(ambulantnoVozilo -> {
							if (!pauziraj) {
								switch (ambulantnoVozilo.getStanjeVozila()) {

								case SLOBODNO:
									ambulantnoVozilo.getSlika().setVisible(false);
									break;
								
								case POKUPI_PACIJENTA:
									StranaKretanjaVozila stranaKretanjaPokupiPacijenta = ambulantnoVozilo.getRedStranaKretanjaVozila().poll();
									if (stranaKretanjaPokupiPacijenta != null)
										ambulantnoVozilo.pomjeriVozilo(stranaKretanjaPokupiPacijenta);
									else {
										ambulantnoVozilo.setStanjeVozila(StanjeVozila.HOSPITALIZACIJA_PACIJENTA);										
										Stanovnik pacijent = Stanovnik.vratiStanovnikaNaOsnovuId(ambulantnoVozilo.getIdPacijenta());
										pacijent.getSlika().setVisible(false);
										pacijent.setStanjeStanovnika(StanjeStanovnika.U_VOZILU_KA_AMBULANTI);
										Kuca kucaPacijenta = pacijent.vratiSopstvenuKucu();
										kucaPacijenta.prikazPodataka();
									}
									break;
								
								case HOSPITALIZACIJA_PACIJENTA:
									if (ambulantnoVozilo.getRedStranaKretanjaVozila().isEmpty()
											&& ambulantnoVozilo.isPocetakHospitalizacije()) {

										Node pomocniCvor = ambulantnoVozilo.getOdrediste();
										ambulantnoVozilo.setOdrediste(ambulantnoVozilo.getPolaziste());
										ambulantnoVozilo.setPolaziste(pomocniCvor);

										if (ambulantnoVozilo.odrediNajkracuPutanju(ambulantnoVozilo.getPolaziste(), ambulantnoVozilo.getOdrediste()))
											ambulantnoVozilo.setPocetakHospitalizacije(false);

									} else if (ambulantnoVozilo.getRedStranaKretanjaVozila().isEmpty()
											&& !ambulantnoVozilo.isPocetakHospitalizacije()) {
										ambulantnoVozilo.setStanjeVozila(StanjeVozila.SLOBODNO);
										ambulantnoVozilo.setPocetakHospitalizacije(true);
										Stanovnik pacijent = Stanovnik.vratiStanovnikaNaOsnovuId(ambulantnoVozilo.getIdPacijenta());
										pacijent.setStanjeStanovnika(StanjeStanovnika.U_AMBULANTI);
										Kuca kucaPacijenta = pacijent.vratiSopstvenuKucu();
										kucaPacijenta.prikazPodataka();

										pacijent.postaviPozicijuElementu(ambulantnoVozilo.getPozicijaX(), ambulantnoVozilo.getPozicijaY());
										pacijent.getRedTjelesnihTemperatura().push(pacijent.getTjelesnaTemperatura());
										Ambulanta ambulanta = ambulantnoVozilo.vratiSopstvenuAmbulantu();
										ambulanta.getListaIdTrenutnihPacijenata().add(pacijent.getId());
										ambulanta.prikazPodataka();

										FileWatcher.upisiPodatkeONovomZarazenom();
										FileWatcher.ucitajPodatkeOBrojuZarazenihIOporavljenih();
										listaZarazenih.add(pacijent);
										
									} else {
										StranaKretanjaVozila smjerKretanjaHospitalizacija = ambulantnoVozilo.getRedStranaKretanjaVozila().poll();
										ambulantnoVozilo.pomjeriVozilo(smjerKretanjaHospitalizacija);
									}
									break;
								
								case POVRATAK_KUCI_PACIJENTA:
									Stanovnik pacijent = Stanovnik.vratiStanovnikaNaOsnovuId(ambulantnoVozilo.getIdPacijenta());
									Kuca kucaPacijenta = pacijent.vratiSopstvenuKucu();
									ambulantnoVozilo.getSlika().setVisible(true);
									StranaKretanjaVozila stranaKretanjaVratiPacijenta = ambulantnoVozilo.getRedStranaKretanjaVozila().poll();
									if (stranaKretanjaVratiPacijenta != null)
										ambulantnoVozilo.pomjeriVozilo(stranaKretanjaVratiPacijenta);
									else {
										ambulantnoVozilo.setStanjeVozila(StanjeVozila.POVRATAK_U_GARAZU);
										if (nemaViseZarazenihUDatojKuci(kucaPacijenta))
											oslobodiUkucaneKarantina(kucaPacijenta);
										pacijent.setStanjeStanovnika(StanjeStanovnika.U_KUCI);
										pacijent.postaviPozicijuElementu(kucaPacijenta.getPozicijaX(), kucaPacijenta.getPozicijaY());
										kucaPacijenta.prikazPodataka();
									}
									break;
								
								case POVRATAK_U_GARAZU:
									if (ambulantnoVozilo.getRedStranaKretanjaVozila().isEmpty()
											&& ambulantnoVozilo.isPocetakHospitalizacije()) {

										Node pomocniCvor = ambulantnoVozilo.getOdrediste();
										ambulantnoVozilo.setOdrediste(ambulantnoVozilo.getPolaziste());
										ambulantnoVozilo.setPolaziste(pomocniCvor);

										if(ambulantnoVozilo.odrediNajkracuPutanju(ambulantnoVozilo.getPolaziste(), ambulantnoVozilo.getOdrediste()))
											ambulantnoVozilo.setPocetakHospitalizacije(false);

									} else if (ambulantnoVozilo.getRedStranaKretanjaVozila().isEmpty()
											&& !ambulantnoVozilo.isPocetakHospitalizacije()) {
										ambulantnoVozilo.setStanjeVozila(StanjeVozila.SLOBODNO);
										ambulantnoVozilo.setPocetakHospitalizacije(true);

									} else {
										StranaKretanjaVozila smjerKretanjaHospitalizacija = ambulantnoVozilo
												.getRedStranaKretanjaVozila().poll();
										ambulantnoVozilo.pomjeriVozilo(smjerKretanjaHospitalizacija);
									}
									break;
								}
							}
						});

					} catch (Exception e) {					
						FileLogger.log(Level.SEVERE, null, e);
					}
				}

			}

		};
		izvrsiteljPokretanjaSimulacije = Executors.newCachedThreadPool();
		izvrsiteljPokretanjaSimulacije.submit(radnaNit);
	}

	public static String odrediBrojMjerenja(ArrayDeque<Double> redTemperatura) {
		String brojMjerenja = "";
		switch (redTemperatura.size()) {
		case 1:
			brojMjerenja = "jedan";
			break;
		case 2:
			brojMjerenja = "dva";
			break;
		case 3:
			brojMjerenja = "tri";
			break;
		default:
			brojMjerenja = "vise od tri";
			break;
		}
		return brojMjerenja;
	}
	
	public static Double izracunajProsjecnuTemperaturuPacijenta(ArrayDeque<Double> redTemperatura) {
		DecimalFormat df = new DecimalFormat("#0.00");
		DecimalFormatSymbols dfs = df.getDecimalFormatSymbols();
		dfs.setDecimalSeparator('.');
		df.setDecimalFormatSymbols(dfs);
		Double suma = 0d;
		Double temperatura = 0d;
		int brojElemenata = 0;
		LinkedList<Double> listaTemperatura = new LinkedList<>(redTemperatura);
		for (int i = 0; i < 3; i++) {
			temperatura = listaTemperatura.poll();
			if (temperatura != null) {
				suma += temperatura;
				brojElemenata++;
			}
		}
		return Double.parseDouble(df.format(suma / brojElemenata));
	}
	
	private static boolean nemaViseZarazenihUDatojKuci(Kuca kucaPacijenta) {
		boolean nemaViseZarazenih = false;
		for (String idUkucanina : kucaPacijenta.getUkucani()) {
			Stanovnik ukucanin = kucaPacijenta.pronadjiUkucanina(idUkucanina);
			if (!(StanjeStanovnika.U_KARANTINU.equals(ukucanin.getStanjeStanovnika())
					|| StanjeStanovnika.U_VOZILU_KA_KUCI.equals(ukucanin.getStanjeStanovnika())))
				return nemaViseZarazenih;
		}
		nemaViseZarazenih = true;
		return nemaViseZarazenih;
	}

	private static void oslobodiUkucaneKarantina(Kuca kucaPacijenta) {
		kucaPacijenta.getUkucani().forEach(idUkucanina -> {
			Stanovnik ukucanin = kucaPacijenta.pronadjiUkucanina(idUkucanina);
			if (StanjeStanovnika.U_KARANTINU.equals(ukucanin.getStanjeStanovnika()))
				ukucanin.setStanjeStanovnika(StanjeStanovnika.U_KUCI);
		});
	}

	public static boolean isIzvrsavajProgram() {
		return izvrsavajProgram;
	}

	public static void setIzvrsavajProgram(boolean izvrsavajProgram) {
		Nadzirac.izvrsavajProgram = izvrsavajProgram;
	}

	public static boolean isPauziraj() {
		return pauziraj;
	}

	public static void setPauziraj(boolean pauziraj) {
		Nadzirac.pauziraj = pauziraj;
	}

	public static ArrayList<Stanovnik> getListaZarazenih() {
		return listaZarazenih;
	}

	public static void setListaZarazenih(ArrayList<Stanovnik> listaZarazenih) {
		Nadzirac.listaZarazenih = listaZarazenih;
	}

	public static ArrayList<Stanovnik> getListaOporavljenih() {
		return listaOporavljenih;
	}

	public static void setListaOporavljenih(ArrayList<Stanovnik> listaOporavljenih) {
		Nadzirac.listaOporavljenih = listaOporavljenih;
	}

	public static ConcurrentLinkedDeque<Alarm> getAktivniAlarmi() {
		return aktivniAlarmi;
	}

	public static void setAktivniAlarmi(ConcurrentLinkedDeque<Alarm> aktivniAlarmi) {
		Nadzirac.aktivniAlarmi = aktivniAlarmi;
	}

	public static ExecutorService getIzvrsiteljPokretanjaSimulacije() {
		return izvrsiteljPokretanjaSimulacije;
	}

	public static void setIzvrsiteljPokretanjaSimulacije(ExecutorService izvrsiteljPokretanjaSimulacije) {
		Nadzirac.izvrsiteljPokretanjaSimulacije = izvrsiteljPokretanjaSimulacije;
	}
	
}
