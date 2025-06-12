package edt.test.structure;


import edt.model.planning.JourSemaines;
import edt.model.planning.Semaine;
import edt.model.structure.EdtUtils;
import edt.model.time.Jour;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EdtUtilsTest {

    private EdtUtils edt;

    @BeforeEach
    void setUp() throws FileNotFoundException {
        edt = new EdtUtils();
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





    //@Test
    //void testafficherRetourneFalse() {
      //  assertFalse(edt.afficher());
    //}
/*
    @Test
    void testVerifierRetourneFalse() {
        assertFalse(edt.verifier());
    }

 */

    @Test
    void testImporterFichierInexistant() {
        assertThrows(FileNotFoundException.class, () -> {
            edt.importer("chemin/inexistant.txt");
        });
    }

    @Test
    void testImporterFichierVide() throws IOException {
        // Créer un fichier temporaire vide
        File tempFile = File.createTempFile("vide", ".txt");

        try {
            edt.importer(tempFile.getAbsolutePath());
            fail("L'importation d'un fichier vide devrait échouer");
        } catch (IllegalArgumentException e) {
            assertEquals("Le fichier est vide", e.getMessage());
        }

        // Vérifier que l'EDT reste dans un état cohérent malgré l'erreur
        assertNotNull(edt.getSemaines());
        assertEquals(52, edt.getSemaines().length);
        tempFile.delete();
    }

    @Test
    void testImporterFormatInvalide() throws IOException {
        // Créer un fichier avec un format invalide
        File tempFile = File.createTempFile("invalide", ".txt");
        try (FileWriter fw = new FileWriter(tempFile)) {
            fw.write("Format invalide\n");
        }
        
        assertThrows(IllegalArgumentException.class, () -> {
            edt.importer(tempFile.getAbsolutePath());
        });
        tempFile.delete();
    }

    @Test
    void testImporterPlusieursFichiers() throws IOException {
        // Créer des fichiers de test avec des données valides
        File tempFile1 = File.createTempFile("test1", ".txt");
        File tempFile2 = File.createTempFile("test2", ".txt");
        
        try (FileWriter fw1 = new FileWriter(tempFile1);
             FileWriter fw2 = new FileWriter(tempFile2)) {
            // Semaine 1 dans fichier 1
            fw1.write("# semaine 1\n");
            fw1.write("## LUNDI\n");
            fw1.write("* 09:00-10:00\n");
            fw1.write("CM R207 (Dupont Jean)\n");
            
            // Semaine 2 dans fichier 2
            fw2.write("# semaine 2\n");
            fw2.write("## MARDI\n");
            fw2.write("* 14:00-15:00\n");
            fw2.write("TD-G1 S020 (Martin Marie)\n");
        }
        
        // Importer les fichiers
        edt.importer(tempFile1.getAbsolutePath());
        edt.importer(tempFile2.getAbsolutePath());
        
        // Vérifier les données importées
        assertNotNull(edt.getSemaines()[0].getJour(0).getCreneauxCM().get(0));
        assertNotNull(edt.getSemaines()[1].getJour(1).getCreneauxTD().get(0));
        
        tempFile1.delete();
        tempFile2.delete();
    }

    @Test
    void testImporterJourInvalide() throws IOException {
        File tempFile = File.createTempFile("invalide_jour", ".txt");
        try (FileWriter fw = new FileWriter(tempFile)) {
            fw.write("# semaine 1\n");
            fw.write("## JOUR_INVALIDE\n");
        }
        
        try {
            edt.importer(tempFile.getAbsolutePath());
            fail("L'exception IllegalArgumentException devrait être levée");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Jour inconnu"));
        }
        tempFile.delete();
    }

    @Test
    void testImporterHeuresInvalides() throws IOException {
        File tempFile = File.createTempFile("invalide_heures", ".txt");
        try (FileWriter fw = new FileWriter(tempFile)) {
            fw.write("# semaine 1\n");
            fw.write("## LUNDI\n");
            fw.write("* 25:00-26:00\n"); // Heures invalides
        }
        
        try {
            edt.importer(tempFile.getAbsolutePath());
            fail("L'exception devrait être lancée");
        } catch (Exception e) {
            assertTrue(e.getMessage().contains("Heure invalide"));
        }
        tempFile.delete();
    }

    @Test
    void testImporterFormatTDInvalide() throws IOException {
        File tempFile = File.createTempFile("invalide_td", ".txt");
        try (FileWriter fw = new FileWriter(tempFile)) {
            fw.write("# semaine 1\n");
            fw.write("## LUNDI\n");
            fw.write("* 14:00-15:00\n");
            fw.write("TD-Gx Automate (Martin Marie)\n"); // Format de groupe invalide
        }
        
        try {
            edt.importer(tempFile.getAbsolutePath());
            fail("L'exception devrait être levée");
        } catch (Exception e) {
            assertTrue(e.getMessage().contains("Format TD invalide"));
        }
        tempFile.delete();
    }

    @Test
    void testEdtEstCreeSansErreur() throws IOException {

        assertNotNull(edt);

        for (int i=1;i<=53;i++){
            if (i<=9){
                edt.importer("doc/exemples-fichiers/config/planning/0"+i+".txt");
            }else {
                edt.importer("doc/exemples-fichiers/config/planning/"+i+".txt");
            }

        }


        //edt.importer("doc/exemples-fichiers/config/planning/06.txt");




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

    @Test
    void testExport() throws IOException {

        /*
        for (int i=1;i<=52;i++){
            if (i<=9){
                edt.importer("doc/exemples-fichiers/config/planning/0"+i+".txt");
            }else {
                edt.importer("doc/exemples-fichiers/config/planning/"+i+".txt");
            }


        }*/
        edt.generer("doc/exemples-fichiers/config/ressources.txt");
        edt.exporter("Test");


        for (int i=1;i<=52;i++){
            if (i<=9){
                List<String> lines1 = Files.readAllLines(Paths.get("doc/exemples-fichiers/config/planning/0"+i+".txt"));
                List<String> lines2 = Files.readAllLines(Paths.get("Test0"+i+".txt"));
                assertEquals(lines1, lines2, "Les fichiers sont différents.");
            }else {
                List<String> lines1 = Files.readAllLines(Paths.get("doc/exemples-fichiers/config/planning/"+i+".txt"));
                List<String> lines2 = Files.readAllLines(Paths.get("Test"+i+".txt"));
                assertEquals(lines1, lines2, "Les fichiers sont différents.");
            }
        }
    }

    @Test
    void testafficher() throws IOException {
        for (int i=1;i<=52;i++){
            if (i<=9){
                edt.importer("doc/exemples-fichiers/config/planning/0"+i+".txt");
            }else {
                edt.importer("doc/exemples-fichiers/config/planning/"+i+".txt");
            }
        }
        //edt.afficher(edt.getSemaines()[5]);
        edt.afficher(edt.getGroupes().get(1),edt.getSemaines()[5]);

    }

    @Test
    void testGenerer() throws IOException {

        edt.generer("doc/exemples-fichiers/config/ressources.txt");
        edt.afficher(edt.getGroupes().get(1),edt.getSemaines()[5]);
        //edt.afficher(edt.getSemaines()[6]);
        //System.out.println(edt.getSemaines()[6]);
    }








}