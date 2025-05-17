package model.planning;

import model.participants.Enseignant;
import model.participants.Groupe;
import model.participants.Ressource;

public class TD extends Seance{
	private Groupe groupe;
	
	public TD (Enseignant enseignant, Ressource ressource, Groupe groupe) {
		super(enseignant,ressource);
		this.groupe = groupe;
	}

    public Groupe getGroupe() {
        return groupe;
    }

    public void setGroupe(Groupe groupe) {
        this.groupe = groupe;
    }
    
}
