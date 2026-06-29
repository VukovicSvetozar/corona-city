package org.unibl.etf.cc.utility;

import java.io.Serializable;
import java.util.LinkedList;
import java.util.Queue;

import org.unibl.etf.cc.model.elementi.AmbulantnoVozilo.StranaKretanjaVozila;
import org.unibl.etf.cc.model.osobe.Stanovnik.StranaKretanjaStanovnika;

public class Node implements Serializable {

	private static final long serialVersionUID = 1L;

	private int pozicijaX;
	private int pozicijaY;
	private StranaKretanjaVozila stranaKretanjaVozila;
	private StranaKretanjaStanovnika stranaKretanjaStanovnika;
	private Queue<StranaKretanjaVozila> redStranaVozila;
	private Queue<StranaKretanjaStanovnika> redStranaStanovnika;
	private Node roditelj;

	public Node(int pozicijaX, int pozicijaY) {
		this(pozicijaX, pozicijaY, null, null, null);
	}

	public Node(int pozicijaX, int pozicijaY, StranaKretanjaVozila stranaKretanjaVozila,
			StranaKretanjaStanovnika stranaKretanjaStanovnika, Node roditelj) {
		this.pozicijaX = pozicijaX;
		this.pozicijaY = pozicijaY;
		this.stranaKretanjaVozila = stranaKretanjaVozila;
		this.stranaKretanjaStanovnika = stranaKretanjaStanovnika;
		this.redStranaVozila = new LinkedList<StranaKretanjaVozila>();
		this.redStranaStanovnika = new LinkedList<StranaKretanjaStanovnika>();
		this.roditelj = roditelj;
		if (stranaKretanjaVozila != null)
			redStranaVozila.add(stranaKretanjaVozila);
		if (stranaKretanjaStanovnika != null)
			redStranaStanovnika.add(stranaKretanjaStanovnika);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Node other = (Node) obj;
		if (getPozicijaX() != other.getPozicijaX())
			return false;
		if (getPozicijaY() != other.getPozicijaY())
			return false;
		return true;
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

	public StranaKretanjaVozila getStranaKretanjaVozila() {
		return stranaKretanjaVozila;
	}

	public void setStranaKretanjaVozila(StranaKretanjaVozila stranaKretanjaVozila) {
		this.stranaKretanjaVozila = stranaKretanjaVozila;
	}

	public StranaKretanjaStanovnika getStranaKretanjaStanovnika() {
		return stranaKretanjaStanovnika;
	}

	public void setStranaKretanjaStanovnika(StranaKretanjaStanovnika stranaKretanjaStanovnika) {
		this.stranaKretanjaStanovnika = stranaKretanjaStanovnika;
	}

	public Queue<StranaKretanjaVozila> getRedStranaVozila() {
		return redStranaVozila;
	}

	public void setRedStranaVozila(Queue<StranaKretanjaVozila> redStranaVozila) {
		this.redStranaVozila = redStranaVozila;
	}

	public Queue<StranaKretanjaStanovnika> getRedStranaStanovnika() {
		return redStranaStanovnika;
	}

	public void setRedStranaStanovnika(Queue<StranaKretanjaStanovnika> redStranaStanovnika) {
		this.redStranaStanovnika = redStranaStanovnika;
	}

	public Node getRoditelj() {
		return roditelj;
	}

	public void setRoditelj(Node roditelj) {
		this.roditelj = roditelj;
	}

	@Override
	public String toString() {
		return "[" + pozicijaX + ":" + pozicijaY + "]";
	}

}
