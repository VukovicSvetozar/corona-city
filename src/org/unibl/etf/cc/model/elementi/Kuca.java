package org.unibl.etf.cc.model.elementi;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import org.unibl.etf.cc.model.grad.Element;
import org.unibl.etf.cc.model.osobe.Stanovnik;
import org.unibl.etf.cc.simulation.Kreator;

public final class Kuca extends Element {

	private static final long serialVersionUID = -2558535315091494913L;

	private String id;
	private int trenutnoPrisutnoUkucana;
	private List<String> ukucani;

	public Kuca() {
		super();
		odrediID();
		this.trenutnoPrisutnoUkucana = 0;
		this.ukucani = Collections.synchronizedList(new ArrayList<String>());
	}

	private void odrediID() {
		String slucajnaVrijednost = "";
		String id = "";
		Set<String> skupId = new HashSet<>();
		Random rand = new Random();

		for (Kuca kuca : Kreator.getListaKuca())
			skupId.add(kuca.getId());

		do {
			int proizvoljanBroj = rand.nextInt(90) + 10;
			slucajnaVrijednost = proizvoljanBroj + Long.toHexString(Double.doubleToLongBits(Math.random()));
			id = slucajnaVrijednost.substring(0, 5);
		} while (!skupId.add(id));

		this.setId(id);
	}

	public StringBuffer kreirajPorukuZaPrikazPodataka() {
		StringBuffer poruka = new StringBuffer();
		poruka.append("Id: " + id + "\n");
		poruka.append("Pozicija: " + prikazPozicije() + "\n");
		poruka.append("Trenutno u kuci: " + trenutnoPrisutnoUkucana + "/" + ukucani.size() + "\n");
		if (!ukucani.isEmpty()) {
			poruka.append("Ukucani:" + "\n");
			getUkucani().forEach(idUkucanina -> {
				Stanovnik ukucanin = pronadjiUkucanina(idUkucanina);
				poruka.append("\t" + ukucanin.getIme() + " " + ukucanin.getPrezime() + " (" + ukucanin.getId() + ") - "
						+ ukucanin.getStanjeStanovnika() + ukucanin.prikazPozicije() + "\n");

			});
		}
		return poruka;
	}

	public Stanovnik pronadjiUkucanina(String idUkucanina) {
		Stanovnik pronadjeniUkucanin = null;
		for (Stanovnik ukucanin : Kreator.getListaStanovnika()) {
			if (idUkucanina.equals(ukucanin.getId()))
				pronadjeniUkucanin = ukucanin;
		}
		return pronadjeniUkucanin;
	}

	public void povecajBrojUkucana() {
		trenutnoPrisutnoUkucana++;
	}

	public void smanjiBrojUkucana() {
		trenutnoPrisutnoUkucana--;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public int getTrenutnoPrisutnoUkucana() {
		return trenutnoPrisutnoUkucana;
	}

	public void setTrenutnoPrisutnoUkucana(int trenutnoPrisutnoUkucana) {
		this.trenutnoPrisutnoUkucana = trenutnoPrisutnoUkucana;
	}

	public List<String> getUkucani() {
		return ukucani;
	}

	public void setUkucani(List<String> ukucani) {
		this.ukucani = ukucani;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Kuca other = (Kuca) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "Kuca [id=" + id + ", trenutnoPrisutnoUkucana=" + trenutnoPrisutnoUkucana + ", ukucani=" + ukucani + "]";
	}

}
