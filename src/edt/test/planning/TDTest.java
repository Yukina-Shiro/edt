package edt.test.planning;


import edt.model.participants.Enseignant;
import edt.model.participants.Groupe;
import edt.model.participants.Ressource;
import edt.model.planning.TD;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TDTest {

    private Enseignant enseignant;
    private Ressource ressource;
    private Groupe groupe;
    private TD td;

    @BeforeEach
    void setUp() {
        enseignant = new Enseignant("Robin", "Charles");
        ressource = new Ressource("Philosophie" ,enseignant);
        groupe = new Groupe("G1");
        td = new TD(enseignant, ressource, groupe);
    }

    @Test
    void testConstructeurInitialiseCorrectementLesChamps() {
        assertEquals(enseignant, td.getEnseignant(), "L'enseignant devrait être correctement initialisé");
        assertEquals(ressource, td.getRessource(), "La ressource devrait être correctement initialisée");
        assertEquals(groupe, td.getGroupe(), "Le groupe devrait être correctement initialisé");
    }

    @Test
    void testGetGroupeRetourneLeBonGroupe() {
        assertEquals(groupe, td.getGroupe());
    }

    @Test
    void testSetGroupeModifieLeGroupe() {
        Groupe nouveauGroupe = new Groupe("Groupe B");
        td.setGroupe(nouveauGroupe);
        assertEquals(nouveauGroupe, td.getGroupe());
    }
}
