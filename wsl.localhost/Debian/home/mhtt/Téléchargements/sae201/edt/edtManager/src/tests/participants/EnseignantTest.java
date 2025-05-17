package test.participants;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import participants.Enseignant;

public class EnseignantTest {

    private Enseignant enseignant;

    @BeforeEach
    public void setUp() {
        enseignant = new Enseignant("John Doe", "Mathematics");
    }

    @Test
    public void testGetNom() {
        assertEquals("John Doe", enseignant.getNom());
    }

    @Test
    public void testSetNom() {
        enseignant.setNom("Jane Doe");
        assertEquals("Jane Doe", enseignant.getNom());
    }

    @Test
    public void testGetSpecialite() {
        assertEquals("Mathematics", enseignant.getSpecialite());
    }

    @Test
    public void testSetSpecialite() {
        enseignant.setSpecialite("Physics");
        assertEquals("Physics", enseignant.getSpecialite());
    }

    @Test
    public void testAjouterCours() {
        enseignant.ajouterCours("Algebra");
        assertTrue(enseignant.getCours().contains("Algebra"));
    }

    @Test
    public void testSupprimerCours() {
        enseignant.ajouterCours("Algebra");
        enseignant.supprimerCours("Algebra");
        assertFalse(enseignant.getCours().contains("Algebra"));
    }

    @Test
    public void testGetCours() {
        enseignant.ajouterCours("Algebra");
        enseignant.ajouterCours("Calculus");
        assertEquals(2, enseignant.getCours().size());
        assertTrue(enseignant.getCours().contains("Algebra"));
        assertTrue(enseignant.getCours().contains("Calculus"));
    }
}