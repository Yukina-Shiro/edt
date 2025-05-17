package model.time;

import model.planning.CM;
import model.planning.Creneau;
import model.planning.JourSemaines;
import model.planning.TD;

import java.util.*;

public class Jour {
	private JourSemaines joursSemaine;
	private List<Creneau<TD>> creneauxTD;
	private List<Creneau<CM>> creneauxCM;
	
	public Jour(JourSemaines joursSemaine) {
		this.joursSemaine = joursSemaine;
		this.creneauxTD = new ArrayList<>();
		this.creneauxCM = new ArrayList<>();
	}

	public List<Creneau<TD>> getCreneauxTD() {
		return creneauxTD;
	}

	public void setCreneauxTD(List<Creneau<TD>> creneauxTD) {
		this.creneauxTD = creneauxTD;
	}

	public List<Creneau<CM>> getCreneauxCM() {
		return creneauxCM;
	}

	public void setCreneauxCM(List<Creneau<CM>> creneauxCM) {
		this.creneauxCM = creneauxCM;
	}

	public JourSemaines getJoursSemaine() {
		return joursSemaine;
	}

	public void setJoursSemaine(JourSemaines joursSemaine) {
		this.joursSemaine = joursSemaine;
	}

	
	
	
	

}
