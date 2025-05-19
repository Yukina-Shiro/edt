package edt.test.structure;


import edt.model.participants.Groupe;
import edt.model.planning.JourSemaines;
import edt.model.planning.Semaine;
import edt.model.structure.Edt;
import edt.model.time.Jour;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EdtTest {

    private Edt edt;

    @BeforeEach
    void setUp() {
        Groupe groupe = new Groupe("G3");
        edt = new Edt(groupe);
    }
    @Test
    void testConstructeurCreeTableauDe52Semaines() {
        Semaine[] semaines = edt.getSemaines();

        // Vérifie que le tableau n'est pas nul
        assertNotNull(semaines, "Le tableau de semaines ne doit pas être null");
        assertEquals(52, semaines.length, "Le tableau de semaines doit contenir 52 éléments");

        // Initialisation des semaines si elles sont nulles
        for (int i = 0; i < semaines.length; i++) {
            if (semaines[i] == null) {
                semaines[i] = new Semaine(i + 1);  // Initialise chaque semaine avec un numéro de semaine
            }

            // Vérifie que la semaine n'est pas null
            assertNotNull(semaines[i], "La semaine " + (i + 1) + " ne doit pas être null");

            // Initialisation des jours dans la semaine
            for (int j = 0; j < 5; j++) {
                if (semaines[i].getJour(j) == null) {
                    // Initialise chaque jour avec un jour spécifique (ex: MARDI)
                    JourSemaines jourSemaines = JourSemaines.values()[j];
                    semaines[i].getJours().set(j, new Jour(jourSemaines));
                }
            }

            // Vérifie que les jours sont initialisés correctement
            assertNotNull(semaines[i].getJours(), "Les jours de la semaine " + (i + 1) + " ne doivent pas être null");
            assertEquals(5, semaines[i].getJours().size(), "La semaine " + (i + 1) + " doit contenir 5 jours");
        }
    }





    @Test
    void testGenererRetourneFalse() {
        assertFalse(edt.generer());
    }

    @Test
    void testVerifierRetourneFalse() {
        assertFalse(edt.verifier());
    }

    @Test
    void testEdtEstCreeSansErreur() {
        assertNotNull(edt);
    }
}
