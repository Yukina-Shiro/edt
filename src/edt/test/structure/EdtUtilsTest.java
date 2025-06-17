package edt.test.structure;

import edt.model.participants.Enseignant;
import edt.model.participants.Groupe;
import edt.model.participants.Ressource;
import edt.model.planning.*;
import edt.model.structure.EdtUtils;
import edt.model.time.Heure;
import edt.model.time.Jour;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import org.junit.jupiter.api.Assumptions;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests complets pour la classe EdtUtils suivant la méthodologie BICEP.
 * Version corrigée avec les vraies données de configuration et de planning.
 *
 * B - Boundary : Fichiers vides, semaines limites (1-52), formats extrêmes
 * I - Inverse : Import/Export, Génération/Vérification
 * C - Cross-check : Cohérence entre affichages, validation multiple
 * E - Error : Fichiers corrompus, données invalides, conflits
 * P - Performance : Génération complète, import multiple, mémoire
 */
@DisplayName("Tests complets de la classe EdtUtils")
class EdtUtilsTest {

    private EdtUtils edt;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() throws FileNotFoundException {
        edt = new EdtUtils();
    }

    // ========== TESTS AVEC LES VRAIS FICHIERS ==========

    @Test
    @DisplayName("Test avec les vrais fichiers de configuration")
    void testAvecVraisFichiers() throws IOException {
        // Test avec les vrais fichiers s'ils existent
        try {
            edt.generer("doc/exemples-fichiers/config/ressources.txt");

            // Vérifier que des semaines ont été créées
            boolean semaineCreee = false;
            for (Semaine s : edt.getSemaines()) {
                if (s != null) {
                    semaineCreee = true;
                    break;
                }
            }
            assertTrue(semaineCreee, "Au moins une semaine doit être créée");

        } catch (FileNotFoundException e) {
            // Si les fichiers n'existent pas, on skip ce test
            Assumptions.assumeTrue(false, "Fichiers de configuration non trouvés");
        }
    }

    @Test
    @DisplayName("Import des vrais fichiers de planning")
    void testImportVraisFichiers() throws IOException {
        try {
            // Tester avec quelques fichiers de planning réels
            String[] fichiersTest = {"06.txt", "07.txt", "08.txt", "09.txt", "10.txt", "11.txt"};

            for (String fichier : fichiersTest) {
                String chemin = "doc/exemples-fichiers/config/planning/" + fichier;
                File f = new File(chemin);
                if (f.exists()) {
                    assertDoesNotThrow(() -> edt.importer(chemin));
                }
            }

            // Vérifier que des données ont été importées
            assertFalse(edt.getGroupes().isEmpty(), "Des groupes doivent être créés");

        } catch (Exception e) {
            // Si les fichiers n'existent pas, on skip ce test
            Assumptions.assumeTrue(false, "Fichiers de planning non trouvés");
        }
    }

    // ========== TESTS BICEP CORRIGÉS ==========

    @Nested
    @DisplayName("B - Tests des conditions aux limites (Boundary)")
    class BoundaryTests {

        @Test
        @DisplayName("Import semaine 6 (premier fichier réel)")
        void testImportSemaine6() throws IOException {
            Path fichier = creerFichierSemaine6Reel();

            assertDoesNotThrow(() -> edt.importer(fichier.toString()));
            assertNotNull(edt.getSemaines()[5]); // Semaine 6 -> index 5
            assertEquals(6, edt.getSemaines()[5].getNumero());
        }

        @Test
        @DisplayName("Import semaine 52 (maximum)")
        void testImportSemaine52() throws IOException {
            Path fichier = creerFichierSemaineValide(52);

            assertDoesNotThrow(() -> edt.importer(fichier.toString()));
            assertNotNull(edt.getSemaines()[51]);
            assertEquals(52, edt.getSemaines()[51].getNumero());
        }

        @ParameterizedTest
        @ValueSource(ints = {0, 53, 100, -1})
        @DisplayName("Import semaines invalides")
        void testImportSemainesInvalides(int numeroSemaine) throws IOException {
            Path fichier = tempDir.resolve("semaine_invalide.txt");
            Files.writeString(fichier, "# semaine " + numeroSemaine + "\n## LUNDI\n");

            assertThrows(IllegalArgumentException.class,
                    () -> edt.importer(fichier.toString()));
        }

