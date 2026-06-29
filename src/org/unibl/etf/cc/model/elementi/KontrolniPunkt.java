package org.unibl.etf.cc.model.elementi;

import org.unibl.etf.cc.model.grad.Element;

public final class KontrolniPunkt extends Element {

	private static final long serialVersionUID = -6690538297397501097L;

	private String ime;

	public KontrolniPunkt() {
		super();
	}

	public KontrolniPunkt(String ime) {
		super();
		this.ime = ime;
	}

	public StringBuffer kreirajPorukuZaPrikazPodataka() {
		StringBuffer poruka = new StringBuffer();
		poruka.append(ime + "\n");
		poruka.append("Pozicija: " + prikazPozicije());
		return poruka;
	}

	public String getIme() {
		return ime;
	}

	public void setIme(String ime) {
		this.ime = ime;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		KontrolniPunkt other = (KontrolniPunkt) obj;
		if (ime == null) {
			if (other.ime != null)
				return false;
		} else if (!ime.equals(other.ime))
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "KontrolniPunkt [ime=" + ime + "]" + prikazPozicije();
	}

}
