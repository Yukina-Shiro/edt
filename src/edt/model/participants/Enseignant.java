package edt.model.participants;

public class Enseignant {
	private String nom;
	private String prenom;
	
	public Enseignant(String nom,String prenom) {
		this.nom = nom;
		this.prenom = prenom;
	}

	public String getNom() {
		return nom;
	}

	public void setNom(String nom) {
		this.nom = nom;
	}

	public String getPrenom() {
		return prenom;
	}

	public String setPrenom(String prenom){
		return this.prenom = prenom;
	}
}
