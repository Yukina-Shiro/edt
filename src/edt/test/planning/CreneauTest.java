package edt.test.planning;


import edt.model.participants.Enseignant;
import edt.model.participants.Ressource;
import edt.model.planning.CM;
import edt.model.planning.Creneau;
import edt.model.time.Heure;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CreneauTest {

    private Creneau<CM> creneau;
    private Heure heureDebut;
    private CM cm1;
    private CM cm2;

    @BeforeEach
    void setUp() {
        heureDebut = new Heure(9, 0);
        creneau = new Creneau<>(heureDebut, 2); // durée = 2h

        Enseignant enseignant = new Enseignant("Turing", "Alan");
        Ressource ressource = new Ressource("Programmation", enseignant);

        cm1 = new CM(enseignant, ressource);
        cm2 = new CM(enseignant, ressource);
    }

    @Test
    void testGetDebut() {
        assertEquals(heureDebut, creneau.getDebut());
    }

    @Test
    void testSetDebut() {
        Heure nouvelleHeure = new Heure(14, 30);
        creneau.setDebut(nouvelleHeure);
        assertEquals(nouvelleHeure, creneau.getDebut());
    }

    @Test
    void testGetDuree() {
        assertEquals(2, creneau.getDuree());
    }

    @Test
    void testSetDuree() {
        creneau.setDuree(3);
        assertEquals(3, creneau.getDuree());
    }

    @Test
    void testSeancesInitialementVides() {
        assertTrue(creneau.getSeances().isEmpty());
    }

    @Test
    void testSetSeancesEtGetSeances() {
        List<CM> seances = Arrays.asList(cm1, cm2);
        creneau.setSeances(seances);
        assertEquals(2, creneau.getSeances().size());
        assertTrue(creneau.getSeances().contains(cm1));
    }
}
