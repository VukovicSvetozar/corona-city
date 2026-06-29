package org.unibl.etf.cc.model.elementi;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import org.unibl.etf.cc.model.elementi.AmbulantnoVozilo.StanjeVozila;
import org.unibl.etf.cc.model.grad.Element;
import org.unibl.etf.cc.model.osobe.Stanovnik;
import org.unibl.etf.cc.simulation.Kreator;
import org.unibl.etf.cc.simulation.Nadzirac;

public final class Ambulanta extends Element {

	private static final long serialVersionUID = 947829261356525881L;

	private static int brojAmbulantiUGradu;

	private String id;
	private int kapacitet;
	private int brojSlobodnihMjesta;
	private List<String> listaIdTrenutnihPacijenata;
	private List<String> listaIdAmbulantnihVozila;

	public Ambulanta() {
		super();
		Ambulanta.brojAmbulantiUGradu++;

		this.id = String.valueOf(Ambulanta.brojAmbulantiUGradu);
		this.kapacitet = izracunajKapacitetAmbulante();
		this.brojSlobodnihMjesta = kapacitet;
		this.listaIdTrenutnihPacijenata = Collections.synchronizedList(new ArrayList<String>());
		this.listaIdAmbulantnihVozila = Collections.synchronizedList(new ArrayList<String>());
	}

	private static int izracunajKapacitetAmbulante() {
		int ukupanBrojStanovnika = Kreator.getListaStanovnika().size();
		if (ukupanBrojStanovnika < 10) {
			return 1;
		} else {
			int desetProcenata = (int) Math.round((10 * ukupanBrojStanovnika) / 100.);
			int petnaestProcenata = (int) Math.round((15 * ukupanBrojStanovnika) / 100.);
			return ThreadLocalRandom.current().nextInt(desetProcenata, petnaestProcenata + 1);
		}
	}

	public void kreirajAmbulantnaVozila(int brojVozilaUAmbulanti, boolean novaAmbulanta) {
		for (int i = 0; i < brojVozilaUAmbulanti; i++) {
			AmbulantnoVozilo av = new AmbulantnoVozilo(id);
			listaIdAmbulantnihVozila.add(av.getId());
			Kreator.getListaAmbulantnihVozila().add(av);
			av.postaviPozicijuElementu(getPozicijaX(), getPozicijaY());
			if (novaAmbulanta)
				av.setVoziloUNovojAmbulanti(true);
		}
	}

	public StringBuffer kreirajPorukuZaPrikazPodataka() {
		StringBuffer poruka = new StringBuffer();
		poruka.append("Ambulanta broj: " + id + "\n");
		poruka.append("Pozicija: " + prikazPozicije() + "\n");
		poruka.append("Broj automobila: " + listaIdAmbulantnihVozila.size() + "\n");
		poruka.append("Slobodno mjesta: " + brojSlobodnihMjesta + "/" + getKapacitet() + "\n");
		if (listaIdTrenutnihPacijenata.isEmpty())
			poruka.append("Trenutno nema pacijenata.");
		else {
			poruka.append("Pacijenti:" + "\n");
			getListaIdTrenutnihPacijenata().forEach(idPacijenta -> {
				Stanovnik pacijent = Stanovnik.vratiStanovnikaNaOsnovuId(idPacijenta);
				poruka.append("\tId: " + pacijent.getId() + "\n");
				poruka.append("\tTemperatura: " + pacijent.getTjelesnaTemperatura() + "\n");
				poruka.append("\tBroj mjerenja: " + Nadzirac.odrediBrojMjerenja(pacijent.getRedTjelesnihTemperatura())
						+ "\n");
				poruka.append("\tProsjecna tmp: "
						+ Nadzirac.izracunajProsjecnuTemperaturuPacijenta(pacijent.getRedTjelesnihTemperatura())
						+ "\n");
			});
		}
		return poruka;
	}

	public boolean imaTrenutnoSlobodnoVozilo() {
		for (String idAmbulantnoVozilo : listaIdAmbulantnihVozila) {
			AmbulantnoVozilo ambulantnoVozilo = AmbulantnoVozilo.vratiAmbulantnoVoziloNaOsnovuId(idAmbulantnoVozilo);
			if (StanjeVozila.SLOBODNO.equals(ambulantnoVozilo.getStanjeVozila()))
				return true;
		}
		return false;
	}

	public AmbulantnoVozilo vratiDostupnoVozilo() {
		for (String idAmbulantnoVozilo : listaIdAmbulantnihVozila) {
			AmbulantnoVozilo ambulantnoVozilo = AmbulantnoVozilo.vratiAmbulantnoVoziloNaOsnovuId(idAmbulantnoVozilo);
			if (StanjeVozila.SLOBODNO.equals(ambulantnoVozilo.getStanjeVozila()))
				return ambulantnoVozilo;
		}
		return null;
	}

	public AmbulantnoVozilo vratiAmbulantnoVoziloNaOsnovuId(String id) {
		AmbulantnoVozilo pronadjenoVozilo = null;
		for (String idVozila : listaIdAmbulantnihVozila) {
			if (id.equals(idVozila)) {
				pronadjenoVozilo = AmbulantnoVozilo.vratiAmbulantnoVoziloNaOsnovuId(id);
			}
		}
		return pronadjenoVozilo;
	}

	public void popuniSlobodnoMjesto() {
		brojSlobodnihMjesta--;
	}

	public void oslobodiSlobodnoMjesto() {
		brojSlobodnihMjesta++;
	}

	public static int getBrojAmbulantiUGradu() {
		return brojAmbulantiUGradu;
	}

	public static void setBrojAmbulantiUGradu(int brojAmbulantiUGradu) {
		Ambulanta.brojAmbulantiUGradu = brojAmbulantiUGradu;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public int getKapacitet() {
		return kapacitet;
	}

	public void setKapacitet(int kapacitet) {
		this.kapacitet = kapacitet;
	}

	public int getBrojSlobodnihMjesta() {
		return brojSlobodnihMjesta;
	}

	public void setBrojSlobodnihMjesta(int brojSlobodnihMjesta) {
		this.brojSlobodnihMjesta = brojSlobodnihMjesta;
	}

	public List<String> getListaIdTrenutnihPacijenata() {
		return listaIdTrenutnihPacijenata;
	}

	public void setListaIdTrenutnihPacijenata(List<String> listaIdTrenutnihPacijenata) {
		this.listaIdTrenutnihPacijenata = listaIdTrenutnihPacijenata;
	}

	public List<String> getListaIdAmbulantnihVozila() {
		return listaIdAmbulantnihVozila;
	}

	public void setListaIdAmbulantnihVozila(List<String> listaIdAmbulantnihVozila) {
		this.listaIdAmbulantnihVozila = listaIdAmbulantnihVozila;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Ambulanta other = (Ambulanta) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "Ambulanta [id=" + id + "]";
	}

}
