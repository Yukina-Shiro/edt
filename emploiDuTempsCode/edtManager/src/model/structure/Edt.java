package edtObjects;

import java.util.*;

public class Edt {
	private Semaine[] semaines;
	private Groupe groupes;
	private List<Ressource> ressources;
	private List<Enseignant> enseignant;

	
	public Edt(Groupe groupes) {
		this.groupes = groupes;
		this.semaines = new Semaine[52];
		this.ressources = new ArrayList<>();
		this.enseignant = new ArrayList<>();
	}

	public void exporter() {
		//TODO
	}
	
    public void exporter(String path) {
    	//TODO
    }
    public void importer(String path) {
    	//TODO
    }
    public boolean generer() { 
    	return false; 
    }
    public boolean verifier() { 
    	return false; 
    	}
}

