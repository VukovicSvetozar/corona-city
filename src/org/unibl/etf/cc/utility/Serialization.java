package org.unibl.etf.cc.utility;

import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.logging.Level;

import org.unibl.etf.cc.model.alarm.Alarm;
import org.unibl.etf.cc.model.grad.Element;
import org.unibl.etf.cc.model.grad.Polje;

public class Serialization {

	public static boolean sacuvajElemente(List<? extends Element> list, String putanja) {
		File putanjaFile = new File(putanja);
		try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(putanjaFile))) {
			oos.writeObject(Collections.synchronizedList(new ArrayList<Element>(list)));
			oos.close();
			return true;
		} catch (IOException ex) {
			FileLogger.log(Level.SEVERE, null, ex);
			Dialog.showErrorDialog("Greska", "Greska tokom serijalizacije elemenata",
					"Nije moguce sacuvati podatke na sljedecoj putanji: \n" + putanjaFile.getAbsolutePath());
		}
		return false;
	}

	public static boolean sacuvajGrad(Polje[][] grad, String putanja) {
		File putanjaFile = new File(putanja);
		try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(putanjaFile))) {
			oos.writeObject(grad);
			oos.close();
			return true;
		} catch (IOException ex) {
			FileLogger.log(Level.SEVERE, null, ex);
			Dialog.showErrorDialog("Greska", "Greska tokom serijalizacije grada",
					"Nije moguce sacuvati podatke na sljedecoj putanji: \n" + putanjaFile.getAbsolutePath());
		}
		return false;
	}

	public static boolean sacuvajAlarme(ConcurrentLinkedDeque<Alarm> redAktivnihAlarma, String putanja) {
		File putanjaFile = new File(putanja);
		try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(putanjaFile))) {
			oos.writeObject(new ConcurrentLinkedDeque<Alarm>(redAktivnihAlarma));
			oos.close();
			return true;
		} catch (IOException ex) {
			FileLogger.log(Level.SEVERE, null, ex);
			Dialog.showErrorDialog("Greska", "Greska tokom serijalizacije aktivnih alarma",
					"Nije moguce sacuvati podatke na sljedecoj putanji: \n" + putanjaFile.getAbsolutePath());
		}
		return false;
	}

	@SuppressWarnings("unchecked")
	public static List<? extends Element> ucitajElemente(String putanja) {
		try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(new File(putanja)))) {
			List<? extends Element> lista = (List<? extends Element>) ois.readObject();
			return lista;
		} catch (EOFException ex) {
			FileLogger.log(Level.WARNING, null, ex);
			return Collections.synchronizedList(new ArrayList<Element>());
		} catch (ClassNotFoundException | IOException ex) {
			FileLogger.log(Level.WARNING, null, ex);
			Dialog.showWarningDialog("Upozorenje", "Upozorenje tokom deserijalizacije elemenata.",
					"Nije moguce ucitati podatke sa sljedece putanje: \n" + new File(putanja).getAbsolutePath());
		}
		return null;
	}

	public static Polje[][] ucitajGrad(String putanja) {
		try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(new File(putanja)))) {
			Polje[][] grad = (Polje[][]) ois.readObject();
			return grad;
		} catch (EOFException ex) {
			FileLogger.log(Level.WARNING, null, ex);
		} catch (ClassNotFoundException | IOException ex) {
			FileLogger.log(Level.WARNING, null, ex);
			Dialog.showWarningDialog("Upozorenje", "Upozorenje tokom deserijalizacije grada.",
					"Nije moguce ucitati podatke sa sljedece putanje: \n" + new File(putanja).getAbsolutePath());
		}
		return null;
	}

	@SuppressWarnings("unchecked")
	public static ConcurrentLinkedDeque<Alarm> ucitajAlarme(String putanja) {
		try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(new File(putanja)))) {
			ConcurrentLinkedDeque<Alarm> red = (ConcurrentLinkedDeque<Alarm>) ois.readObject();
			return red;
		} catch (EOFException ex) {
			FileLogger.log(Level.WARNING, null, ex);
			return new ConcurrentLinkedDeque<Alarm>();
		} catch (ClassNotFoundException | IOException ex) {
			FileLogger.log(Level.WARNING, null, ex);
			Dialog.showWarningDialog("Upozorenje", "Upozorenje tokom deserijalizacije aktivnih alarma.",
					"Nije moguce ucitati podatke sa sljedece putanje: \n" + new File(putanja).getAbsolutePath());
		}
		return null;
	}

}
