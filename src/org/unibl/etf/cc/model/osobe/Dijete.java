package org.unibl.etf.cc.model.osobe;

import java.time.Period;
import java.time.Year;
import java.util.concurrent.ThreadLocalRandom;

import org.unibl.etf.cc.model.grad.Grad;

public final class Dijete extends Stanovnik {

	private static final long serialVersionUID = -6983473746413868103L;

	public Dijete() {
		super();
		int brojGodina = ThreadLocalRandom.current().nextInt(0, 18);
		setGodinaRodjenja(Year.now().minus(Period.ofYears(brojGodina)));
	}

	@Override
	public void postaviRadijusKretanja() {
		int dimenzija = Grad.getDIMENZIJA_GRADA();
		int[] graniceRadijusaKretanja = { 1, dimenzija - 2, 1, dimenzija - 2 };
		setGraniceRadijusaKretanja(graniceRadijusaKretanja);
	}

}
