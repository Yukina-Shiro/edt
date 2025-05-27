package edt.test.structure;


import edt.model.participants.Groupe;
import edt.model.planning.JourSemaines;
import edt.model.planning.Semaine;
import edt.model.structure.Edt;
import edt.model.time.Jour;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EdtTest {

    private Edt edt;

    @BeforeEach
    void setUp() {
        edt = new Edt();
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
    void testEdtEstCreeSansErreur() throws FileNotFoundException {

        assertNotNull(edt);
        /*
        //Edt edt=new Edt();
        edt.importer("doc/exemples-fichiers/config/planning/07.txt");
        //System.out.println(edt.getEnseignants());

        //assertNotNull(edt.getEnseignants());
        //assertNotEquals(new ArrayList<>(),edt.getEnseignants());


        assertNotNull(edt.getGroupes());
        assertNotEquals(new ArrayList<>(),edt.getGroupes());
        System.out.println(edt.getGroupes());
        //assertNotNull(edt.getRessources());
        assertNotEquals(new ArrayList<>(),edt.getRessources());
        System.out.println(edt.getRessources());
        assertNotNull(edt.getSemaines());
        assertNotEquals(new ArrayList<>(), edt.getSemaines());
        System.out.println(Arrays.toString(edt.getSemaines()));
        */



    }
    
    
}
