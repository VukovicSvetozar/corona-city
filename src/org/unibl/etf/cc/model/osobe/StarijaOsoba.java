package org.unibl.etf.cc.model.osobe;

import java.time.Period;
import java.time.Year;
import java.util.concurrent.ThreadLocalRandom;

import org.unibl.etf.cc.model.grad.Grad;

public final class StarijaOsoba extends Stanovnik implements Punoletstvo {

	private static final long serialVersionUID = -7396379720462729123L;

	public StarijaOsoba() {
		super();
		int brojGodina = ThreadLocalRandom.current().nextInt(66, 106);
		setGodinaRodjenja(Year.now().minus(Period.ofYears(brojGodina)));
	}

	@Override
	public void postaviRadijusKretanja() {
		int dimenzija = Grad.getDIMENZIJA_GRADA();
		int[] graniceRadijusaKretanja = new int[4];
		int radijus = 3;

		graniceRadijusaKretanja[0] = getPozicijaX() - radijus;
		graniceRadijusaKretanja[1] = getPozicijaX() + radijus;
		if (graniceRadijusaKretanja[0] < 1) {
			graniceRadijusaKretanja[0] = 1;
			graniceRadijusaKretanja[1] = 2 * radijus + 1;
		}
		if (graniceRadijusaKretanja[1] > dimenzija - 2) {
			graniceRadijusaKretanja[1] = dimenzija - 2;
			graniceRadijusaKretanja[0] = graniceRadijusaKretanja[1] - 2 * radijus;
		}

		graniceRadijusaKretanja[2] = getPozicijaY() - radijus;
		graniceRadijusaKretanja[3] = getPozicijaY() + radijus;
		if (graniceRadijusaKretanja[2] < 1) {
			graniceRadijusaKretanja[2] = 1;
			graniceRadijusaKretanja[3] = 2 * radijus + 1;
		}
		if (graniceRadijusaKretanja[3] > dimenzija - 2) {
			graniceRadijusaKretanja[3] = dimenzija - 2;
			graniceRadijusaKretanja[2] = graniceRadijusaKretanja[3] - 2 * radijus;
		}

		setGraniceRadijusaKretanja(graniceRadijusaKretanja);
	}

}
