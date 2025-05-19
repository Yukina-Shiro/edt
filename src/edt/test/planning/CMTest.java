package edt.test.planning;


import edt.model.participants.Enseignant;
import edt.model.participants.Ressource;
import edt.model.planning.CM;
import edt.model.planning.Seance;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CMTest {

    private CM cm;
    private Enseignant enseignant;
    private Ressource ressource;

    @BeforeEach
    void setUp() {
        enseignant = new Enseignant("Villeroy", "Olivier");
        ressource = new Ressource("Informatique", enseignant);
        cm = new CM(enseignant, ressource);
    }

    @Test
    void testGetEnseignant() {
        assertEquals(enseignant, cm.getEnseignant());
    }

    @Test
    void testGetRessource() {
        assertEquals(ressource, cm.getRessource());
    }

    @Test
    void testCMIsInstanceOfSeance() {
        assertTrue(cm instanceof Seance);
    }
}
