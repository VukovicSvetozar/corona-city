package org.unibl.etf.cc.model.grad;

import java.io.Serializable;
import java.util.List;
import java.util.Random;

import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;

public abstract class Element implements Serializable {

	private static final long serialVersionUID = 6564952619247427034L;

	protected int pozicijaX;
	protected int pozicijaY;

	protected transient ImageView slika;

	public Element() {
		pozicijaX = -1;
		pozicijaY = -1;
	}

	public abstract StringBuffer kreirajPorukuZaPrikazPodataka();

	public void postaviPozicijuElementu(int pozicijaX, int pozicijaY) {
		this.pozicijaX = pozicijaX;
		this.pozicijaY = pozicijaY;
	}

	public void postaviSliku(List<String> putanjeSlika, boolean viseSlika) {
		String putanjaSlike = "";
		if (viseSlika) {
			Random rand = new Random();
			int slucajanIndeks = rand.nextInt(putanjeSlika.size());
			putanjaSlike = putanjeSlika.get(slucajanIndeks);
		} else {
			putanjaSlike = putanjeSlika.get(0);
		}
		slika = new ImageView(new Image(putanjaSlike));
	}

	public void prikazPodataka() {
		StringBuffer poruka = kreirajPorukuZaPrikazPodataka();
		Tooltip info = new Tooltip(poruka.toString());
		info.setStyle("-fx-background-color:POWDERBLUE; -fx-text-fill: black; "
				+ "    -fx-background-radius: 10px; -fx-background-insets: 0; "
				+ "    -fx-padding: 0.8em 0.8em 0.8em 0.8em; "
				+ "    -fx-effect: dropshadow( three-pass-box , rgba(0,0,0,0.5) , 10, 0.0 , 0 , 3 ); "
				+ "    -fx-font-weight: bold;" + "    -fx-font-style: italic;" + "    -fx-font-size: 0.85em;");
		info.setShowDuration(new Duration(5000));
		Tooltip.install(getSlika(), info);
	}
	
	public String prikazPozicije() {
		return "[" + pozicijaX + ":" + pozicijaY + "]";
	}
	
	public int getPozicijaX() {
		return pozicijaX;
	}

	public void setPozicijaX(int pozicijaX) {
		this.pozicijaX = pozicijaX;
	}

	public int getPozicijaY() {
		return pozicijaY;
	}

	public void setPozicijaY(int pozicijaY) {
		this.pozicijaY = pozicijaY;
	}

	public ImageView getSlika() {
		return slika;
	}

	public void setSlika(ImageView slika) {
		this.slika = slika;
	}

}
