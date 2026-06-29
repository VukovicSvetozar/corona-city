package org.unibl.etf.cc.model.osobe;

import java.io.IOException;
import java.time.Year;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Level;

import org.unibl.etf.cc.controller.SistemZaNadzor;
import org.unibl.etf.cc.model.alarm.Alarm;
import org.unibl.etf.cc.model.elementi.Ambulanta;
import org.unibl.etf.cc.model.elementi.AmbulantnoVozilo;
import org.unibl.etf.cc.model.elementi.KontrolniPunkt;
import org.unibl.etf.cc.model.elementi.Kuca;
import org.unibl.etf.cc.model.grad.Element;
import org.unibl.etf.cc.model.grad.Grad;
import org.unibl.etf.cc.simulation.Kreator;
import org.unibl.etf.cc.simulation.Nadzirac;
import org.unibl.etf.cc.utility.FileLogger;
import org.unibl.etf.cc.utility.Node;
import org.unibl.etf.cc.utility.PathFile;
import org.unibl.etf.cc.utility.RandomEnum;

import javafx.animation.PathTransition;
import javafx.scene.shape.LineTo;
import javafx.scene.shape.MoveTo;
import javafx.util.Duration;

public abstract class Stanovnik extends Element implements PathFile {

	private static final long serialVersionUID = -6667735912517276266L;

	public enum Pol {
		MUSKI, ZENSKI
	}

	public enum StanjeStanovnika {
		U_KUCI, U_POKRETU, CEKANJE_NA_VOZILO, U_VOZILU_KA_AMBULANTI, U_AMBULANTI, U_VOZILU_KA_KUCI, POVRATAK_KUCI,
		U_KARANTINU
	}

	public enum StranaKretanjaStanovnika {
		ISTOK, ZAPAD, SJEVER, JUG
	}

	private String id;
	private Pol pol;
	private String ime;
	private String prezime;
	private Year godinaRodjenja;
	private String idKuca;

	private Double tjelesnaTemperatura;
	private ArrayDeque<Double> redTjelesnihTemperatura;

	private StanjeStanovnika stanjeStanovnika;

	/**
	 * Granice dozvoljenog radijusa kretanja stanovnika u gradu. Elementi niza
	 * predstavljaju dozvoljene granicne indekse matrice grada u sljedecem
	 * redoslijedu: lijeva, desna, gornja, donja granica.
	 */
	private int[] graniceRadijusaKretanja;

	private ArrayDeque<StranaKretanjaStanovnika> redStranaKretanjaStanovnika;
	private Node polaziste;
	private Node odrediste;

	public abstract void postaviRadijusKretanja();

	public Stanovnik() {
		odrediID();
		odrediPol();
		odrediIme();
		odrediPrezime();
		izmjeriTjelesnuTemperaturu();
		this.redTjelesnihTemperatura = new ArrayDeque<Double>();
		this.stanjeStanovnika = StanjeStanovnika.U_KUCI;
		this.redStranaKretanjaStanovnika = new ArrayDeque<StranaKretanjaStanovnika>();
	}

	private void odrediID() {
		String id = "";
		Set<String> skupId = new HashSet<>();
		Random rand = new Random();

		for (Stanovnik stanovnik : Kreator.getListaStanovnika())
			skupId.add(stanovnik.getId());

		do {
			int proizvoljanBroj = rand.nextInt(900) + 100;
			id = proizvoljanBroj + Long.toHexString(Double.doubleToLongBits(Math.random()));
		} while (!skupId.add(id));
		this.setId(id);
	}

	private void odrediPol() {
		RandomEnum<Pol> pol = new RandomEnum<Pol>(Pol.class);
		this.setPol(pol.random());
	}

	private void odrediIme() {
		Path putanja = null;
		try {
			if (Pol.MUSKI.equals(this.getPol()))
				putanja = Paths.get(PUTANJA_DO_MUSKIH_IMENA);
			else
				putanja = Paths.get(PUTANJA_DO_ZENSKIH_IMENA);
			long brojLinija = Files.lines(putanja).count();
			long slucajanRed = ThreadLocalRandom.current().nextLong(0, brojLinija);
			String ime = Files.readAllLines(putanja, StandardCharsets.UTF_8).get(Math.toIntExact(slucajanRed));
			this.setIme(ime);
		} catch (IOException e) {
			FileLogger.log(Level.SEVERE, "Nije pronadjena putanja.", e);
		}
	}

