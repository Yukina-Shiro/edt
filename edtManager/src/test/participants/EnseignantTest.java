package test.participants;

import static org.junit.jupiter.api.Assertions.*;

import model.participants.Enseignant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


public class EnseignantTest {

    private Enseignant enseignant;

    @BeforeEach
    public void setUp() {
        enseignant = new Enseignant("Oliveira", "Marc");
    }

    @Test
    public void testConstructor() {
        assertEquals("Oliveira", enseignant.getNom());
        assertEquals("Marc", enseignant.getPrenom());
    }

    @Test
    public void testGetNom() {
        assertEquals("Oliveira", enseignant.getNom());
    }

    @Test
    public void testSetNom() {
        enseignant.setNom("Cuttoli");
        assertEquals("Cuttoli", enseignant.getNom());
    }

    @Test
    public void testGetPrenom() {
        assertEquals("Marc", enseignant.getPrenom());
    }

    @Test
    public void testSetPrenom() {
        enseignant.setPrenom("James");
        assertEquals("James", enseignant.getPrenom());
    }
}