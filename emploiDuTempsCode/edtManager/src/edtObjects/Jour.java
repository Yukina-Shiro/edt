package edtObjects;

import java.util.*;

public class Jour {
	private List<Creneau<TD>> creneauxTD;
	private List<Creneau<CM>> creneauxCM;
	private JourSemaines joursSemaine;
	
	public Jour(JourSemaines joursSemaine) {
		this.joursSemaine = joursSemaine;
		this.creneauxTD = new ArrayList<>();
		this.creneauxCM = new ArrayList<>();
	}

	public JourSemaines getJoursSemaine() {
		return joursSemaine;
	}
	
	
	
	

}