	private void odrediPrezime() {
		Path putanja = null;
		try {
			putanja = Paths.get(PUTANJA_DO_PREZIMENA);
			long brojLinija = Files.lines(putanja).count();
			long slucajanRed = ThreadLocalRandom.current().nextLong(0, brojLinija);
			String prezime = Files.readAllLines(putanja, StandardCharsets.UTF_8).get(Math.toIntExact(slucajanRed));
			this.setPrezime(prezime);
		} catch (IOException e) {
			FileLogger.log(Level.SEVERE, "Nije pronadjena putanja.", e);
		} 
	}

	public void izmjeriTjelesnuTemperaturu() {
		DecimalFormat df = new DecimalFormat("#0.00");
		DecimalFormatSymbols dfs = df.getDecimalFormatSymbols();
		dfs.setDecimalSeparator('.');
		df.setDecimalFormatSymbols(dfs);

		int vjerovatnoca = -1;
		double temperatura = -1.1;
		vjerovatnoca = ThreadLocalRandom.current().nextInt(0, 101);

		if (vjerovatnoca < 60)
			temperatura = ThreadLocalRandom.current().nextDouble(35.8, 37.0);
		else
			temperatura = ThreadLocalRandom.current().nextDouble(37.1, 41.2);
		this.setTjelesnaTemperatura(Double.parseDouble(df.format(temperatura)));

		if (StanjeStanovnika.U_AMBULANTI.equals(getStanjeStanovnika())) {
			redTjelesnihTemperatura.push(tjelesnaTemperatura);
			Ambulanta ambulanta = amublantaUKojojBoraviPacijent();
			ambulanta.prikazPodataka();
		}
	}

	public Ambulanta amublantaUKojojBoraviPacijent() {
		for (Ambulanta ambulanta : Kreator.getListaAmbulanti())
			if (prikazPozicije().equals(ambulanta.prikazPozicije()))
				return ambulanta;
		return null;
	}

	public StringBuffer kreirajPorukuZaPrikazPodataka() {
		StringBuffer poruka = new StringBuffer();
		poruka.append("id: " + id + "\n");
		poruka.append("id kuce: " + idKuca + "\n");
		poruka.append("Ime i prezime: " + ime + " " + prezime + "\n");
		poruka.append("Pol: " + pol + "\n");
		poruka.append("Godiste: " + godinaRodjenja + "\n");
		poruka.append("Pozicija: " + prikazPozicije() + "\n");
		poruka.append("TrenutnoStanje: " + stanjeStanovnika + "\n");
		poruka.append("Temperatura: " + tjelesnaTemperatura + "\n");
		return poruka;
	}

	public void pomjeriStanovnika(StranaKretanjaStanovnika stranaKretanja) {

		int novoX = this.getPozicijaX();
		int novoY = this.getPozicijaY();
		int staroX = this.getPozicijaX();
		int staroY = this.getPozicijaY();

		switch (stranaKretanja) {

		case ISTOK:
			novoY++;
			break;
		case ZAPAD:
			novoY--;
			break;
		case SJEVER:
			novoX--;
			break;
		case JUG:
			novoX++;
			break;
		}

		if (uRadijusuDozvoljenogKretanja(novoX, novoY)
				&& (StanjeStanovnika.POVRATAK_KUCI.equals(getStanjeStanovnika()) || slobodnoMjesto(novoX, novoY))) {
			postaviPozicijuElementu(novoX, novoY);
			Grad.ukloniElement(staroX, staroY, this);
			Grad.postaviElement(novoX, novoY, this);
			promjeniStanjeStanovnikaTokomKretanja(staroX, staroY);
			redStranaKretanjaStanovnika.poll();
		}

		if (pozitivanNaVirus()) {
			SistemZaNadzor.ispisiPoruku(this + "je zarazen");
			promjeniStanjaStanovnikaPoslijeZaraze();
			ukljuciAlarm();
		}

	}

