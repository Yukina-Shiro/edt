package test.planning;

import model.participants.Enseignant;
import model.participants.Ressource;
import model.planning.CM;
import model.planning.Seance;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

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
