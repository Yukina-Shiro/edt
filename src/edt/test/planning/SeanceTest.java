package edt.test.planning;


import edt.model.participants.Enseignant;
import edt.model.participants.Ressource;
import edt.model.planning.Seance;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SeanceTest {

    private Seance seance;
    private Enseignant enseignant;
    private Ressource ressource;

    @BeforeEach
    void setUp() {
        enseignant = new Enseignant("Aspect", "Alain");
        ressource = new Ressource("Physique Quantique", enseignant);
        seance = new Seance(enseignant, ressource);
    }

    @Test
    void testGetEnseignant() {
        assertEquals(enseignant, seance.getEnseignant());
    }

    @Test
    void testSetEnseignant() {
        Enseignant nouveau = new Enseignant("Louapre","David");
        seance.setEnseignant(nouveau);
        assertEquals(nouveau, seance.getEnseignant());
    }

    @Test
    void testGetRessource() {
        assertEquals(ressource, seance.getRessource());
    }

    @Test
    void testSetRessource() {
        Ressource nouvelleRessource = new Ressource("Astrophysique", enseignant);
        seance.setRessource(nouvelleRessource);
        assertEquals(nouvelleRessource, seance.getRessource());
    }
}
