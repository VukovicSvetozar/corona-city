package org.unibl.etf.cc.model.grad;

import java.io.Serializable;
import java.util.concurrent.ThreadLocalRandom;

public final class Grad implements Serializable {

	private static final long serialVersionUID = 7509707880725804227L;

	private static int DIMENZIJA_GRADA;

	private static Polje[][] grad;

	public static void kreirajGrad() {
		DIMENZIJA_GRADA = ThreadLocalRandom.current().nextInt(15, 31);
		DIMENZIJA_GRADA = 18;
		grad = new Polje[DIMENZIJA_GRADA][DIMENZIJA_GRADA];
		for (int i = 0; i < DIMENZIJA_GRADA; i++)
			for (int j = 0; j < DIMENZIJA_GRADA; j++)
				grad[i][j] = new Polje();
	}
	
	public static boolean praznoPoljeZaPostavljanjeElementa(int pozicijaX, int pozicijaY) {
		return grad[pozicijaX][pozicijaY].getElementi().isEmpty();
	}
	
	public static boolean uGranicamaGrada(int x, int y) {
		if (0 <= x && x < DIMENZIJA_GRADA && 0 <= y && y < DIMENZIJA_GRADA)
			return true;
		else
			return false;
	}

	public static boolean uGranicamaDozvoljenogKretanjaStanovnika(int x, int y) {
		if (1 <= x && x < (DIMENZIJA_GRADA - 1) && 1 <= y && y < (DIMENZIJA_GRADA - 1))
			return true;
		else
			return false;
	}

	public static void postaviElement(int x, int y, Element element) {
		grad[x][y].getElementi().add(element);
	}

	public static void ukloniElement(int x, int y, Element element) {
		grad[x][y].getElementi().remove(element);
	}

	public static Polje vratiPolje(int x, int y) {
		return grad[x][y];
	}

	public static void postaviPoljeUDometKontrolnogPunkta(int x, int y, boolean uDometuKontrolnogPunkta) {
		grad[x][y].setuDometuKontrolnogPunkta(uDometuKontrolnogPunkta);
	}

	public static void postaviPosjecenost(int x, int y, boolean posjecenost) {
		grad[x][y].setPosjecenost(posjecenost);
	}

	public static int getDIMENZIJA_GRADA() {
		return DIMENZIJA_GRADA;
	}

	public static void setDIMENZIJA_GRADA(int dIMENZIJA_GRADA) {
		DIMENZIJA_GRADA = dIMENZIJA_GRADA;
	}

	public static Polje[][] getGrad() {
		return grad;
	}

	public static void setGrad(Polje[][] grad) {
		Grad.grad = grad;
	}

}
