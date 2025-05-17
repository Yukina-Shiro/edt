package model.structure;

import model.participants.Enseignant;
import model.participants.Groupe;
import model.participants.Ressource;
import model.planning.Semaine;

import java.util.ArrayList;
import java.util.List;

public class Edt {
    private final Semaine[] semaines;
    private final Groupe groupes;
    private final List<Ressource> ressources;
    private final List<Enseignant> enseignant;


    public Edt(Groupe groupes) {
        this.groupes = groupes;
        this.semaines = new Semaine[52];
        this.ressources = new ArrayList<>();
        this.enseignant = new ArrayList<>();
    }

    public Semaine[] getSemaines() {
        return semaines;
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

