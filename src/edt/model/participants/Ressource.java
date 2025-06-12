package edt.model.participants;

import java.util.ArrayList;
import java.util.List;

public class Ressource {
    private String nom;
    private Enseignant enseignant;
    private List<Enseignant> enseignants;
    private List<Integer> semainesPrevues;

    public Ressource(String nom, Enseignant enseignant) {
        this.nom = nom;
        this.enseignant = enseignant;
        this.enseignants = new ArrayList<>();
        this.semainesPrevues = new ArrayList<>();
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public Enseignant getEnseignant() {
        return enseignant;
    }

    public void setEnseignant(Enseignant enseignant) {
        this.enseignant = enseignant;
    }

    public List<Enseignant> getEnseignants() {
        return enseignants;
    }

    public void setEnseignants(List<Enseignant> enseignants) {
        this.enseignants = enseignants;
    }

    public List<Integer> getSemainesPrevues() {
        return semainesPrevues;
    }

    public void setSemainesPrevues(List<Integer> semainesPrevues) {
        this.semainesPrevues = semainesPrevues;
    }

}
