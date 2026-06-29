package org.unibl.etf.cc.model.alarm;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import org.unibl.etf.cc.simulation.Nadzirac;

public class Alarm implements Serializable {

	private static final long serialVersionUID = -2979489843862087543L;

	private String id;
	private int redniBroj;
	private int pozicijaXZaraze;
	private int pozicijaYZaraze;
	private String prikazPozicijeUTabeli;
	private String idKuce;
	private String idPacijenta;

	public Alarm() {
		super();
	}

	public Alarm(int pozicijaXZaraze, int pozicijaYZaraze, String idKuce, String idPacijenta) {
		super();
		odrediID();
		this.pozicijaXZaraze = pozicijaXZaraze;
		this.pozicijaYZaraze = pozicijaYZaraze;
		this.prikazPozicijeUTabeli = pozicijaXZaraze + ":" + pozicijaYZaraze;
		this.idKuce = idKuce;
		this.idPacijenta = idPacijenta;
	}

	private void odrediID() {
		String id = "";
		Set<String> skupId = new HashSet<>();
		Random rand = new Random();

		for (Alarm alarm : Nadzirac.getAktivniAlarmi())
			skupId.add(alarm.getId());

		do {
			int proizvoljanBroj = rand.nextInt(900) + 100;
			id = proizvoljanBroj + Long.toHexString(Double.doubleToLongBits(Math.random()));
		} while (!skupId.add(id));
		this.setId(id);
	}

	public static Alarm vratiAlarmNaOsnovuId(String id) {
		Alarm pronadjeniAlarm = null;
		for (Alarm alarm : Nadzirac.getAktivniAlarmi()) {
			if (id.equals(alarm.getId()))
				pronadjeniAlarm = alarm;
		}
		return pronadjeniAlarm;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public int getRedniBroj() {
		return redniBroj;
	}

	public void setRedniBroj(int redniBroj) {
		this.redniBroj = redniBroj;
	}

	public int getPozicijaXZaraze() {
		return pozicijaXZaraze;
	}

	public void setPozicijaXZaraze(int pozicijaXZaraze) {
		this.pozicijaXZaraze = pozicijaXZaraze;
	}

	public int getPozicijaYZaraze() {
		return pozicijaYZaraze;
	}

	public void setPozicijaYZaraze(int pozicijaYZaraze) {
		this.pozicijaYZaraze = pozicijaYZaraze;
	}

	public String getPrikazPozicijeUTabeli() {
		return prikazPozicijeUTabeli;
	}

	public void setPrikazPozicijeUTabeli(String prikazPozicijeUTabeli) {
		this.prikazPozicijeUTabeli = prikazPozicijeUTabeli;
	}

	public String getIdKuce() {
		return idKuce;
	}

	public void setIdKuce(String idKuce) {
		this.idKuce = idKuce;
	}

	public String getIdPacijenta() {
		return idPacijenta;
	}

	public void setIdPacijenta(String idPacijenta) {
		this.idPacijenta = idPacijenta;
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
		Alarm other = (Alarm) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "Alarm [id=" + id + " prikazPozicijeUTabeli=" + prikazPozicijeUTabeli + "]";
	}

}
