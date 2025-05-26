package edt.model.time;


import edt.model.planning.CM;
import edt.model.planning.Creneau;
import edt.model.planning.JourSemaines;
import edt.model.planning.TD;

import java.util.ArrayList;
import java.util.List;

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

	//sans methode test
	public void ajouterCreneauTD(Creneau<TD> creneau) {
		this.creneauxTD.add(creneau);
	}
	//sans methode test
	public void ajouterCreneauCM(Creneau<CM> creneau) {
		this.creneauxCM.add(creneau);
	}
	
	
	

}
