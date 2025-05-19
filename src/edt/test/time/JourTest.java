package edt.test.time;


import edt.model.planning.CM;
import edt.model.planning.Creneau;
import edt.model.planning.JourSemaines;
import edt.model.planning.TD;
import edt.model.time.Heure;
import edt.model.time.Jour;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JourTest {

    private Jour lundi;

    @BeforeEach
    void setUp() {
        // Initialisation de l'objet Jour pour le lundi
        lundi = new Jour(JourSemaines.LUNDI);
    }

    @Test
    void testCreationJour() {
        // Test si le jour est bien initialisé avec le bon jour de la semaine
        assertNotNull(lundi, "Le jour ne doit pas être null");
        assertEquals(JourSemaines.LUNDI, lundi.getJoursSemaine(), "Le jour de la semaine devrait être LUNDI");
    }

    @Test
    void testGetCreneauxTD() {
        // Test si la liste des créneaux TD est initialisée correctement
        List<Creneau<TD>> creneauxTD = lundi.getCreneauxTD();
        assertNotNull(creneauxTD, "La liste des créneaux TD ne doit pas être null");
        assertTrue(creneauxTD.isEmpty(), "La liste des créneaux TD doit être vide au départ");
    }

    @Test
    void testGetCreneauxCM() {
        // Test si la liste des créneaux CM est initialisée correctement
        List<Creneau<CM>> creneauxCM = lundi.getCreneauxCM();
        assertNotNull(creneauxCM, "La liste des créneaux CM ne doit pas être null");
        assertTrue(creneauxCM.isEmpty(), "La liste des créneaux CM doit être vide au départ");
    }

    @Test
    void testSetCreneauxTD() {
        // Test du setter pour les créneaux TD
        List<Creneau<TD>> nouveauxCreneauxTD = new ArrayList<>();
        Heure heure = new Heure(12, 15);  // Création d'une heure valide
        nouveauxCreneauxTD.add(new Creneau<TD>(heure, 1));  // Ajout d'un créneau TD fictif

        lundi.setCreneauxTD(nouveauxCreneauxTD);
        assertEquals(nouveauxCreneauxTD, lundi.getCreneauxTD(), "Les créneaux TD ne sont pas correctement définis");
    }

    @Test
    void testSetCreneauxCM() {
        // Test du setter pour les créneaux CM
        List<Creneau<CM>> nouveauxCreneauxCM = new ArrayList<>();
        Heure heure = new Heure(13, 30);  // Création d'une heure valide
        nouveauxCreneauxCM.add(new Creneau<CM>(heure, 2));  // Ajout d'un créneau CM fictif

        lundi.setCreneauxCM(nouveauxCreneauxCM);
        assertEquals(nouveauxCreneauxCM, lundi.getCreneauxCM(), "Les créneaux CM ne sont pas correctement définis");
    }

    @Test
    void testAjouterCreneauTD() {
        // Test de l'ajout de créneaux TD dans la liste
        Heure heure = new Heure(9, 0);  // Heure valide
        Creneau<TD> creneauTD = new Creneau<TD>(heure, 1);  // Création d'un créneau TD valide
        lundi.getCreneauxTD().add(creneauTD);

        assertEquals(1, lundi.getCreneauxTD().size(), "Le créneau TD devrait être ajouté à la liste");
        assertTrue(lundi.getCreneauxTD().contains(creneauTD), "Le créneau TD ajouté ne se trouve pas dans la liste");
    }

    @Test
    void testAjouterCreneauCM() {
        // Test de l'ajout de créneaux CM dans la liste
        Heure heure = new Heure(14, 0);  // Heure valide
        Creneau<CM> creneauCM = new Creneau<CM>(heure, 2);  // Création d'un créneau CM valide
        lundi.getCreneauxCM().add(creneauCM);

        assertEquals(1, lundi.getCreneauxCM().size(), "Le créneau CM devrait être ajouté à la liste");
        assertTrue(lundi.getCreneauxCM().contains(creneauCM), "Le créneau CM ajouté ne se trouve pas dans la liste");
    }
}