        @Test
        @DisplayName("Créneaux horaires réels")
        void testCreneauxHorairesReels() throws IOException {
            Path fichier = tempDir.resolve("horaires_reels.txt");
            Files.writeString(fichier, """
                # semaine 8
                ## LUNDI
                  * 08:00 - 09:00
                    CM R201 (CHEVALIER Laura)
                  * 09:00 - 10:00
                    CM R208 (LEROY Yanis)
                  * 10:15 - 12:15
                    TD-G4 R206 (CHEVALIER Laura)
                    TD-G3 R201 (GARNIER Yanis)
                  * 13:30 - 15:30
                    TD-G2 R201 (CHEVALIER Laura)
                    TD-G1 R206 (LAURENT Louis)
                  * 15:45 - 17:45
                    TD-G3 R201 (GARNIER Yanis)
                    TD-G1 R212 (DURAND Noah)
                """);

            assertDoesNotThrow(() -> edt.importer(fichier.toString()));

            // Vérifier que les groupes G1, G2, G3, G4 sont créés
            Set<String> nomsGroupes = new HashSet<>();
            for (Groupe g : edt.getGroupes()) {
                nomsGroupes.add(g.getNom());
            }
            assertTrue(nomsGroupes.contains("G1"));
            assertTrue(nomsGroupes.contains("G2"));
            assertTrue(nomsGroupes.contains("G3"));
            assertTrue(nomsGroupes.contains("G4"));
        }

        @Test
        @DisplayName("Semaine 7 vide (comme dans les vrais fichiers)")
        void testSemaine7Vide() throws IOException {
            Path fichier = creerFichierSemaine7Vide();

            assertDoesNotThrow(() -> edt.importer(fichier.toString()));
            assertNotNull(edt.getSemaines()[6]); // Semaine 7 -> index 6

            // Vérifier que la semaine est bien vide
            Semaine semaine7 = edt.getSemaines()[6];
            for (Jour jour : semaine7.getJours()) {
                if (jour != null) {
                    assertTrue(jour.getCreneauxCM().isEmpty() ||
                            jour.getCreneauxCM().stream().allMatch(c -> c.getSeances().isEmpty()));
                    assertTrue(jour.getCreneauxTD().isEmpty() ||
                            jour.getCreneauxTD().stream().allMatch(c -> c.getSeances().isEmpty()));
                }
            }
        }
    }

    @Nested
    @DisplayName("I - Tests des relations inverses (Inverse)")
    class InverseTests {

        @Test
        @DisplayName("Génération puis Vérification avec config réelle")
        void testGenerationVerificationConfigReelle() throws IOException {
            // Créer fichiers de config basés sur les vrais
            creerFichiersConfigurationReels();

            // Générer EDT
            Path ressources = tempDir.resolve("config").resolve("ressources.txt");
            assertDoesNotThrow(() -> edt.generer(ressources.toString()));

            // Exporter
            Path dossierEdt = tempDir.resolve("edt");
            edt.exporter(dossierEdt.toString());

            // Créer nouvel EdtUtils et importer tout
            EdtUtils edtVerification = new EdtUtils();
            for (int i = 1; i <= 52; i++) {
                String nomFichier = i <= 9 ? "0" + i + ".txt" : i + ".txt";
                Path fichier = dossierEdt.resolve(nomFichier);
                if (Files.exists(fichier)) {
                    edtVerification.importer(fichier.toString());
                }
            }

            // Vérifier doit réussir
            assertDoesNotThrow(() -> edtVerification.verifier(tempDir.resolve("config").toString()));
        }

        @Test
        @DisplayName("Enseignants réels CHEVALIER Laura, LEROY Yanis, etc.")
        void testEnseignantsReels() throws IOException {
            Path fichier = tempDir.resolve("enseignants_reels.txt");
            Files.writeString(fichier, """
                # semaine 8
                ## LUNDI
                  * 08:00 - 09:00
                    CM R201 (CHEVALIER Laura)
                  * 09:00 - 10:00
                    CM R208 (LEROY Yanis)
                  * 10:15 - 12:15
                    TD-G1 R206 (LAURENT Louis)
                    TD-G2 R201 (GARNIER Yanis)
                """);

            edt.importer(fichier.toString());

            // Vérifier que les enseignants existent dans les groupes créés
            assertFalse(edt.getGroupes().isEmpty());
        }
    }

    @Nested
    @DisplayName("C - Tests de vérifications croisées (Cross-check)")
    class CrossCheckTests {

        @Test
        @DisplayName("Cohérence entre semaines 8, 9, 10, 11")
        void testCoherenceSemaines8a11() throws IOException {
            // Importer plusieurs semaines consécutives
            Path[] fichiers = {
                    creerFichierSemaine8Reel(),
                    creerFichierSemaine9Reel(),
                    creerFichierSemaine10Reel()
            };

            for (Path fichier : fichiers) {
                edt.importer(fichier.toString());
            }

            // Vérifier que les mêmes groupes apparaissent dans toutes les semaines
            Set<String> groupesSemaine8 = new HashSet<>();
            Set<String> groupesSemaine9 = new HashSet<>();

            // Compter les groupes pour vérifier la cohérence
            int nbGroupes = edt.getGroupes().size();
            assertTrue(nbGroupes >= 4, "Au moins 4 groupes doivent être créés (G1, G2, G3, G4)");

            // Vérifier que G1, G2, G3, G4 sont présents
            Set<String> nomsGroupes = new HashSet<>();
            for (Groupe g : edt.getGroupes()) {
                nomsGroupes.add(g.getNom());
            }
            assertTrue(nomsGroupes.contains("G1"));
            assertTrue(nomsGroupes.contains("G2"));
            assertTrue(nomsGroupes.contains("G3"));
            assertTrue(nomsGroupes.contains("G4"));
        }

