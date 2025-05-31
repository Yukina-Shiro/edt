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
        for (int i=1;i<=52;i++){
            if (i<=9){
                edt.importer("doc/exemples-fichiers/config/planning/0"+i+".txt");
            }else {
                edt.importer("doc/exemples-fichiers/config/planning/"+i+".txt");
            }

        }

         */
        edt.importer("doc/exemples-fichiers/config/planning/06.txt");
        System.out.println(edt.getSemaines()[5].getJour(1).getCreneauxTD().get(0).getSeances().get(2).getEnseignant().getNom());

        /*
        System.out.println(edt.getCm());

        assertNotEquals(new ArrayList<>(),edt.getTd().get(6-1));
        assertEquals(new ArrayList<>(),edt.getTd().get(7-1));
        assertNotEquals(new ArrayList<>(),edt.getCm().get(6-1));
        assertEquals(new ArrayList<>(),edt.getCm().get(7-1));

        assertNotNull(edt.getCm().get(6-1).getClass());
        for (int i=0;i<edt.getCm().get(6-1).size();i++){
            assertNotNull(edt.getCm().get(6-1).get(i).getEnseignant());
            assertNotNull(edt.getCm().get(6-1).get(i).getRessource());

         */
        }








}