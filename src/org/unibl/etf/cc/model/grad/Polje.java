package org.unibl.etf.cc.model.grad;

import java.io.Serializable;
import java.util.ArrayList;

public final class Polje implements Serializable {

	private static final long serialVersionUID = 4912246661197649813L;

	private ArrayList<Element> elementi;

	private boolean uDometuKontrolnogPunkta;
	private boolean posjecenost;

	public Polje() {
		super();
		this.elementi = new ArrayList<Element>();
		this.uDometuKontrolnogPunkta = false;
		this.posjecenost = false;
	}

	/**
	 * Provjera da li konkretno polje sadrzi odredjeni tip elementa.
	 *
	 * @param tip - ime klase ciji tip zelimo da provjerimo da li je sadrzan u polju.
	 * @return true, u slucaju da polje sadrzi kao element prosledjeni tip.
	 */
	public boolean sadrziTip(Class<? extends Element> tip) {
		return elementi.stream().anyMatch(e -> tip.isInstance(e));
	}

	public ArrayList<Element> getElementi() {
		return elementi;
	}

	public void setElementi(ArrayList<Element> elementi) {
		this.elementi = elementi;
	}

	public boolean isuDometuKontrolnogPunkta() {
		return uDometuKontrolnogPunkta;
	}

	public void setuDometuKontrolnogPunkta(boolean uDometuKontrolnogPunkta) {
		this.uDometuKontrolnogPunkta = uDometuKontrolnogPunkta;
	}

	public boolean isPosjecenost() {
		return posjecenost;
	}

	public void setPosjecenost(boolean posjecenost) {
		this.posjecenost = posjecenost;
	}

}