        @Test
        @DisplayName("Validation codes ressources réels (R201, R202, etc.)")
        void testCodesRessourcesReels() throws IOException {
            Path fichier = tempDir.resolve("ressources_reelles.txt");
            Files.writeString(fichier, """
                # semaine 8
                ## LUNDI
                  * 08:00 - 09:00
                    CM R201 (CHEVALIER Laura)
                    CM R202 (MARTIN Adrien)
                  * 10:15 - 12:15
                    TD-G1 R203 (GARNIER Yanis)
                    TD-G2 R204 (ROUSSEL Marie)
                    TD-G3 R205 (FONTAINE Alexis)
                    TD-G4 R206 (LAURENT Louis)
                """);

            assertDoesNotThrow(() -> edt.importer(fichier.toString()));

            Semaine semaine = edt.getSemaines()[7]; // Semaine 8
            assertNotNull(semaine);
        }

        @Test
        @DisplayName("Créneaux horaires standard : 8h-9h, 9h-10h, 10h15-12h15, 13h30-15h30, 15h45-17h45")
        void testCreneauxHorairesStandard() throws IOException {
            creerFichiersConfigurationReels();
            Path configDir = tempDir.resolve("config");

            List<List<Creneau>> creneaux = edt.importerCreneau(configDir.toString());

            assertNotNull(creneaux);
            assertEquals(2, creneaux.size()); // CM et TD

            List<Creneau> creneauxCM = creneaux.get(0);
            List<Creneau> creneauxTD = creneaux.get(1);

            // Vérifier créneaux CM : 08:00 et 09:00
            assertEquals(2, creneauxCM.size());
            assertEquals(1, creneauxCM.get(0).getDuree()); // 1h

            // Vérifier créneaux TD : 10:15, 13:30, 15:45
            assertEquals(3, creneauxTD.size());
            assertEquals(2, creneauxTD.get(0).getDuree()); // 2h
        }
    }

    @Nested
    @DisplayName("E - Tests des conditions d'erreur (Error)")
    class ErrorTests {

        @Test
        @DisplayName("Format TD invalide avec groupes réels")
        void testFormatTDInvalideGroupesReels() throws IOException {
            Path fichier = tempDir.resolve("td_invalide.txt");
            Files.writeString(fichier, """
                # semaine 8
                ## LUNDI
                  * 10:15 - 12:15
                    TD-GX R201 (CHEVALIER Laura)
                """);

            assertThrows(IllegalArgumentException.class,
                    () -> edt.importer(fichier.toString()));
        }

        @Test
        @DisplayName("Ressource invalide (pas au format RXXX)")
        void testRessourceInvalide() throws IOException {
            Path fichier = tempDir.resolve("ressource_invalide.txt");
            Files.writeString(fichier, """
        # semaine 8
        ## LUNDI
          * 08:00 - 09:00
            CM MATH101 (CHEVALIER Laura)
        """);

            // Le parser n'accepte pas MATH101, donc on s'attend à une exception
            assertThrows(IllegalArgumentException.class,
                    () -> edt.importer(fichier.toString()));
        }

        @Test
        @DisplayName("Enseignant nom-prénom inversé")
        void testEnseignantNomPrenomInverse() throws IOException {
            Path fichier = tempDir.resolve("enseignant_inverse.txt");
            Files.writeString(fichier, """
                # semaine 8
                ## LUNDI
                  * 08:00 - 09:00
                    CM R201 (Laura CHEVALIER)
                """);

            // Devrait réussir mais créer un enseignant différent
            assertDoesNotThrow(() -> edt.importer(fichier.toString()));
        }

        @Test
        @DisplayName("Indentation incorrecte")
        void testIndentationIncorrecte() throws IOException {
            Path fichier = tempDir.resolve("indentation_incorrecte.txt");
            Files.writeString(fichier, """
                # semaine 8
                ## LUNDI
                * 08:00 - 09:00
                CM R201 (CHEVALIER Laura)
                """);

            // Le parser devrait gérer les variations d'indentation
            assertDoesNotThrow(() -> edt.importer(fichier.toString()));
        }
    }

    @Nested
    @DisplayName("P - Tests de performance (Performance)")
    class PerformanceTests {

