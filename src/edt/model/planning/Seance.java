package edt.model.planning;


import edt.model.participants.Enseignant;
import edt.model.participants.Ressource;

public class Seance {
	private Enseignant enseignant;
	private Ressource ressource;
	
	public Seance (Enseignant enseignant, Ressource ressource) {
		this.enseignant = enseignant;
		this.ressource = ressource;
	}
	
	public Enseignant getEnseignant() {
        return enseignant;
    }

    public void setEnseignant(Enseignant enseignant) {
        this.enseignant = enseignant;
    }

    public Ressource getRessource() {
        return ressource;
    }

    public void setRessource(Ressource ressource) {
        this.ressource = ressource;
    }

}
