package edt.model.planning;


import edt.model.participants.Enseignant;
import edt.model.participants.Groupe;
import edt.model.participants.Ressource;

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
