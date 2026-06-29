package org.unibl.etf.cc.model.elementi;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.logging.Level;

import org.unibl.etf.cc.model.alarm.Alarm;
import org.unibl.etf.cc.model.grad.Element;
import org.unibl.etf.cc.model.grad.Grad;
import org.unibl.etf.cc.model.osobe.Stanovnik;
import org.unibl.etf.cc.simulation.Kreator;
import org.unibl.etf.cc.utility.FileLogger;
import org.unibl.etf.cc.utility.Node;

import javafx.animation.PathTransition;
import javafx.scene.shape.LineTo;
import javafx.scene.shape.MoveTo;
import javafx.util.Duration;

public final class AmbulantnoVozilo extends Element {

	private static final long serialVersionUID = -594614587171500688L;

	public enum StanjeVozila {
		SLOBODNO, POKUPI_PACIJENTA, HOSPITALIZACIJA_PACIJENTA, POVRATAK_KUCI_PACIJENTA, POVRATAK_U_GARAZU
	}

	public enum StranaKretanjaVozila {
		ISTOK, ZAPAD, SJEVER, JUG
	}

	private StanjeVozila stanjeVozila;
	private ArrayDeque<StranaKretanjaVozila> redStranaKretanjaVozila;

	private String id;
	private String idAmbulante;

	private String idAktivniAlarm;
	private Node polaziste;
	private Node odrediste;
	private boolean pronadjenaPutanja;

	private boolean voziloUNovojAmbulanti;

	private boolean pocetakHospitalizacije;
	private String idPacijenta;

	public AmbulantnoVozilo() {
		super();
	}

	public AmbulantnoVozilo(String idAmbulante) {
		super();
		odrediID();
		this.stanjeVozila = StanjeVozila.SLOBODNO;
		this.redStranaKretanjaVozila = new ArrayDeque<StranaKretanjaVozila>();
		this.idAmbulante = idAmbulante;
		this.pronadjenaPutanja = true;
		this.pocetakHospitalizacije = true;
	}

	private void odrediID() {
		String slucajnaVrijednost = "";
		String id = "";
		Set<String> skupId = new HashSet<>();
		Random rand = new Random();

		for (AmbulantnoVozilo vozilo : Kreator.getListaAmbulantnihVozila())
			skupId.add(vozilo.getId());

		do {
			int proizvoljanBroj = rand.nextInt(90) + 10;
			slucajnaVrijednost = proizvoljanBroj + Long.toHexString(Double.doubleToLongBits(Math.random()));
			id = slucajnaVrijednost.substring(0, 5);
		} while (!skupId.add(id));

		this.setId(id);
	}

	public StringBuffer kreirajPorukuZaPrikazPodataka() {
		StringBuffer poruka = new StringBuffer();
		poruka.append("Ambulantno vozilo\n");
		poruka.append("Pozicija: " + prikazPozicije() + "\n");
		Alarm aktivanAlarm = Alarm.vratiAlarmNaOsnovuId(idAktivniAlarm);
		if (aktivanAlarm == null)
			poruka.append("Trenutno nema pacijenata.");
		else {
			Stanovnik pacijent = Stanovnik.vratiStanovnikaNaOsnovuId(aktivanAlarm.getIdPacijenta());
			poruka.append("Pacijent:" + "\n");
			poruka.append("\tid: " + pacijent.getId() + "\n");
			poruka.append("\ttemperatura: " + pacijent.getTjelesnaTemperatura() + "\n");
			poruka.append("\tStanje: " + pacijent.getStanjeStanovnika() + "\n");
		}
		return poruka;
	}

