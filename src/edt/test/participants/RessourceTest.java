package edt.test.participants;


import edt.model.participants.Enseignant;
import edt.model.participants.Ressource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RessourceTest {

    private Ressource ressource;
    private Enseignant enseignant;

    @BeforeEach
    void setUp() {
        enseignant = new Enseignant("Ramus", "Frank");
        ressource = new Ressource("Mathématiques", enseignant);
    }

    @Test
    void testGetNom() {
        assertEquals("Mathématiques", ressource.getNom());
    }

    @Test
    void testSetNom() {
        ressource.setNom("Physique");
        assertEquals("Physique", ressource.getNom());
    }

    @Test
    void testGetEnseignant() {
        assertEquals(enseignant, ressource.getEnseignant());
    }

    @Test
    void testSetEnseignant() {
        Enseignant nouveau = new Enseignant("Lauro", "Pierre");
        ressource.setEnseignant(nouveau);
        assertEquals(nouveau, ressource.getEnseignant());
    }

    @Test
    void testSetAndGetEnseignantsList() {
        Enseignant e1 = new Enseignant("Severac", "Frédéric");
        Enseignant e2 = new Enseignant("Dupont", "Henry");
        List<Enseignant> enseignants = Arrays.asList(e1, e2);

        
        ressource.setEnseignants(enseignants);
        assertEquals(2, ressource.getEnseignants().size());
        assertTrue(ressource.getEnseignants().contains(e1));
    }

    @Test
    void testSetAndGetSemainesPrevues() {
        List<Integer> semaines = Arrays.asList(1, 2, 5, 8);
        ressource.setSemainesPrevues(semaines);
        assertEquals(semaines, ressource.getSemainesPrevues());
    }

    @Test
    void testInitialEnseignantsIsEmpty() {
        assertTrue(ressource.getEnseignants().isEmpty());
    }

    @Test
    void testInitialSemainesPrevuesIsEmpty() {
        assertTrue(ressource.getSemainesPrevues().isEmpty());
    }
}
