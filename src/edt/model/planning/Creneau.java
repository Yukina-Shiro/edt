package edt.model.planning;


import edt.model.time.Heure;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


public class Creneau<T extends Seance> {
    private Heure debut;
    private Integer duree;
    private List<T> seances;


    public Creneau(Heure debut, Integer duree) {
        this.debut = debut;
        this.duree = duree;
        this.seances = new ArrayList<>();
    }


    public Heure getDebut() {
        return debut;
    }


    public void setDebut(Heure debut) {
        this.debut = debut;
    }


    public Integer getDuree() {
        return duree;
    }


    public void setDuree(Integer duree) {
        this.duree = duree;
    }


    public List<T> getSeances() {
        return seances;
    }


    public void setSeances(List<T> seances) {
        this.seances = seances;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Creneau<?> creneau)) return false;
        return Objects.equals(debut, creneau.debut) && Objects.equals(duree, creneau.duree);
    }

    @Override
    public String toString() {
        return "Creneau{" +
                "duree=" + duree +
                ", debut=" + debut +
                '}';
    }


}
