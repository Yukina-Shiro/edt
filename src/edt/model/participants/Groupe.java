package edt.model.participants;

import java.util.Objects;

public class Groupe {
    private String nom;

    public Groupe(String nom) {
        this.nom = nom;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Groupe groupe)) return false;
        return Objects.equals(nom, groupe.nom);
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }
}