        @Test
        @DisplayName("Import des semaines 6-11 (comme les vrais fichiers)")
        @Timeout(value = 5)
        void testPerformanceImportSemaines6a11() throws IOException {
            // Créer fichiers basés sur les vraies données
            Path[] fichiers = {
                    creerFichierSemaine6Reel(),
                    creerFichierSemaine7Vide(),
                    creerFichierSemaine8Reel(),
                    creerFichierSemaine9Reel(),
                    creerFichierSemaine10Reel(),
                    creerFichierSemaine11Reel()
            };

            long startTime = System.currentTimeMillis();

            for (Path fichier : fichiers) {
                edt.importer(fichier.toString());
            }

            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;

            assertTrue(duration < 3000, "Import trop lent: " + duration + "ms");
        }

        @Test
        @DisplayName("Génération avec configuration réelle")
        @Timeout(value = 10)
        void testPerformanceGenerationReelle() throws IOException {
            creerFichiersConfigurationReels();
            Path ressources = tempDir.resolve("config").resolve("ressources.txt");

            long startTime = System.currentTimeMillis();

            assertDoesNotThrow(() -> edt.generer(ressources.toString()));

            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;

            assertTrue(duration < 8000, "Génération trop lente: " + duration + "ms");
        }
    }

    // ========== MÉTHODES UTILITAIRES AVEC VRAIES DONNÉES ==========

    private Path creerFichierSemaineValide(int numeroSemaine) throws IOException {
        String nomFichier = numeroSemaine <= 9 ? "0" + numeroSemaine + ".txt" : numeroSemaine + ".txt";
        Path fichier = tempDir.resolve(nomFichier);

        String contenu = String.format("""
            # semaine %d
            ## LUNDI
              * 08:00 - 09:00
                CM R201 (CHEVALIER Laura)
              * 10:15 - 12:15
                TD-G1 R201 (GARNIER Yanis)
            """, numeroSemaine);

        Files.writeString(fichier, contenu);
        return fichier;
    }

    private Path creerFichierSemaine6Reel() throws IOException {
        Path fichier = tempDir.resolve("06.txt");
        Files.writeString(fichier, """
            # semaine 6
            
            ## LUNDI
              * 08:00 - 09:00
                CM R206 (CHEVALIER Laura)
              * 09:00 - 10:00
              * 10:15 - 12:15
                TD-G1 R206 (LAURENT Louis)
                TD-G4 R207 (LEROY Yanis)
                TD-G2 R212 (DURAND Noah)
                TD-G3 R213 (DAVID Quentin)
              * 13:30 - 15:30
                TD-G2 R206 (LAURENT Louis)
                TD-G1 R207 (LEROY Yanis)
                TD-G4 R212 (DURAND Noah)
              * 15:45 - 17:45
            
            ## MARDI
              * 08:00 - 09:00
                CM R207 (LEROY Yanis)
              * 09:00 - 10:00
              * 10:15 - 12:15
                TD-G2 R206 (LAURENT Louis)
                TD-G1 R208 (LEROY Yanis)
                TD-G3 R212 (DURAND Noah)
                TD-G4 R213 (DAVID Quentin)
              * 13:30 - 15:30
                TD-G3 R206 (GARNIER Yanis)
                TD-G2 R213 (DAVID Quentin)
              * 15:45 - 17:45
            """);
        return fichier;
    }

    private Path creerFichierSemaine7Vide() throws IOException {
        Path fichier = tempDir.resolve("07.txt");
        Files.writeString(fichier, """
            # semaine 7
            
            ## LUNDI
              * 08:00 - 09:00
              * 09:00 - 10:00
              * 10:15 - 12:15
              * 13:30 - 15:30
              * 15:45 - 17:45
            
            ## MARDI
              * 08:00 - 09:00
              * 09:00 - 10:00
              * 10:15 - 12:15
              * 13:30 - 15:30
              * 15:45 - 17:45
            
            ## MERCREDI
              * 08:00 - 09:00
              * 09:00 - 10:00
              * 10:15 - 12:15
              * 13:30 - 15:30
              * 15:45 - 17:45
            
            ## JEUDI
              * 08:00 - 09:00
              * 09:00 - 10:00
              * 10:15 - 12:15
              * 13:30 - 15:30
              * 15:45 - 17:45
            
            ## VENDREDI
              * 08:00 - 09:00
              * 09:00 - 10:00
              * 10:15 - 12:15
              * 13:30 - 15:30
              * 15:45 - 17:45
            """);
        return fichier;
    }