	private boolean uRadijusuDozvoljenogKretanja(int pozicijaX, int pozicijaY) {
		boolean uRadijusu = false;
		if (pozicijaX < graniceRadijusaKretanja[0] || pozicijaX > graniceRadijusaKretanja[1]
				|| pozicijaY < graniceRadijusaKretanja[2] || pozicijaY > graniceRadijusaKretanja[3])
			uRadijusu = false;
		else
			uRadijusu = true;
		return uRadijusu;
	}

	private boolean slobodnoMjesto(int x, int y) {
		boolean slobodnoMjesto = false;
		if ((this instanceof Punoletstvo) && narusenPrivatanPosjed(x, y))
			return slobodnoMjesto;
		boolean praznoPolje = Grad.praznoPoljeZaPostavljanjeElementa(x, y);
		boolean stanovnik = Grad.vratiPolje(x, y).sadrziTip(Stanovnik.class);
		boolean kontrolniPunkt = Grad.vratiPolje(x, y).sadrziTip(KontrolniPunkt.class);
		if (praznoPolje || daLiJeSopstvenaKuca(x, y) || (kontrolniPunkt && !stanovnik))
			slobodnoMjesto = true;
		return slobodnoMjesto;
	}

	private boolean narusenPrivatanPosjed(int x, int y) {
		boolean starijaOsoba = false;
		boolean odraslaOsoba = false;
		boolean kuca = false;
		boolean ambulanta = false;
		boolean ambulantnoVozilo = false;
		for (int i = x - 2; i < x + 3; i++)
			for (int j = y - 2; j < y + 3; j++)
				if (Grad.uGranicamaDozvoljenogKretanjaStanovnika(i, j)
						&& (i != getPozicijaX() || j != getPozicijaY())) {
					starijaOsoba = Grad.vratiPolje(i, j).sadrziTip(StarijaOsoba.class);
					odraslaOsoba = Grad.vratiPolje(i, j).sadrziTip(OdraslaOsoba.class);
					kuca = Grad.vratiPolje(i, j).sadrziTip(Kuca.class);
					ambulanta = Grad.vratiPolje(i, j).sadrziTip(Ambulanta.class);
					ambulantnoVozilo = Grad.vratiPolje(i, j).sadrziTip(AmbulantnoVozilo.class);
					if ((starijaOsoba || odraslaOsoba) && !(kuca || ambulanta || ambulantnoVozilo))
						return true;
				}
		return false;
	}

	private boolean daLiJeSopstvenaKuca(int x, int y) {
		boolean sopstvenaKuca = false;
		for (Kuca kuca : Kreator.getListaKuca())
			if ((this.idKuca).equals(kuca.getId()) && (x == kuca.getPozicijaX()) && (y == kuca.getPozicijaY()))
				sopstvenaKuca = true;
		return sopstvenaKuca;
	}

	/**
	 * Promjena stanja stanovnika poslije realizovanog pomjeranja. Dozvoljene
	 * promjene stanja. -u slucaju da se u polju u koje stanovnik prelazi nalazi
	 * njegova sopstvena kuca: U_POKRETU -> U_KUCI POVRATAK_KUCI -> U_KARANTINU - u
	 * slucaju da se u polju u koje stanovnik prelazi ne nalazi njegova sopstvena
	 * kuca: U_KUCI -> U_POKRETU U_POKRETU -> U_POKRETU POVRATAK_KUCI ->
	 * POVRATAK_KUCI
	 * 
	 * @param x - stara x kordinata stanovnika; koristi se za pomjeranje slike.
	 * @param y - stara y kordinata stanovnika; koristi se za pomjeranje slike.
	 */
	private void promjeniStanjeStanovnikaTokomKretanja(int x, int y) {
		Kuca sopstvenaKuca = vratiSopstvenuKucu();
		if (daLiJeSopstvenaKuca(getPozicijaX(), getPozicijaY())) {
			if (StanjeStanovnika.U_POKRETU.equals(getStanjeStanovnika()))
				setStanjeStanovnika(StanjeStanovnika.U_KUCI);
			else
				setStanjeStanovnika(StanjeStanovnika.U_KARANTINU);
			pomjeranjeSlike(x, y);
			sopstvenaKuca.povecajBrojUkucana();
		} else {
			if (StanjeStanovnika.U_KUCI.equals(getStanjeStanovnika())) {
				setStanjeStanovnika(StanjeStanovnika.U_POKRETU);
				sopstvenaKuca.smanjiBrojUkucana();
			}			
			pomjeranjeSlike(x, y);
		}
			
		prikazPodataka();
		vratiSopstvenuKucu().prikazPodataka();
	}

