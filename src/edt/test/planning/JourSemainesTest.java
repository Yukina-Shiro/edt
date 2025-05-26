package edt.test.planning;


import edt.model.planning.JourSemaines;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JourSemainesTest {

    @Test
    void testNombreDeJours() {
        assertEquals(5, JourSemaines.values().length);
    }

    @Test
    void testOrdreDesJours() {
        JourSemaines[] jours = JourSemaines.values();
        assertEquals(JourSemaines.LUNDI, jours[0]);
        assertEquals(JourSemaines.MARDI, jours[1]);
        assertEquals(JourSemaines.MERCREDI, jours[2]);
        assertEquals(JourSemaines.JEUDI, jours[3]);
        assertEquals(JourSemaines.VENDREDI, jours[4]);
    }

    @Test
    void testValueOf() {
        assertEquals(JourSemaines.MARDI, JourSemaines.valueOf("MARDI"));
        assertThrows(IllegalArgumentException.class, () -> JourSemaines.valueOf("SAMEDI"));
    }

    @Test
    void testNonNull() {
        for (JourSemaines jour : JourSemaines.values()) {
            assertNotNull(jour);
        }
    }
}