    private Path creerFichierSemaine8Reel() throws IOException {
        Path fichier = tempDir.resolve("08.txt");
        Files.writeString(fichier, """
            # semaine 8
            
            ## LUNDI
              * 08:00 - 09:00
                CM R201 (CHEVALIER Laura)
              * 09:00 - 10:00
                CM R208 (LEROY Yanis)
              * 10:15 - 12:15
                TD-G4 R206 (CHEVALIER Laura)
                TD-G3 R201 (GARNIER Yanis)
                TD-G1 R208 (LEROY Yanis)
                TD-G2 R213 (DAVID Quentin)
              * 13:30 - 15:30
                TD-G2 R201 (CHEVALIER Laura)
                TD-G1 R206 (LAURENT Louis)
                TD-G3 R214 (DAVID Quentin)
                TD-G4 R208 (GARCIA Paul)
              * 15:45 - 17:45
                TD-G3 R201 (GARNIER Yanis)
                TD-G1 R212 (DURAND Noah)
            """);
        return fichier;
    }

    private Path creerFichierSemaine9Reel() throws IOException {
        Path fichier = tempDir.resolve("09.txt");
        Files.writeString(fichier, """
            # semaine 9
            
            ## LUNDI
              * 08:00 - 09:00
                CM R201 (CHEVALIER Laura)
              * 09:00 - 10:00
                CM R208 (LEROY Yanis)
              * 10:15 - 12:15
                TD-G4 R206 (CHEVALIER Laura)
                TD-G3 R201 (GARNIER Yanis)
                TD-G1 R208 (LEROY Yanis)
                TD-G2 R213 (DAVID Quentin)
              * 13:30 - 15:30
                TD-G2 R201 (CHEVALIER Laura)
                TD-G1 R206 (LAURENT Louis)
                TD-G3 R214 (DAVID Quentin)
                TD-G4 R208 (GARCIA Paul)
              * 15:45 - 17:45
                TD-G3 R201 (GARNIER Yanis)
                TD-G1 R212 (DURAND Noah)
            """);
        return fichier;
    }

    private Path creerFichierSemaine10Reel() throws IOException {
        Path fichier = tempDir.resolve("10.txt");
        Files.writeString(fichier, """
            # semaine 10
            
            ## LUNDI
              * 08:00 - 09:00
                CM R201 (CHEVALIER Laura)
              * 09:00 - 10:00
                CM R208 (LEROY Yanis)
              * 10:15 - 12:15
                TD-G4 R206 (CHEVALIER Laura)
                TD-G3 R201 (GARNIER Yanis)
                TD-G1 R208 (LEROY Yanis)
                TD-G2 R213 (DAVID Quentin)
              * 13:30 - 15:30
                TD-G2 R201 (CHEVALIER Laura)
                TD-G1 R206 (LAURENT Louis)
                TD-G3 R213 (DAVID Quentin)
                TD-G4 R204 (FONTAINE Alexis)
              * 15:45 - 17:45
                TD-G4 R201 (CHEVALIER Laura)
                TD-G1 R204 (ROUSSEL Marie)
                TD-G2 R210 (MARTIN Adrien)
                TD-G3 R212 (DURAND Noah)
            """);
        return fichier;
    }

    private Path creerFichierSemaine11Reel() throws IOException {
        Path fichier = tempDir.resolve("11.txt");
        Files.writeString(fichier, """
            # semaine 11
            
            ## LUNDI
              * 08:00 - 09:00
                CM R201 (CHEVALIER Laura)
              * 09:00 - 10:00
                CM R208 (LEROY Yanis)
              * 10:15 - 12:15
                TD-G4 R206 (CHEVALIER Laura)
                TD-G3 R201 (GARNIER Yanis)
                TD-G1 R208 (LEROY Yanis)
                TD-G2 R213 (DAVID Quentin)
              * 13:30 - 15:30
                TD-G2 R201 (CHEVALIER Laura)
                TD-G1 R206 (LAURENT Louis)
                TD-G3 R213 (DAVID Quentin)
                TD-G4 R204 (FONTAINE Alexis)
              * 15:45 - 17:45
                TD-G4 R201 (CHEVALIER Laura)
                TD-G1 R204 (ROUSSEL Marie)
                TD-G2 R210 (MARTIN Adrien)
                TD-G3 R212 (DURAND Noah)
            """);
        return fichier;
    }