	public void pomjeriVozilo(StranaKretanjaVozila stranaKretanja) {
		getSlika().setVisible(true);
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

		if (Grad.praznoPoljeZaPostavljanjeElementa(novoX, novoY)
				|| (novoX == getOdrediste().getPozicijaX() && novoY == getOdrediste().getPozicijaY())) {
			postaviPozicijuElementu(novoX, novoY);
			Grad.postaviElement(novoX, novoY, this);
			Grad.ukloniElement(staroX, staroY, this);
			pomjeranjeSlike(staroX, staroY);
		} else {
			redStranaKretanjaVozila.clear();
			Node novoPolaziste = new Node(staroX, staroY);
			odrediNajkracuPutanju(novoPolaziste, odrediste);
		}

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
			pathTransitionB.setDuration(Duration.millis(1000));
			pathTransitionB.setNode(getSlika());
			pathTransitionB.setPath(putanja);

			pathTransitionB.play();

			int vrijemePrelaskaJednogPolja = 500;
			Thread.sleep(vrijemePrelaskaJednogPolja);
		} catch (InterruptedException e) {
			FileLogger.log(Level.SEVERE, "Uspavljivanje niti.", e);
		}
	}

	public boolean odrediNajkracuPutanju(Node polaziste, Node odrediste) {

		ExecutorService executor = Executors.newFixedThreadPool(10);
		Thread radnaNit = new Thread() {
			@Override
			public void run() {
				if (StanjeVozila.SLOBODNO.equals(stanjeVozila) && !voziloUNovojAmbulanti) {
					Node medjustanica = promjeniPolazistePriRacunanjuNajkracePutanje(polaziste, odrediste);
					izracunajPutanju(medjustanica, odrediste);
					izracunajPutanju(polaziste, medjustanica);
				} else {
					izracunajPutanju(polaziste, odrediste);
				}
			}
		};
		radnaNit.setDaemon(true);

		Future<?> future = executor.submit(radnaNit);

		executor.shutdown();

		try {
			future.get(10, TimeUnit.SECONDS);
		} catch (InterruptedException e) {
			FileLogger.log(Level.SEVERE, "Zadatak je prekinut.", e);
		} catch (ExecutionException e) {
			FileLogger.log(Level.SEVERE, "Izuzetak: " + e.getCause(), e);
		} catch (TimeoutException e) {
			future.cancel(true);
			FileLogger.log(Level.SEVERE, "Vrijeme je isteklo.", e);
		}

		try {
			if (!executor.awaitTermination(2, TimeUnit.SECONDS)) {
				executor.shutdownNow();
				pronadjenaPutanja = false;
				ocistiPosecenost();
			}
		} catch (InterruptedException e) {
			pronadjenaPutanja = false;
			FileLogger.log(Level.SEVERE, "Zadatak je prekinut.", e);
		}

		return pronadjenaPutanja;
	}

	private Node promjeniPolazistePriRacunanjuNajkracePutanje(Node polaziste, Node odrediste) {

		int polazisteX = polaziste.getPozicijaX();
		int polazisteY = polaziste.getPozicijaY();
		boolean flagX = polazisteX > odrediste.getPozicijaX() ? true : false;
		boolean flagY = polazisteY > odrediste.getPozicijaY() ? true : false;
		int brojX = 0;
		int brojY = 0;

		while (polazisteX != odrediste.getPozicijaX()) {
			if (Grad.vratiPolje(polazisteX, polaziste.getPozicijaY()).sadrziTip(Ambulanta.class)
					&& polazisteX != polaziste.getPozicijaX())
				break;
			if (flagX)
				polazisteX--;
			else
				polazisteX++;
			brojX++;
		}

		while (polazisteY != odrediste.getPozicijaY()) {
			if (Grad.vratiPolje(polaziste.getPozicijaX(), polazisteY).sadrziTip(Ambulanta.class)
					&& polazisteY != polaziste.getPozicijaY())
				break;
			if (flagY)
				polazisteY--;
			else
				polazisteY++;
			brojY++;
		}

		Node medjustanica;
		if (brojX > brojY)
			medjustanica = new Node(polazisteX, polaziste.getPozicijaY());
		else
			medjustanica = new Node(polaziste.getPozicijaX(), polazisteY);
		return medjustanica;
	}

	private boolean izracunajPutanju(Node polaziste, Node odrediste) {
		Queue<Node> redCvorova = new LinkedList<Node>();
		redCvorova.add(polaziste);
		while (!redCvorova.isEmpty()) {
			if (!pronadjenaPutanja)
				return false;
			Node trenutniCvor = redCvorova.poll();
			if (trenutniCvor.equals(odrediste)) {
				redStranaKretanjaVozila.push(trenutniCvor.getStranaKretanjaVozila());
				ucitajSmjerove(trenutniCvor);
				ocistiPosecenost();
				return true;
			} else {
				Grad.postaviPosjecenost(trenutniCvor.getPozicijaX(), trenutniCvor.getPozicijaY(), true);
				List<Node> listaSusjeda = dodajSusjede(trenutniCvor, odrediste);
				redCvorova.addAll(listaSusjeda);
			}
		}
		return false;
	}

	private void ucitajSmjerove(Node cvor) {
		if (cvor.getRoditelj() == null)
			return;
		else if (cvor.getRoditelj().getStranaKretanjaVozila() != null) {
			redStranaKretanjaVozila.push(cvor.getRoditelj().getStranaKretanjaVozila());
			ucitajSmjerove(cvor.getRoditelj());
		}
	}

	private void ocistiPosecenost() {
		for (int i = 0; i < Grad.getDIMENZIJA_GRADA(); i++)
			for (int j = 0; j < Grad.getDIMENZIJA_GRADA(); j++)
				Grad.postaviPosjecenost(i, j, false);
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
			susjedi.add(new Node(trenutniCvor.getPozicijaX() - 1, trenutniCvor.getPozicijaY(),
					StranaKretanjaVozila.SJEVER, null, trenutniCvor));

		if ((Grad.uGranicamaGrada(trenutniCvor.getPozicijaX() + 1, trenutniCvor.getPozicijaY())
				&& Grad.praznoPoljeZaPostavljanjeElementa(trenutniCvor.getPozicijaX() + 1, trenutniCvor.getPozicijaY())
				&& !Grad.vratiPolje(trenutniCvor.getPozicijaX() + 1, trenutniCvor.getPozicijaY()).isPosjecenost())
				|| cvorJug.equals(odrediste))
			susjedi.add(new Node(trenutniCvor.getPozicijaX() + 1, trenutniCvor.getPozicijaY(), StranaKretanjaVozila.JUG,
					null, trenutniCvor));

		if ((Grad.uGranicamaGrada(trenutniCvor.getPozicijaX(), trenutniCvor.getPozicijaY() - 1)
				&& Grad.praznoPoljeZaPostavljanjeElementa(trenutniCvor.getPozicijaX(), trenutniCvor.getPozicijaY() - 1)
				&& !Grad.vratiPolje(trenutniCvor.getPozicijaX(), trenutniCvor.getPozicijaY() - 1).isPosjecenost())
				|| cvorZapad.equals(odrediste))
			susjedi.add(new Node(trenutniCvor.getPozicijaX(), trenutniCvor.getPozicijaY() - 1,
					StranaKretanjaVozila.ZAPAD, null, trenutniCvor));

		if ((Grad.uGranicamaGrada(trenutniCvor.getPozicijaX(), trenutniCvor.getPozicijaY() + 1)
				&& Grad.praznoPoljeZaPostavljanjeElementa(trenutniCvor.getPozicijaX(), trenutniCvor.getPozicijaY() + 1)
				&& !Grad.vratiPolje(trenutniCvor.getPozicijaX(), trenutniCvor.getPozicijaY() + 1).isPosjecenost())
				|| cvorIstok.equals(odrediste))
			susjedi.add(new Node(trenutniCvor.getPozicijaX(), trenutniCvor.getPozicijaY() + 1,
					StranaKretanjaVozila.ISTOK, null, trenutniCvor));

		return susjedi;
	}

	public Ambulanta vratiSopstvenuAmbulantu() {
		for (Ambulanta ambulanta : Kreator.getListaAmbulanti())
			if ((this.idAmbulante).equals(ambulanta.getId()))
				return ambulanta;
		return null;
	}

	public static AmbulantnoVozilo vratiAmbulantnoVoziloNaOsnovuId(String id) {
		AmbulantnoVozilo pronadjenoVozilo = null;
		for (AmbulantnoVozilo vozilo : Kreator.getListaAmbulantnihVozila()) {
			if (id.equals(vozilo.getId()))
				pronadjenoVozilo = vozilo;
		}
		return pronadjenoVozilo;
	}

	public StanjeVozila getStanjeVozila() {
		return stanjeVozila;
	}

	public void setStanjeVozila(StanjeVozila stanjeVozila) {
		this.stanjeVozila = stanjeVozila;
	}

	public ArrayDeque<StranaKretanjaVozila> getRedStranaKretanjaVozila() {
		return redStranaKretanjaVozila;
	}

	public void setRedStranaKretanjaVozila(ArrayDeque<StranaKretanjaVozila> redStranaKretanjaVozila) {
		this.redStranaKretanjaVozila = redStranaKretanjaVozila;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getIdAmbulante() {
		return idAmbulante;
	}

	public void setIdAmbulante(String idAmbulante) {
		this.idAmbulante = idAmbulante;
	}

	public String getIdAktivniAlarm() {
		return idAktivniAlarm;
	}

	public void setIdAktivniAlarm(String idAktivniAlarm) {
		this.idAktivniAlarm = idAktivniAlarm;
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

	public boolean isPocetakHospitalizacije() {
		return pocetakHospitalizacije;
	}

	public void setPocetakHospitalizacije(boolean pocetakHospitalizacije) {
		this.pocetakHospitalizacije = pocetakHospitalizacije;
	}

	public String getIdPacijenta() {
		return idPacijenta;
	}

	public void setIdPacijenta(String idPacijenta) {
		this.idPacijenta = idPacijenta;
	}

	public boolean isPronadjenaPutanja() {
		return pronadjenaPutanja;
	}

	public void setPronadjenaPutanja(boolean pronadjenaPutanja) {
		this.pronadjenaPutanja = pronadjenaPutanja;
	}

	public boolean isVoziloUNovojAmbulanti() {
		return voziloUNovojAmbulanti;
	}

	public void setVoziloUNovojAmbulanti(boolean voziloUNovojAmbulanti) {
		this.voziloUNovojAmbulanti = voziloUNovojAmbulanti;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((id == null) ? 0 : id.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		AmbulantnoVozilo other = (AmbulantnoVozilo) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "AmbulantnoVozilo [stanjeVozila=" + stanjeVozila + ", redStranaKretanjaVozila=" + redStranaKretanjaVozila
				+ ", id=" + id + ", aktivanAlarm=" + idAktivniAlarm + ", prikazPozicije()=" + prikazPozicije() + " "
				+ hashCode() + "]";
	}

}
