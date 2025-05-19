package edt.test.planning;


import edt.model.planning.JourSemaines;
import edt.model.planning.Semaine;
import edt.model.time.Jour;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SemaineTest {

    private Semaine semaine;

    @BeforeEach
    void setUp() {
        semaine = new Semaine(12);
    }

    @Test
    void testNumeroInitial() {
        assertEquals(12, semaine.getNumero());
    }

    @Test
    void testSetNumeroValide() {
        semaine.setNumero(25);
        assertEquals(25, semaine.getNumero());
    }

    @Test
    void testSetNumeroInvalide() {
        assertThrows(IllegalArgumentException.class, () -> semaine.setNumero(0));
        assertThrows(IllegalArgumentException.class, () -> semaine.setNumero(53));
    }

    @Test
    void testJoursInitialementNuls() {
        List<Jour> jours = semaine.getJours();
        assertEquals(5, jours.size());
        for (Jour jour : jours) {
            assertNull(jour);
        }
    }

    @Test
    void testGetJourParIndex() {
        assertNull(semaine.getJour(0));
    }

    @Test
    void testJourPeutEtreModifieManuellement() {
        Jour lundi = new Jour(JourSemaines.LUNDI);
        semaine.getJours().set(0, lundi);
        assertEquals(JourSemaines.LUNDI, semaine.getJour(0).getJoursSemaine());
    }
}