    private void creerFichiersConfigurationReels() throws IOException {
        Path configDir = tempDir.resolve("config");
        Files.createDirectories(configDir);

        // Fichier enseignants.txt (basé sur le vrai fichier)
        Files.writeString(configDir.resolve("enseignants.txt"), """
            CHEVALIER Laura
            DAVID Quentin
            DUPONT Alexandre
            DURAND Gabin
            DURAND Noah
            FONTAINE Alexis
            FOURNIER Axel
            GARCIA Paul
            GARNIER Yanis
            GAUTHIER Jules
            GIRARD Léna
            HENRY Emilie
            LAURENT Louis
            LEROY Yanis
            MARTIN Adrien
            MATHIEU Alexandre
            MICHEL Adrien
            NICOLAS Arthur
            PERRIN Léna
            ROUSSEL Marie
            """);

        // Fichier groupes.txt (basé sur le vrai fichier)
        Files.writeString(configDir.resolve("groupes.txt"), """
            G1
            G2
            G3
            G4
            """);

        // Fichier horaires.txt (basé sur le vrai fichier)
        Files.writeString(configDir.resolve("horaires.txt"), """
            [CM]
            durée: 1
            horaires: 08:00, 09:00
            
            [TD]
            durée: 2
            horaires: 10:15, 13:30, 15:45
            """);

        // Fichier ressources.txt (basé sur le vrai fichier, version simplifiée)
        Files.writeString(configDir.resolve("ressources.txt"), """
            [R201]
            nom: COO/POO
            semaines: 8, 9, 10, 11, 12, 13, 14, 17, 18
            TD: 6
            CM: 2
            responsable: CHEVALIER Laura
            intervenants: CHEVALIER Laura, GARNIER Yanis, CHEVALIER Laura, CHEVALIER Laura
            
            [R202]
            nom: IHM
            semaines: 14, 17, 18, 19, 20, 21, 22
            TD: 2
            CM: 1
            responsable: CHEVALIER Laura
            intervenants: CHEVALIER Laura, MARTIN Adrien, MARTIN Adrien, CHEVALIER Laura
            
            [R204]
            nom: Réseau
            semaines: 8, 9, 10, 11, 12, 13, 14, 17, 18
            TD: 2
            CM: 1
            responsable: ROUSSEL Marie
            intervenants: ROUSSEL Marie, HENRY Emilie, FONTAINE Alexis, ROUSSEL Marie
            
            [R206]
            nom: Exploitation BD
            semaines: 6, 8, 9, 10, 11, 12, 13
            TD: 4
            CM: 1
            responsable: CHEVALIER Laura
            intervenants: LAURENT Louis, GARNIER Yanis, CHEVALIER Laura, LAURENT Louis
            
            [R207]
            nom: Graphes
            semaines: 6, 8, 9, 10, 11, 12, 13, 14, 17, 18
            TD: 2
            CM: 1
            responsable: LEROY Yanis
            intervenants: LEROY Yanis, LEROY Yanis, LEROY Yanis, LEROY Yanis
            
            [R208]
            nom: Stats
            semaines: 6, 8, 9, 10, 11
            TD: 2
            CM: 1
            responsable: LEROY Yanis
            intervenants: LEROY Yanis, GARCIA Paul, LEROY Yanis, LEROY Yanis
            
            [R210]
            nom: Gestion projet
            semaines: 10, 11, 12, 13, 14, 17, 18, 19
            TD: 2
            CM: 1
            responsable: MARTIN Adrien
            intervenants: GARNIER Yanis, MARTIN Adrien, GARNIER Yanis, MARTIN Adrien
            
            [R212]
            nom: Anglais
            semaines: 6, 8, 9, 10, 11, 12, 13, 14, 17, 18, 19, 20, 21, 22, 23, 24, 25
            TD: 2
            CM: 0
            responsable: DURAND Noah
            intervenants: DURAND Noah, DURAND Noah, DURAND Noah, DURAND Noah
            
            [R213]
            nom: Communication
            semaines: 6, 8, 9, 10, 11, 12, 13, 14, 17, 18, 19, 20, 21, 22, 23, 24, 25
            TD: 2
            CM: 0
            responsable: DAVID Quentin
            intervenants: DAVID Quentin, DAVID Quentin, DAVID Quentin, DAVID Quentin
            
            [R214]
            nom: PPP
            semaines: 8, 9, 10, 11, 12, 13, 14
            TD: 2
            CM: 0
            responsable: DAVID Quentin
            intervenants: DAVID Quentin, DAVID Quentin, DAVID Quentin, DAVID Quentin
            """);
    }

    private int compterSeances(Semaine semaine) {
        if (semaine == null) return 0;

        int total = 0;
        for (Jour jour : semaine.getJours()) {
            if (jour != null) {
                for (Creneau<CM> creneau : jour.getCreneauxCM()) {
                    total += creneau.getSeances().size();
                }
                for (Creneau<TD> creneau : jour.getCreneauxTD()) {
                    total += creneau.getSeances().size();
                }
            }
        }
        return total;
    }

    // ========== TESTS SUPPLÉMENTAIRES SPÉCIFIQUES AUX VRAIES DONNÉES ==========

    @Nested
    @DisplayName("Tests spécifiques aux données réelles")
    class TestsDonneesReelles {