	public Kuca vratiSopstvenuKucu() {
		for (Kuca kuca : Kreator.getListaKuca())
			if ((this.idKuca).equals(kuca.getId()))
				return kuca;
		return null;
	}
	
	private void pomjeranjeSlike(int x, int y) {
		try {

			double velicina = 540. / Grad.getDIMENZIJA_GRADA();
			getSlika().setVisible(true);

			javafx.scene.shape.Path putanja = new javafx.scene.shape.Path();
			putanja.getElements().add(new MoveTo(velicina * y + velicina / 2, velicina * x + velicina / 2));
			putanja.getElements().add(
					new LineTo(velicina * getPozicijaY() + velicina / 2, velicina * getPozicijaX() + velicina / 2));

			PathTransition pathTransitionB = new PathTransition();
			pathTransitionB.setDuration(Duration.millis(2500));
			pathTransitionB.setNode(getSlika());
			pathTransitionB.setPath(putanja);

			pathTransitionB.play();

			int vrijemePrelaskaJednogPolja = 500;
			Thread.sleep(vrijemePrelaskaJednogPolja);
		} catch (InterruptedException e) {
			FileLogger.log(Level.SEVERE, "Uspavljivanje niti.", e);
		}
	}

	private boolean pozitivanNaVirus() {
		if (getTjelesnaTemperatura() > 37.00
				&& Grad.vratiPolje(getPozicijaX(), getPozicijaY()).isuDometuKontrolnogPunkta())
			return true;
		return false;
	}

	/**
	 * Promjena stanja stanovnika poslije zaraze. Dozvoljene promjene stanja. -u
	 * slucaju da se radi o zarazenom stanovniku: U_POKRETU -> CEKANJE_NA_VOZILO -u
	 * slucaju da se radi o stanovnicima ciji je ukucanin zarazen: U_KUCI ->
	 * U_KARANTINU U_POKRETU -> POVRATAK_KUCI
	 */
	private void promjeniStanjaStanovnikaPoslijeZaraze() {
		Kuca sopstvenaKuca = vratiSopstvenuKucu();
		setStanjeStanovnika(StanjeStanovnika.CEKANJE_NA_VOZILO);
		prikazPodataka();
		sopstvenaKuca.getUkucani().forEach(idUkucanina -> {
			Stanovnik ukucanin = sopstvenaKuca.pronadjiUkucanina(idUkucanina);
			if (StanjeStanovnika.U_KUCI.equals(ukucanin.getStanjeStanovnika()))
				ukucanin.setStanjeStanovnika(StanjeStanovnika.U_KARANTINU);
			else if (StanjeStanovnika.U_POKRETU.equals(ukucanin.getStanjeStanovnika())) {
				ukucanin.setStanjeStanovnika(StanjeStanovnika.POVRATAK_KUCI);
				ukucanin.prikazPodataka();
			}
		});
		sopstvenaKuca.prikazPodataka();
	}

	private void ukljuciAlarm() {
		Alarm alarm = new Alarm(getPozicijaX(), getPozicijaY(), getIdKuca(), getId());
		Nadzirac.getAktivniAlarmi().add(alarm);
		SistemZaNadzor.osvjeziTabelu();
	}

