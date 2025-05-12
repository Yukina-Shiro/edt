package edtObjects;

import java.util.*;

public class Ressource {
	private String nom;
	private Enseignant enseignant;
	private List<Enseignant> enseignants;
	private List<Integer> semainesPrevues;
	
	public Ressource(String nom,Enseignant enseignant) {
		this.nom = nom;
		this.enseignant = enseignant;
		this.enseignants = new ArrayList<>();
		this.semainesPrevues = new ArrayList<>();
	}

}