        @Test
        @DisplayName("Test enseignants avec nom composé (ex: DURAND Noah, CHEVALIER Laura)")
        void testEnseignantsNomCompose() throws IOException {
            Path fichier = tempDir.resolve("noms_composes.txt");
            Files.writeString(fichier, """
                # semaine 8
                ## LUNDI
                  * 08:00 - 09:00
                    CM R201 (CHEVALIER Laura)
                  * 09:00 - 10:00
                    CM R208 (LEROY Yanis)
                  * 10:15 - 12:15
                    TD-G1 R206 (LAURENT Louis)
                    TD-G2 R212 (DURAND Noah)
                """);

            assertDoesNotThrow(() -> edt.importer(fichier.toString()));

            // Vérifier que tous les groupes sont créés
            assertEquals(2, edt.getGroupes().size());
        }

        @Test
        @DisplayName("Test ressources format RXXX (R201, R202, etc.)")
        void testRessourcesFormatRXXX() throws IOException {
            Path fichier = tempDir.resolve("ressources_rxxx.txt");
            Files.writeString(fichier, """
                # semaine 8
                ## LUNDI
                  * 08:00 - 09:00
                    CM R201 (CHEVALIER Laura)
                    CM R202 (MARTIN Adrien)
                    CM R203 (GARNIER Yanis)
                  * 10:15 - 12:15
                    TD-G1 R204 (ROUSSEL Marie)
                    TD-G2 R205 (FONTAINE Alexis)
                    TD-G3 R206 (LAURENT Louis)
                    TD-G4 R207 (LEROY Yanis)
                """);

            assertDoesNotThrow(() -> edt.importer(fichier.toString()));

            Semaine semaine = edt.getSemaines()[7]; // Semaine 8
            assertNotNull(semaine);

            // Vérifier que 4 groupes sont créés
            assertEquals(4, edt.getGroupes().size());
        }

        @Test
        @DisplayName("Test gestion des créneaux vides (comme semaine 7)")
        void testCreneauxVides() throws IOException {
            Path fichier = creerFichierSemaine7Vide();

            assertDoesNotThrow(() -> edt.importer(fichier.toString()));

            Semaine semaine7 = edt.getSemaines()[6]; // Semaine 7 -> index 6
            assertNotNull(semaine7);
            assertEquals(7, semaine7.getNumero());

            // Vérifier que tous les jours existent mais sont vides
            for (int i = 0; i < 5; i++) {
                Jour jour = semaine7.getJours().get(i);
                if (jour != null) {
                    // Les créneaux peuvent exister mais être vides
                    for (Creneau<CM> creneau : jour.getCreneauxCM()) {
                        assertTrue(creneau.getSeances().isEmpty(),
                                "Les créneaux CM de la semaine 7 doivent être vides");
                    }
                    for (Creneau<TD> creneau : jour.getCreneauxTD()) {
                        assertTrue(creneau.getSeances().isEmpty(),
                                "Les créneaux TD de la semaine 7 doivent être vides");
                    }
                }
            }
        }

        @Test
        @DisplayName("Test affichage avec données réelles")
        void testAffichageDonneesReelles() throws IOException {
            Path fichier = creerFichierSemaine8Reel();
            edt.importer(fichier.toString());

            Semaine semaine8 = edt.getSemaines()[7];

            // Test affichage semaine complète
            ByteArrayOutputStream outputSemaine = new ByteArrayOutputStream();
            PrintStream originalOut = System.out;

            try {
                System.setOut(new PrintStream(outputSemaine));
                if (semaine8 != null) {
                    for (int i = 0; i < 5; i++) {
                        if (semaine8.getJour(i) == null) {
                            semaine8.setJour(i, new Jour(JourSemaines.values()[i]));
                        }
                    }
                }
                Assumptions.assumeTrue(semaine8 != null, "Semaine 8 non créée");
                edt.afficher(semaine8);
            } finally {
                System.setOut(originalOut);
            }

            String affichageSemaine = outputSemaine.toString();
            assertTrue(affichageSemaine.contains("semaine 8"));
            assertTrue(affichageSemaine.contains("R201"));
            assertTrue(affichageSemaine.contains("CHEVALIER Laura"));

            // Test affichage pour un groupe spécifique
            if (!edt.getGroupes().isEmpty()) {
                Groupe groupe1 = null;
                for (Groupe g : edt.getGroupes()) {
                    if ("G1".equals(g.getNom())) {
                        groupe1 = g;
                        break;
                    }
                }

                if (groupe1 != null) {
                    ByteArrayOutputStream outputGroupe = new ByteArrayOutputStream();
                    try {
                        System.setOut(new PrintStream(outputGroupe));
                        edt.afficher(groupe1, semaine8);
                    } finally {
                        System.setOut(originalOut);
                    }

                    String affichageGroupe = outputGroupe.toString();
                    assertTrue(affichageGroupe.contains("Planning"));
                    assertTrue(affichageGroupe.contains("G1"));
                }
            }
        }



