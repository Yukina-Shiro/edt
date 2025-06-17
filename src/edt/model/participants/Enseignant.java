package edt.model.participants;

import java.util.Objects;

public class Enseignant {
    private String nom;
    private String prenom;

    public Enseignant(String nom, String prenom) {
        this.nom = nom;
        this.prenom = prenom;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Enseignant that)) return false;
        return Objects.equals(nom, that.nom) && Objects.equals(prenom, that.prenom);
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

    public String setPrenom(String prenom) {
        return this.prenom = prenom;
    }
}