	public boolean odrediNajkracuPutanju(Node polaziste, Node odrediste) {
		try {
			Queue<Node> redCvorova = new LinkedList<Node>();
			redCvorova.add(polaziste);
			while (!redCvorova.isEmpty()) {
				Node trenutniCvor = redCvorova.poll();
				if (trenutniCvor.equals(odrediste)) {
					redStranaKretanjaStanovnika.push(trenutniCvor.getStranaKretanjaStanovnika());
					ucitajStrane(trenutniCvor);
					ocistiPosecenost();
					return true;
				} else {
					Grad.postaviPosjecenost(trenutniCvor.getPozicijaX(), trenutniCvor.getPozicijaY(), true);
					List<Node> listaSusjeda = dodajSusjede(trenutniCvor, odrediste);
					redCvorova.addAll(listaSusjeda);
				}
			}
		} catch (Exception e) {
			FileLogger.log(Level.SEVERE, null, e);
		}
		return false;
	}

	private List<Node> dodajSusjede(Node trenutniCvor, Node odrediste) {
		List<Node> susjedi = new LinkedList<Node>();

		Node cvorSjever = new Node(trenutniCvor.getPozicijaX() - 1, trenutniCvor.getPozicijaY());
		Node cvorJug = new Node(trenutniCvor.getPozicijaX() + 1, trenutniCvor.getPozicijaY());
		Node cvorZapad = new Node(trenutniCvor.getPozicijaX(), trenutniCvor.getPozicijaY() - 1);
		Node cvorIstok = new Node(trenutniCvor.getPozicijaX(), trenutniCvor.getPozicijaY() + 1);

		if ((Grad.uGranicamaGrada(trenutniCvor.getPozicijaX() - 1, trenutniCvor.getPozicijaY())
				&& Grad.praznoPoljeZaPostavljanjeElementa(trenutniCvor.getPozicijaX() - 1, trenutniCvor.getPozicijaY())
				&& !Grad.vratiPolje(trenutniCvor.getPozicijaX() - 1, trenutniCvor.getPozicijaY()).isPosjecenost())
				|| cvorSjever.equals(odrediste))
			susjedi.add(new Node(trenutniCvor.getPozicijaX() - 1, trenutniCvor.getPozicijaY(), null,
					StranaKretanjaStanovnika.SJEVER, trenutniCvor));

		if ((Grad.uGranicamaGrada(trenutniCvor.getPozicijaX() + 1, trenutniCvor.getPozicijaY())
				&& Grad.praznoPoljeZaPostavljanjeElementa(trenutniCvor.getPozicijaX() + 1, trenutniCvor.getPozicijaY())
				&& !Grad.vratiPolje(trenutniCvor.getPozicijaX() + 1, trenutniCvor.getPozicijaY()).isPosjecenost())
				|| cvorJug.equals(odrediste))
			susjedi.add(new Node(trenutniCvor.getPozicijaX() + 1, trenutniCvor.getPozicijaY(), null,
					StranaKretanjaStanovnika.JUG, trenutniCvor));

		if ((Grad.uGranicamaGrada(trenutniCvor.getPozicijaX(), trenutniCvor.getPozicijaY() - 1)
				&& Grad.praznoPoljeZaPostavljanjeElementa(trenutniCvor.getPozicijaX(), trenutniCvor.getPozicijaY() - 1)
				&& !Grad.vratiPolje(trenutniCvor.getPozicijaX(), trenutniCvor.getPozicijaY() - 1).isPosjecenost())
				|| cvorZapad.equals(odrediste))
			susjedi.add(new Node(trenutniCvor.getPozicijaX(), trenutniCvor.getPozicijaY() - 1, null,
					StranaKretanjaStanovnika.ZAPAD, trenutniCvor));

		if ((Grad.uGranicamaGrada(trenutniCvor.getPozicijaX(), trenutniCvor.getPozicijaY() + 1)
				&& Grad.praznoPoljeZaPostavljanjeElementa(trenutniCvor.getPozicijaX(), trenutniCvor.getPozicijaY() + 1)
				&& !Grad.vratiPolje(trenutniCvor.getPozicijaX(), trenutniCvor.getPozicijaY() + 1).isPosjecenost())
				|| cvorIstok.equals(odrediste))
			susjedi.add(new Node(trenutniCvor.getPozicijaX(), trenutniCvor.getPozicijaY() + 1, null,
					StranaKretanjaStanovnika.ISTOK, trenutniCvor));

		return susjedi;
	}