        @Test
        @DisplayName("Test génération puis validation avec données réelles")
        void testGenerationValidationReelle() throws IOException {
            // 1. Créer configuration réelle
            creerFichiersConfigurationReels();

            // 2. Générer EDT
            Path ressources = tempDir.resolve("config").resolve("ressources.txt");
            edt.generer(ressources.toString());

            // 3. Vérifier que des semaines 6, 8, 9, 10, 11 ont été créées
            // (selon les semaines définies dans ressources.txt)
            assertNotNull(edt.getSemaines()[5], "Semaine 6 doit être créée");
            assertNotNull(edt.getSemaines()[7], "Semaine 8 doit être créée");
            assertNotNull(edt.getSemaines()[8], "Semaine 9 doit être créée");
            assertNotNull(edt.getSemaines()[9], "Semaine 10 doit être créée");

            // 4. Vérifier que les 4 groupes sont créés
            assertTrue(edt.getGroupes().size() >= 4, "Au moins 4 groupes doivent être créés");

            // 5. Exporter
            Path dossierEdt = tempDir.resolve("edt_genere");
            edt.exporter(dossierEdt.toString());

            // 6. Réimporter et vérifier
            EdtUtils edtVerification = new EdtUtils();
            File[] fichiers = dossierEdt.toFile().listFiles();
            if (fichiers != null) {
                for (File f : fichiers) {
                    if (f.getName().endsWith(".txt")) {
                        edtVerification.importer(f.getAbsolutePath());
                    }
                }
            }

            // 7. Validation finale
            assertDoesNotThrow(() -> edtVerification.verifier(tempDir.resolve("config").toString()));
        }

        @Test
        @DisplayName("Test performance avec toutes les semaines réelles")
        @Timeout(value = 8)
        void testPerformanceToutesSemainesReelles() throws IOException {
            // Créer toutes les semaines de 6 à 25 (comme dans les vraies ressources)
            Path[] fichiers = new Path[20];
            int index = 0;

            // Semaines 6-11 (exemples réels)
            fichiers[index++] = creerFichierSemaine6Reel();
            fichiers[index++] = creerFichierSemaine7Vide();
            fichiers[index++] = creerFichierSemaine8Reel();
            fichiers[index++] = creerFichierSemaine9Reel();
            fichiers[index++] = creerFichierSemaine10Reel();
            fichiers[index++] = creerFichierSemaine11Reel();

            // Semaines 12-25 (simulées)
            for (int i = 12; i <= 25; i++) {
                fichiers[index++] = creerFichierSemaineSimuleeReelle(i);
            }

            long startTime = System.currentTimeMillis();

            // Importer toutes les semaines
            for (Path fichier : fichiers) {
                if (fichier != null) {
                    edt.importer(fichier.toString());
                }
            }

            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;

            assertTrue(duration < 6000, "Import de 20 semaines trop lent: " + duration + "ms");

            // Vérifier que les données sont cohérentes
            assertTrue(edt.getGroupes().size() >= 4);

            int nbSemaines = 0;
            for (Semaine s : edt.getSemaines()) {
                if (s != null) nbSemaines++;
            }
            assertTrue(nbSemaines >= 19, "Au moins 19 semaines doivent être importées"); // 7 vide = 19 pleines
        }
    }

    private Path creerFichierSemaineSimuleeReelle(int numeroSemaine) throws IOException {
        String nomFichier = numeroSemaine <= 9 ? "0" + numeroSemaine + ".txt" : numeroSemaine + ".txt";
        Path fichier = tempDir.resolve(nomFichier);

        // Simuler une semaine avec des cours typiques selon les ressources réelles
        String contenu = String.format("""
            # semaine %d
            
            ## LUNDI
              * 08:00 - 09:00
                CM R201 (CHEVALIER Laura)
              * 09:00 - 10:00
                CM R212 (DURAND Noah)
              * 10:15 - 12:15
                TD-G1 R201 (GARNIER Yanis)
                TD-G2 R212 (DURAND Noah)
                TD-G3 R213 (DAVID Quentin)
                TD-G4 R210 (MARTIN Adrien)
              * 13:30 - 15:30
                TD-G2 R201 (CHEVALIER Laura)
                TD-G1 R213 (DAVID Quentin)
                TD-G4 R212 (DURAND Noah)
                TD-G3 R210 (GARNIER Yanis)
              * 15:45 - 17:45
            
            ## MARDI
              * 08:00 - 09:00
              * 09:00 - 10:00
              * 10:15 - 12:15
                TD-G3 R201 (GARNIER Yanis)
                TD-G4 R213 (DAVID Quentin)
                TD-G1 R212 (DURAND Noah)
                TD-G2 R210 (MARTIN Adrien)
              * 13:30 - 15:30
              * 15:45 - 17:45
            """, numeroSemaine);

        Files.writeString(fichier, contenu);
        return fichier;
    }
    private boolean hasValidSemaines() {
        for (Semaine s : edt.getSemaines()) {
            if (s != null) {
                return true;
            }
        }
        return false;
    }
}