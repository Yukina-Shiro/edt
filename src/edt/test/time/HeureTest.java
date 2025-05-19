package edt.test.time;


import edt.model.time.Heure;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HeureTest {

    private Heure h;

    @BeforeEach
    void initialiserHeure() {
        h = new Heure(10, 30);
    }

    @Test
    void testConstructeurValide() {
        assertEquals(10, h.getHeure());
        assertEquals(30, h.getMinute());
    }

    @Test
    void testHeureInvalideConstructeur() {
        IllegalArgumentException e = assertThrows(
            IllegalArgumentException.class,
            () -> new Heure(7, 30)
        );
        assertEquals("L'heure doit être comprise entre 8h00 et 17h45.", e.getMessage());
    }

    @Test
    void testMinutesInvalidesConstructeur() {
        IllegalArgumentException e = assertThrows(
            IllegalArgumentException.class,
            () -> new Heure(10, 60)
        );
        assertEquals("L'heure doit être comprise entre 8h00 et 17h45.", e.getMessage());
    }

    @Test
    void testSetHeureValide() {
        h.setHeure(12);
        assertEquals(12, h.getHeure());
    }

    @Test
    void testSetHeureInvalide() {
        IllegalArgumentException e = assertThrows(
            IllegalArgumentException.class,
            () -> h.setHeure(20)
        );
        assertEquals("L'heure doit être comprise entre 8h00 et 17h45.", e.getMessage());
    }

    @Test
    void testSetMinutesValides() {
        h.setMinutes(45);
        assertEquals(45, h.getMinute());
    }

    @Test
    void testSetMinutesInvalides() {
        IllegalArgumentException e = assertThrows(
            IllegalArgumentException.class,
            () -> h.setMinutes(-5)
        );
        assertEquals("Les minutes doivent être entre 0 et 59, et au max 45 si l'heure est 17h45.", e.getMessage());
    }

    @Test
    void testHeureLimiteValide() {
        Heure hLimite = new Heure(17, 45);
        assertEquals(17, hLimite.getHeure());
        assertEquals(45, hLimite.getMinute());
    }

    @Test
    void testHeureLimiteInvalide() {
        IllegalArgumentException e = assertThrows(
            IllegalArgumentException.class,
            () -> new Heure(17, 46)
        );
        assertEquals("L'heure doit être comprise entre 8h00 et 17h45.", e.getMessage());
    }

    @Test
    void testSetMinutesInvalideSiHeure17() {
        h.setHeure(17);
        IllegalArgumentException e = assertThrows(
            IllegalArgumentException.class,
            () -> h.setMinutes(50)
        );
        assertEquals("Les minutes doivent être entre 0 et 59, et au max 45 si l'heure est 17h45.", e.getMessage());
    }
}