	private void ucitajStrane(Node cvor) {
		if (cvor.getRoditelj() == null)
			return;
		else if (cvor.getRoditelj().getStranaKretanjaStanovnika() != null) {
			redStranaKretanjaStanovnika.push(cvor.getRoditelj().getStranaKretanjaStanovnika());
			ucitajStrane(cvor.getRoditelj());
		}
	}

	private void ocistiPosecenost() {
		for (int i = 0; i < Grad.getDIMENZIJA_GRADA(); i++)
			for (int j = 0; j < Grad.getDIMENZIJA_GRADA(); j++) {
				Grad.postaviPosjecenost(i, j, false);
			}
	}

	public static Stanovnik vratiStanovnikaNaOsnovuId(String id) {
		Stanovnik pronadjeniStanovnik = null;
		for (Stanovnik stanovnik : Kreator.getListaStanovnika()) {
			if (id.equals(stanovnik.getId()))
				pronadjeniStanovnik = stanovnik;
		}
		return pronadjeniStanovnik;
	}
	
	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getIme() {
		return ime;
	}

	public void setIme(String ime) {
		this.ime = ime;
	}

	public String getPrezime() {
		return prezime;
	}

	public void setPrezime(String prezime) {
		this.prezime = prezime;
	}

	public Pol getPol() {
		return pol;
	}

	public void setPol(Pol pol) {
		this.pol = pol;
	}

	public Year getGodinaRodjenja() {
		return godinaRodjenja;
	}

	public void setGodinaRodjenja(Year godinaRodjenja) {
		this.godinaRodjenja = godinaRodjenja;
	}

	public String getIdKuca() {
		return idKuca;
	}

	public void setIdKuca(String idKuca) {
		this.idKuca = idKuca;
	}

	public Double getTjelesnaTemperatura() {
		return tjelesnaTemperatura;
	}

	public void setTjelesnaTemperatura(Double tjelesnaTemperatura) {
		this.tjelesnaTemperatura = tjelesnaTemperatura;
	}

	public ArrayDeque<Double> getRedTjelesnihTemperatura() {
		return redTjelesnihTemperatura;
	}

	public void setRedTjelesnihTemperatura(ArrayDeque<Double> redTjelesnihTemperatura) {
		this.redTjelesnihTemperatura = redTjelesnihTemperatura;
	}

	public StanjeStanovnika getStanjeStanovnika() {
		return stanjeStanovnika;
	}

	public void setStanjeStanovnika(StanjeStanovnika stanjeStanovnika) {
		this.stanjeStanovnika = stanjeStanovnika;
	}

	public int[] getGraniceRadijusaKretanja() {
		return graniceRadijusaKretanja;
	}

	public void setGraniceRadijusaKretanja(int[] graniceRadijusaKretanja) {
		this.graniceRadijusaKretanja = graniceRadijusaKretanja;
	}

	public ArrayDeque<StranaKretanjaStanovnika> getRedStranaKretanjaStanovnika() {
		return redStranaKretanjaStanovnika;
	}

	public void setRedStranaKretanjaStanovnika(ArrayDeque<StranaKretanjaStanovnika> redStranaKretanjaStanovnika) {
		this.redStranaKretanjaStanovnika = redStranaKretanjaStanovnika;
	}

	public Node getPolaziste() {
		return polaziste;
	}

	public void setPolaziste(Node polaziste) {
		this.polaziste = polaziste;
	}

	public Node getOdrediste() {
		return odrediste;
	}

	public void setOdrediste(Node odrediste) {
		this.odrediste = odrediste;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Stanovnik other = (Stanovnik) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "Stanovnik " + ime + " " + prezime + "[id=" + id + "] ";
	}
	
}
