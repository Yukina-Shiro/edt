package edt.model.planning;


import edt.model.time.Jour;

import java.util.Arrays;
import java.util.List;

public class Semaine {
    private final Jour[] jours;
    private Integer numero;

    public Semaine(Integer numero) {
        this.numero = numero;
        this.jours = new Jour[5]; // Lundi à Vendredi
    }

    public Integer getNumero() {
        return numero;
    }

    public void setNumero(Integer numero) {
        if (numero >= 1 && numero <= 52) {
            this.numero = numero;
        } else {
            throw new IllegalArgumentException("Le numéro de semaine doit être entre 1 et 52.");
        }
    }


    public List<Jour> getJours() {
        return Arrays.asList(jours); // Conversion tableau -> liste
    }

    public Jour getJour(int index) {

        return this.jours[index];
    }

    public void setJour(int index, Jour jour) {
        this.jours[index] = jour;
    }

    @Override
    public String toString() {
        return "Semaine{" +
                "jours=" + Arrays.toString(jours) +
                ", numero=" + numero +
                '}';
    }
}
