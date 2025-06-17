package edt.model.structure;

import edt.model.participants.Enseignant;
import edt.model.participants.Groupe;
import edt.model.participants.Ressource;
import edt.model.planning.*;
import edt.model.time.Heure;
import edt.model.time.Jour;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


/**
 * Classe utilitaire pour la gestion des emplois du temps.
 * Cette classe fournit des méthodes pour importer, exporter, générer, afficher et vérifier
 * des emplois du temps au format texte structuré.
 * <p>
 * Elle gère un tableau de 52 semaines avec des créneaux horaires prédéfinis
 * et maintient des listes d'enseignants, groupes et ressources.
 *
 * @author [Nom de l'auteur]
 * @version 1.0
 * @since 1.0
 */
public class EdtUtils {
    private final Semaine[] semaines;
    private final List<Groupe> groupes;
    private final List<Ressource> ressourceList;
    private final List<Enseignant> enseignantList;


    /**
     * Constructeur par défaut de la classe EdtUtils.
     * Initialise les structures de données nécessaires :
     * - Tableau de 52 semaines
     * - Listes vides pour les groupes, enseignants et ressources
     *
     * @throws FileNotFoundException si une erreur d'initialisation survient
     */
    public EdtUtils() throws FileNotFoundException {
        this.semaines = new Semaine[52];
        this.groupes = new ArrayList<>();
        this.enseignantList = new ArrayList<>();
        this.ressourceList = new ArrayList<>();

    }

    /**
     * Retourne le tableau des semaines de l'emploi du temps.
     *
     * @return un tableau de 52 éléments Semaine (certains peuvent être null)
     */
    public Semaine[] getSemaines() {
        return semaines;
    }

    public List<Groupe> getGroupes() {
        return groupes;
    }


    /**
     * Importe un emploi du temps à partir d’un fichier texte.
     * Le fichier doit suivre une structure spécifique incluant les semaines, jours,
     * horaires, et descriptions des CM et TD.
     *
     * @param path chemin vers le fichier à importer.
     * @throws FileNotFoundException    si le fichier n'est pas trouvé.
     * @throws IllegalArgumentException si le contenu du fichier est mal formaté ou contient des erreurs.
     */

    public void importer(String path) throws FileNotFoundException {
        File file = new File(path);
        Scanner sc = new Scanner(file);

        if (!sc.hasNextLine()) {
            sc.close();
            throw new IllegalArgumentException("Le fichier est vide");
        }

        Pattern PSemaine = Pattern.compile("#\\s*semaine\\s*(\\d+)");
        Pattern PJour = Pattern.compile("##\\s*(\\w+)");
        Pattern PHeures = Pattern.compile("\\*\\s*(\\d{2}):(\\d{2})\\s*-\\s*(\\d{2}):(\\d{2})");
        Pattern PTD = Pattern.compile("TD-G([1-9]\\d*)\\s+([A-Z]\\d{3})\\s+\\(([^)]+)\\)");
        Pattern PCM = Pattern.compile("CM\\s+([A-Z]\\d{3})\\s+\\(([^)]+)\\)");

        Semaine currentSemaine = null;
        Jour currentJour = null;

        Creneau<TD> creneauTdActuel = null;
        Creneau<CM> creneauCmActuel = null;

        while (sc.hasNextLine()) {
            String line = sc.nextLine().trim();
            if (line.isEmpty()) continue;

            try {
                Matcher mSemaine = PSemaine.matcher(line);
                Matcher mJour = PJour.matcher(line);
                Matcher mHeures = PHeures.matcher(line);
                Matcher mTD = PTD.matcher(line);
                Matcher mCM = PCM.matcher(line);

                if (mSemaine.matches()) {
                    int numSemaine = Integer.parseInt(mSemaine.group(1));
                    if (numSemaine < 1 || numSemaine > this.semaines.length)
                        throw new IllegalArgumentException("Numéro de semaine invalide : " + numSemaine);
                    if (this.semaines[numSemaine - 1] == null) {
                        currentSemaine = new Semaine(numSemaine);
                        this.semaines[numSemaine - 1] = currentSemaine;
                    } else {
                        currentSemaine = this.semaines[numSemaine - 1];
                    }

                } else if (mJour.matches() && currentSemaine != null) {
                    String jourStr = mJour.group(1).toUpperCase();
                    try {
                        JourSemaines jourEnum = JourSemaines.valueOf(jourStr);
                        currentJour = new Jour(jourEnum);
                        currentSemaine.getJours().set(jourEnum.ordinal(), currentJour);
                    } catch (IllegalArgumentException e) {
                        throw new IllegalArgumentException("Jour inconnu : " + jourStr);
                    }

                } else if (mHeures.matches() && currentJour != null) {
                    int hDebut = Integer.parseInt(mHeures.group(1));
                    int mDebut = Integer.parseInt(mHeures.group(2));
                    int hFin = Integer.parseInt(mHeures.group(3));
                    int mFin = Integer.parseInt(mHeures.group(4));

                    if (hDebut < 0 || hDebut > 23 || mDebut < 0 || mDebut > 59 ||
                            hFin < 0 || hFin > 23 || mFin < 0 || mFin > 59)
                        throw new IllegalArgumentException("Heure invalide : " + line);

                    int duree = (hFin * 60 + mFin) - (hDebut * 60 + mDebut);
                    if (duree <= 0)
                        throw new IllegalArgumentException("Durée invalide (négative ou nulle) : " + line);

                    Heure debut = new Heure(hDebut, mDebut);

                    if (hDebut <= 9) {
                        creneauCmActuel = findOrCreateCreneau(currentJour.getCreneauxCM(), debut, duree / 60);
                    } else {
                        creneauTdActuel = findOrCreateCreneau(currentJour.getCreneauxTD(), debut, duree / 60);
                    }

                } else if (line.startsWith("TD-") && currentJour != null) {
                    if (!mTD.matches()) {
                        throw new IllegalArgumentException("Format TD invalide : " + line);
                    }

                    int numGroupe = Integer.parseInt(mTD.group(1));
                    String codeRessource = mTD.group(2);
                    String profNomPrenom = mTD.group(3);

                    Enseignant enseignant = findOrCreateEnseignant(profNomPrenom);
                    Ressource ressource = findOrCreateRessource(codeRessource, enseignant);
                    Groupe groupe = findGroupe("G" + numGroupe);
                    TD td = new TD(enseignant, ressource, groupe);

                    if (creneauTdActuel == null)
                        throw new IllegalArgumentException("TD trouvé sans créneau : " + line);

                    creneauTdActuel.getSeances().add(td);

                } else if (line.startsWith("CM") && currentJour != null) {
                    if (!mCM.matches()) {
                        throw new IllegalArgumentException("Format CM invalide : " + line);
                    }

                    String codeRessource = mCM.group(1);
                    String profNomPrenom = mCM.group(2);

                    Enseignant enseignant = findOrCreateEnseignant(profNomPrenom);
                    Ressource ressource = findOrCreateRessource(codeRessource, enseignant);
                    CM cm = new CM(enseignant, ressource);

                    if (creneauCmActuel == null)
                        throw new IllegalArgumentException("CM trouvé sans créneau : " + line);

                    creneauCmActuel.getSeances().add(cm);

                } else {
                    throw new IllegalArgumentException("Ligne non reconnue : " + line);
                }

            } catch (Exception e) {
                sc.close();
                throw new IllegalArgumentException("Erreur à la ligne : " + line + " - " + e.getMessage(), e);
            }
        }

        if (currentSemaine == null) {
            throw new IllegalArgumentException("Aucune semaine trouvée dans le fichier");
        }

        sc.close();
    }


    /**
     * Recherche un enseignant existant par nom/prénom, sinon lance une exception.
     *
     * @param nomPrenom le nom complet de l'enseignant
     * @return l'objet Enseignant correspondant
     * @throws NoSuchElementException si aucun enseignant ne correspond
     */

    private Enseignant findOrCreateEnseignant(String nomPrenom) {
        String[] parts = nomPrenom.split(" ");
        String nom = parts[0];
        String prenom = parts.length > 1 ? parts[1] : "";


        for (Enseignant e : enseignantList) {
            if (e.getNom().equals(nom) && e.getPrenom().equals(prenom)) {
                return e;
            }
        }
        Enseignant newEnseignant = new Enseignant(nom, prenom);
        enseignantList.add(newEnseignant);
        return newEnseignant;

    }

    /**
     * Recherche une ressource existante par son code. Si aucune ressource
     * ne correspond, une nouvelle est créée et ajoutée à la liste.
     *
     * @param code       le code de la ressource (ex : "MATH101")
     * @param enseignant l’enseignant associé à cette ressource
     * @return l’objet Ressource correspondant, existant ou nouvellement créé
     */

    private Ressource findOrCreateRessource(String code, Enseignant enseignant) {
        for (Ressource r : ressourceList) {
            if (r.getNom().equals(code)) {
                return r;
            }
        }

        Ressource newRessource = new Ressource(code, enseignant);
        ressourceList.add(newRessource);
        return newRessource;
    }

    /**
     * Recherche un groupe par son nom exact dans la liste importée.
     * Si aucun groupe ne correspond, une exception est levée.
     *
     * @param nom le nom du groupe à chercher (ex : "G1", "G12")
     * @return le Groupe correspondant au nom donné
     * @throws NoSuchElementException si aucun groupe ne correspond
     */

    private Groupe findGroupe(String nom) {
        for (Groupe g : groupes) {
            if (g.getNom().equals(nom)) {
                return g;
            }
        }

        Groupe newGroupe = new Groupe(nom);
        groupes.add(newGroupe);
        return newGroupe;

    }

    /**
     * Recherche un créneau existant ayant le même horaire de début et la même durée.
     * Si aucun ne correspond, un nouveau créneau est créé, ajouté à la liste et retourné.
     *
     * @param creneaux la liste de créneaux existants
     * @param debut    l'heure de début du créneau
     * @param duree    la durée du créneau en heures
     * @param <T>      le type de séance contenu dans le créneau (CM ou TD)
     * @return un Creneau correspondant aux critères, existant ou nouvellement créé
     */

    private <T extends Seance> Creneau<T> findOrCreateCreneau(List<Creneau<T>> creneaux, Heure debut, int duree) {
        for (Creneau<T> c : creneaux) {
            if (c.getDebut().equals(debut) && c.getDuree() == duree) {
                return c;
            }
        }

        Creneau<T> newCreneau = new Creneau<>(debut, duree);
        creneaux.add(newCreneau);
        return newCreneau;
    }

    /**
     * Affiche le contenu d'une semaine donnée (CM et TD) au format texte lisible.
     * Le format suit la logique :
     * <ul>
     *     <li># semaine X</li>
     *     <li>## JOUR</li>
     *     <li>* hh:mm - hh:mm</li>
     *     <li>CM ou TD avec informations sur la ressource, l'enseignant et le groupe</li>
     * </ul>
     *
     * @param s la semaine à afficher
     */

    public void afficher(Semaine s) {
        System.out.println("# semaine " + (s.getNumero()));

        for (Jour jour : s.getJours()) {
            System.out.println("\n## " + jour.getJoursSemaine());
            for (Creneau<CM> creneauCM : jour.getCreneauxCM()) {
                String heuredebutString;
                if (creneauCM.getDebut().getHeure() < 10) {
                    if (creneauCM.getDebut().getMinute() < 10) {
                        heuredebutString = ("  * 0" + creneauCM.getDebut().getHeure() + ":" + "0" + creneauCM.getDebut().getMinute() + " - ");
                    } else {
                        heuredebutString = ("  * 0" + creneauCM.getDebut().getHeure() + ":" + creneauCM.getDebut().getMinute() + " - ");
                    }
                } else {
                    if (creneauCM.getDebut().getMinute() < 10) {
                        heuredebutString = ("  * " + creneauCM.getDebut().getHeure() + ":" + "0" + creneauCM.getDebut().getMinute() + " - ");
                    } else {
                        heuredebutString = ("  * " + creneauCM.getDebut().getHeure() + ":" + creneauCM.getDebut().getMinute() + " - ");
                    }
                }
                if ((creneauCM.getDebut().getHeure() + creneauCM.getDuree()) < 10) {
                    if (creneauCM.getDebut().getMinute() < 10) {
                        System.out.println(heuredebutString + "0" + (creneauCM.getDebut().getHeure() + creneauCM.getDuree()) + ":" + "0" + creneauCM.getDebut().getMinute());
                    } else {
                        System.out.println(heuredebutString + "0" + (creneauCM.getDebut().getHeure() + creneauCM.getDuree()) + ":" + creneauCM.getDebut().getMinute());
                    }
                } else {
                    if (creneauCM.getDebut().getMinute() < 10) {
                        System.out.println(heuredebutString + (creneauCM.getDebut().getHeure() + creneauCM.getDuree()) + ":" + "0" + creneauCM.getDebut().getMinute());
                    } else {
                        System.out.println(heuredebutString + (creneauCM.getDebut().getHeure() + creneauCM.getDuree()) + ":" + creneauCM.getDebut().getMinute());
                    }
                }
                for (CM seance : creneauCM.getSeances()) {
                    System.out.println("    CM " + seance.getRessource().getNom() + " (" + seance.getEnseignant().getNom() + " " + seance.getEnseignant().getPrenom() + ")");
                }
            }

            for (Creneau<TD> creneauTD : jour.getCreneauxTD()) {
                String heuredebutString;
                if (creneauTD.getDebut().getHeure() < 10) {

                    if (creneauTD.getDebut().getMinute() < 10) {
                        heuredebutString = ("  * 0" + creneauTD.getDebut().getHeure() + ":" + "0" + creneauTD.getDebut().getMinute() + " - ");
                    } else {
                        heuredebutString = ("  * 0" + creneauTD.getDebut().getHeure() + ":" + creneauTD.getDebut().getMinute() + " - ");
                    }
                } else {

                    if (creneauTD.getDebut().getMinute() < 10) {
                        heuredebutString = ("  * " + creneauTD.getDebut().getHeure() + ":" + "0" + creneauTD.getDebut().getMinute() + " - ");
                    } else {
                        heuredebutString = ("  * " + creneauTD.getDebut().getHeure() + ":" + creneauTD.getDebut().getMinute() + " - ");
                    }
                }
                if ((creneauTD.getDebut().getHeure() + creneauTD.getDuree()) < 10) {

                    if (creneauTD.getDebut().getMinute() < 10) {
                        System.out.println(heuredebutString + "0" + (creneauTD.getDebut().getHeure() + creneauTD.getDuree()) + ":" + "0" + creneauTD.getDebut().getMinute());
                    } else {
                        System.out.println(heuredebutString + "0" + (creneauTD.getDebut().getHeure() + creneauTD.getDuree()) + ":" + creneauTD.getDebut().getMinute().toString());
                    }
                } else {

                    if (creneauTD.getDebut().getMinute() < 10) {
                        System.out.println(heuredebutString + (creneauTD.getDebut().getHeure() + creneauTD.getDuree()) + ":" + "0" + creneauTD.getDebut().getMinute());
                    } else {
                        System.out.println(heuredebutString + (creneauTD.getDebut().getHeure() + creneauTD.getDuree()) + ":" + creneauTD.getDebut().getMinute().toString());
                    }
                }
                for (TD seance : creneauTD.getSeances()) {
                    System.out.println("    TD-" + seance.getGroupe().getNom() + " " + seance.getRessource().getNom() + " (" + seance.getEnseignant().getNom() + " " + seance.getEnseignant().getPrenom() + ")");
                }


            }
        }
    }

    /**
     * Affiche le planning d'une semaine donnée pour un groupe spécifique, sous forme de tableau structuré.
     * La méthode parcourt tous les créneaux de la semaine, récupère les CM et TD
     * correspondant au groupe, et les affiche dans un tableau de type grille horaire.
     *
     * @param g       le Groupe dont on veut afficher le planning
     * @param semaine la Semaine} concernée
     */

    public void afficher(Groupe g, Semaine semaine) {
        CM[] seanceTabCM = new CM[25];
        TD[] seanceTabTD = new TD[25];
        String[] seanceTabString = new String[25];
        String[] creneauListString = {"08:00 - 09:00", "09:00 - 10:00", "10:15 - 12:15", "13:30 - 15:30", "15:45 - 17:45"};
        int j = 0;
        System.out.println("Planning de la semaine " + (semaine.getNumero()) + " pour le groupe " + g.getNom() + " :");
        System.out.println("+-----------------------------------------------------------------------------------------------------+");
        System.out.println("|    Créneau     |     LUNDI      |     MARDI      |    MERCREDI    |     JEUDI      |    VENDREDI    |");
        System.out.println("+-----------------------------------------------------------------------------------------------------+");
        for (Jour jour : semaine.getJours()) {

            for (Creneau<CM> creneauCM : jour.getCreneauxCM()) {

                if (creneauCM.getSeances().equals(new ArrayList<Seance>())) {
                    j++;
                } else for (CM s : creneauCM.getSeances()) {

                    seanceTabCM[j] = s;
                    j++;
                }
            }

            for (Creneau<TD> creneauTD : jour.getCreneauxTD()) {
                int t = 0;
                for (TD s : creneauTD.getSeances()) {
                    if (s.getGroupe() == g) {
                        seanceTabTD[j] = s;
                        j++;
                        t = 1;
                    }
                }
                if (t == 0) {
                    j++;
                }
            }

        }
        for (int i = 0; i < 25; i++) {
            if (seanceTabCM[i] == null) {
                if (seanceTabTD[i] == null) {
                    seanceTabString[i] = "       ";
                } else {
                    seanceTabString[i] = "TD " + seanceTabTD[i].getRessource().getNom();
                }
            } else {
                seanceTabString[i] = "CM " + seanceTabCM[i].getRessource().getNom();
            }
        }
        for (int i = 0; i < 5; i++) {
            System.out.println("| " + creneauListString[i] + "  |     " + seanceTabString[i] + "    |     " + seanceTabString[i + 5] + "    |     " + seanceTabString[i + 10] + "    |     " + seanceTabString[i + 15] + "    |     " + seanceTabString[i + 20] + "    |");
            System.out.println("+-----------------------------------------------------------------------------------------------------+");
        }

    }

    /**
     * Exporte l’ensemble des semaines de l'emploi du temps dans des fichiers texte séparés.
     * Chaque fichier représente une semaine et est nommé avec le préfixe donné suivi du numéro
     * de la semaine (ex: "edt01.txt", "edt02.txt", etc.). Le contenu du fichier respecte le
     * format d’import attendu (avec balises "# semaine", "## jour", "* horaire", etc.).
     *
     * @param dossierPath préfixe utilisé pour nommer les fichiers exportés
     * @throws IOException si une erreur d’écriture de fichier survient
     */

    public void exporter(String dossierPath) throws IOException {
        File file;
        File dossier = new File(dossierPath);
        dossier.mkdir();
        for (Semaine s : this.semaines) {
            int i = s.getNumero() + 1;
            if (i <= 9) {
                file = new File(dossierPath + "/0" + i + ".txt");
            } else {
                file = new File(dossierPath + "/" + i + ".txt");
            }

            FileWriter fw = new FileWriter(file);
            fw.write("# semaine " + (s.getNumero() + 1));

            for (Jour jour : s.getJours()) {
                fw.write("\n");
                fw.write("\n## " + jour.getJoursSemaine());
                for (Creneau<CM> creneauCM : jour.getCreneauxCM()) {
                    if (creneauCM.getDebut().getHeure() < 10) {
                        fw.write("\n  * 0" + creneauCM.getDebut().getHeure() + ":");
                        if (creneauCM.getDebut().getMinute() < 10) {
                            fw.write("0" + creneauCM.getDebut().getMinute() + " - ");
                        } else {
                            fw.write(creneauCM.getDebut().getMinute() + " - ");
                        }
                    } else {
                        fw.write("\n  * " + creneauCM.getDebut().getHeure() + ":");
                        if (creneauCM.getDebut().getMinute() < 10) {
                            fw.write("0" + creneauCM.getDebut().getMinute() + " - ");
                        } else {
                            fw.write(creneauCM.getDebut().getMinute() + " - ");
                        }
                    }
                    if ((creneauCM.getDebut().getHeure() + creneauCM.getDuree()) < 10) {
                        fw.write("0" + (creneauCM.getDebut().getHeure() + creneauCM.getDuree()) + ":");
                        if (creneauCM.getDebut().getMinute() < 10) {
                            fw.write("0" + creneauCM.getDebut().getMinute());
                        } else {
                            fw.write(creneauCM.getDebut().getMinute());
                        }
                    } else {
                        fw.write((creneauCM.getDebut().getHeure() + creneauCM.getDuree()) + ":");
                        if (creneauCM.getDebut().getMinute() < 10) {
                            fw.write("0" + creneauCM.getDebut().getMinute());
                        } else {
                            fw.write(creneauCM.getDebut().getMinute());
                        }
                    }
                    for (CM seance : creneauCM.getSeances()) {
                        fw.write("\n    CM " + seance.getRessource().getNom() + " (" + seance.getEnseignant().getNom() + " " + seance.getEnseignant().getPrenom() + ")");
                    }
                }

                for (Creneau<TD> creneauTD : jour.getCreneauxTD()) {
                    if (creneauTD.getDebut().getHeure() < 10) {
                        fw.write("\n  * 0" + creneauTD.getDebut().getHeure() + ":");
                        if (creneauTD.getDebut().getMinute() < 10) {
                            fw.write("0" + creneauTD.getDebut().getMinute() + " - ");
                        } else {
                            fw.write(creneauTD.getDebut().getMinute() + " - ");
                        }
                    } else {
                        fw.write("\n  * " + creneauTD.getDebut().getHeure() + ":");
                        if (creneauTD.getDebut().getMinute() < 10) {
                            fw.write("0" + creneauTD.getDebut().getMinute() + " - ");
                        } else {
                            fw.write(creneauTD.getDebut().getMinute() + " - ");
                        }
                    }
                    if ((creneauTD.getDebut().getHeure() + creneauTD.getDuree()) < 10) {
                        fw.write("0" + (creneauTD.getDebut().getHeure() + creneauTD.getDuree()) + ":");
                        if (creneauTD.getDebut().getMinute() < 10) {
                            fw.write("0" + creneauTD.getDebut().getMinute());
                        } else {
                            fw.write(creneauTD.getDebut().getMinute().toString());
                        }
                    } else {
                        fw.write((creneauTD.getDebut().getHeure() + creneauTD.getDuree()) + ":");
                        if (creneauTD.getDebut().getMinute() < 10) {
                            fw.write("0" + creneauTD.getDebut().getMinute());
                        } else {
                            fw.write(creneauTD.getDebut().getMinute().toString());
                        }
                    }
                    for (TD seance : creneauTD.getSeances()) {
                        fw.write("\n    TD-" + seance.getGroupe().getNom() + " " + seance.getRessource().getNom() + " (" + seance.getEnseignant().getNom() + " " + seance.getEnseignant().getPrenom() + ")");
                    }
                }
            }
            fw.close();
        }
    }


    /**
     * Génère l'emploi du temps à partir d'un fichier de configuration situé au chemin donné.
     * Cette méthode lit un fichier texte décrivant les ressources pédagogiques (cours CM et TD),
     * leurs durées, les semaines concernées, les enseignants et les groupes,
     * puis construit les semaines, jours, créneaux, et assigne les séances correspondantes.
     * La méthode initialise d'abord 52 semaines avec des créneaux horaires prédéfinis.
     * Elle parse ensuite le fichier ligne par ligne en utilisant des expressions régulières
     * pour identifier les différentes sections (ressource, semaines, TD, CM, responsables, intervenants).
     * Chaque ressource est ensuite triée par nombre de semaines prévues décroissant,
     * puis les créneaux CM et TD sont remplis pour chaque semaine, groupe et enseignant.
     *
     * @param path chemin vers le fichier de configuration décrivant les ressources et séances
     * @throws FileNotFoundException    si le fichier spécifié n'existe pas
     * @throws IllegalArgumentException si le fichier est vide, mal formaté ou contient des données invalides
     */

    public void generer(String path) throws IOException {
        File file = new File(path);
        if (!file.exists()) {
            throw new FileNotFoundException("Le fichier spécifié n'existe pas : " + path);
        }
        Scanner sc = new Scanner(file);

        // Initialisation des structures de données
        List<Integer> listeNombreTD = new ArrayList<>();  // Liste des heures de TD par ressource
        List<Integer> listeNombreCM = new ArrayList<>();  // Liste des heures de CM par ressource
        List<Ressource> listeRessource = new ArrayList<>();  // Liste des ressources
        Ressource ressourceActuelle = null;

        Scanner scanTemporaire;
        List<Integer> ordre = new ArrayList<>();  // Ordre de traitement des ressources
        int r = -1;  // Compteur pour l'index des ressources
        Semaine semaineActuelle;
        int TDParSemaine;
        int CMParSemaine;
        int tParCreneau;
        Groupe groupeActuel;
        Heure h1 = new Heure(8, 0);
        Heure h2 = new Heure(9, 0);
        Heure h3 = new Heure(10, 15);
        Heure h4 = new Heure(13, 30);
        Heure h5 = new Heure(15, 45);

        for (int i = 0; i < 52; i++) {
            semaineActuelle = new Semaine(i);
            for (int j = 0; j < 5; j++) {
                semaineActuelle.setJour(j, new Jour(JourSemaines.values()[j]));

                semaineActuelle.getJour(j).getCreneauxCM().add(new Creneau<>(h1, 1));
                semaineActuelle.getJour(j).getCreneauxCM().add(new Creneau<>(h2, 1));
                semaineActuelle.getJour(j).getCreneauxTD().add(new Creneau<>(h3, 2));
                semaineActuelle.getJour(j).getCreneauxTD().add(new Creneau<>(h4, 2));
                semaineActuelle.getJour(j).getCreneauxTD().add(new Creneau<>(h5, 2));
            }
            this.semaines[i] = semaineActuelle;
        }


        if (!sc.hasNextLine()) {
            sc.close();
            throw new IllegalArgumentException("Le fichier est vide");
        }

        // Expressions régulières pour parser les différentes sections du fichier
        Pattern PRessource = Pattern.compile("\\[([A-Z]\\d{3})]\\s?");  // Format: [INF101]
        Pattern PSemaine = Pattern.compile("semaines:\\s*(.+)");  // Format: semaines: 1,2,3
        Pattern PNom = Pattern.compile("nom:\\s*(.+)");  // Format: nom: Mathématiques
        Pattern PTD = Pattern.compile("TD:\\s*(.+)");  // Format: TD: 10
        Pattern PCM = Pattern.compile("CM:\\s*(.+)");  // Format: CM: 4
        Pattern PResponsable = Pattern.compile("responsable:\\s*(.+)");  // Format: responsable: Dupont Jean
        Pattern PIntervenants = Pattern.compile("intervenants:\\s*(.+)");  // Format: intervenants: Martin Marie, Dupont Jean

        // Lecture ligne par ligne du fichier
        while (sc.hasNextLine()) {
            String line = sc.nextLine().trim();
            if (line.isEmpty()) continue;

            try {
                Matcher mRessource = PRessource.matcher(line);
                Matcher mNom = PNom.matcher(line);
                Matcher mSemaine = PSemaine.matcher(line);
                Matcher mTD = PTD.matcher(line);
                Matcher mCM = PCM.matcher(line);
                Matcher mResponsable = PResponsable.matcher(line);
                Matcher mIntervenants = PIntervenants.matcher(line);

                // Traitement des différentes sections du fichier
                if (mRessource.matches()) {
                    ressourceActuelle = new Ressource(mRessource.group(1), null);
                    listeRessource.add(ressourceActuelle);
                    r += 1;

                } else if (mNom.matches()) {


                } else if (mSemaine.matches()) {
                    // Parsing des numéros de semaines
                    scanTemporaire = new Scanner(mSemaine.group(1));
                    scanTemporaire.useDelimiter("[,\\s]+");

                    while (scanTemporaire.hasNext()) {
                        if (!scanTemporaire.hasNextInt()) {
                            throw new IllegalArgumentException("Numéro de semaine invalide : " + scanTemporaire.next());
                        }
                        listeRessource.get(r).getSemainesPrevues().add(scanTemporaire.nextInt());
                    }
                    scanTemporaire.close();

                } else if (mTD.matches()) {
                    listeNombreTD.add(Integer.valueOf(mTD.group(1)));

                } else if (mCM.matches()) {
                    listeNombreCM.add(Integer.valueOf(mCM.group(1)));

                } else if (mResponsable.matches()) {
                    String[] infoProfesseur = mResponsable.group(1).trim().split(" ", 2);
                    if (infoProfesseur.length < 2) {
                        throw new IllegalArgumentException("Nom du responsable invalide : " + mResponsable.group(1));
                    }
                    listeRessource.get(r).setEnseignant(findOrCreateEnseignant(infoProfesseur[0] + " " + infoProfesseur[1]));

                } else if (mIntervenants.matches()) {
                    // Parsing des intervenants
                    scanTemporaire = new Scanner(mIntervenants.group(1));
                    scanTemporaire.useDelimiter("[,\\s]+");
                    while (scanTemporaire.hasNext()) {
                        listeRessource.get(r).getEnseignants().add(findOrCreateEnseignant(scanTemporaire.next() + " " + scanTemporaire.next()));
                    }
                    scanTemporaire.close();

                } else {
                    throw new IllegalArgumentException("Ligne non reconnue : " + line);
                }

            } catch (Exception e) {
                sc.close();
                throw new IllegalArgumentException("Erreur à la ligne : " + line + " - " + e.getMessage(), e);
            }
        }

        // Vérification qu'au moins une ressource a été trouvée
        if (ressourceActuelle == null) {
            throw new IllegalArgumentException("Aucune ressource trouvée dans le fichier");
        }

        sc.close();

        // Initialisation de l'ordre de traitement des ressources
        for (int i = 0; i < listeRessource.size(); i++) {
            ordre.add(i);
        }

        // Tri des ressources par nombre de semaines décroissant
        // (les ressources avec plus de semaines sont traitées en premier)
        for (int i = 0; i < listeRessource.size() - 1; i++) {
            int maxIndex = i;
            for (int j = i + 1; j < listeRessource.size(); j++) {
                if (listeRessource.get(ordre.get(j)).getSemainesPrevues().size() >
                        listeRessource.get(ordre.get(maxIndex)).getSemainesPrevues().size()) {
                    maxIndex = j;
                }
            }
            // Échange des positions
            int temp = ordre.get(i);
            ordre.set(i, ordre.get(maxIndex));
            ordre.set(maxIndex, temp);
        }

        // Génération de l'emploi du temps pour chaque ressource
        for (int ressource : ordre) {
            for (int semaine : listeRessource.get(ressource).getSemainesPrevues()) {
                if (semaine < 1 || semaine > 52) {
                    System.err.println("Semaine hors limites (1-52) : " + semaine);
                }

                // Gestion des CM
                CMParSemaine = listeNombreCM.get(ressource);
                semaineActuelle = this.semaines[semaine - 1];

                // Placement des CM dans les créneaux disponibles
                for (Jour j : semaineActuelle.getJours()) {
                    for (Creneau c : j.getCreneauxCM()) {
                        if (c.getSeances().isEmpty() && CMParSemaine != 0) {
                            c.getSeances().add(new CM(listeRessource.get(ressource).getEnseignant(), listeRessource.get(ressource)));
                            CMParSemaine -= c.getDuree();
                        }
                    }
                }

                // Gestion des TD
                TDParSemaine = listeNombreTD.get(ressource);
                for (int i = 0; i < listeRessource.get(ressource).getEnseignants().size(); i++) {
                    TDParSemaine = listeNombreTD.get(ressource);
                    groupeActuel = findGroupe("G" + (i + 1));
                    this.groupes.add(groupeActuel);

                    // Placement des TD pour chaque jour
                    for (Jour j : semaineActuelle.getJours()) {
                        for (Creneau c : j.getCreneauxTD()) {
                            if (TDParSemaine != 0) {
                                // Vérification si le groupe a déjà un TD dans ce créneau
                                tParCreneau = 0;
                                if (c.getSeances().isEmpty()) {
                                    c.getSeances().add(new TD(listeRessource.get(ressource).getEnseignants().get(i), listeRessource.get(ressource), groupeActuel));
                                    TDParSemaine -= c.getDuree();
                                } else {

                                    for (Object o : c.getSeances()) {
                                        TD sce = (TD) o;

                                        if (sce.getGroupe().getNom().equals(groupeActuel.getNom()) || (sce.getEnseignant().getNom().equals(listeRessource.get(ressource).getEnseignants().get(i).getNom()) && sce.getEnseignant().getPrenom().equals(listeRessource.get(ressource).getEnseignants().get(i).getPrenom()))) {
                                            tParCreneau = 1;
                                            break;
                                        }
                                    }

                                    if (tParCreneau == 0) {

                                        c.getSeances().add(new TD(listeRessource.get(ressource).getEnseignants().get(i), listeRessource.get(ressource), groupeActuel));

                                        TDParSemaine -= c.getDuree();
                                    }


                                }
                            }
                        }
                    }

                    if (TDParSemaine != 0) {
                        for (Jour j : semaineActuelle.getJours()) {

                            for (Creneau c : j.getCreneauxTD()) {
                                if (TDParSemaine != 0) {
                                    tParCreneau = 0;
                                    if (c.getSeances().isEmpty()) {
                                        c.getSeances().add(new TD(listeRessource.get(ressource).getEnseignants().get(i), listeRessource.get(ressource), groupeActuel));
                                        TDParSemaine -= c.getDuree();
                                    } else {

                                        for (Object o : c.getSeances()) {
                                            TD sce = (TD) o;

                                            if (sce.getGroupe().getNom().equals(groupeActuel.getNom()) || (sce.getEnseignant().equals(listeRessource.get(ressource).getEnseignant()))) {
                                                tParCreneau = 1;
                                                break;
                                            }
                                        }


                                        if (tParCreneau == 0) {

                                            c.getSeances().add(new TD(listeRessource.get(ressource).getEnseignant(), listeRessource.get(ressource), groupeActuel));

                                            TDParSemaine -= c.getDuree();
                                        }


                                    }
                                }
                            }
                        }
                    }

                    if (TDParSemaine != 0) {
                        System.err.println("Erreur de placement TD - semaine " + semaineActuelle.getNumero() + ", groupe G" + (i + 1) +
                                " : " + TDParSemaine + "h non placées.");
                    }
                }
                if (CMParSemaine != 0) {
                    System.err.println("Erreur de placement CM - semaine " + semaineActuelle.getNumero() +
                            " : " + CMParSemaine + "h non placées.");
                }
            }
            this.ressourceList.add(listeRessource.get(ressource));
        }
    }

    /**
     * Importe la liste des enseignants depuis un fichier texte.
     * Le fichier est attendu au chemin fixe "doc/exemples-fichiers/config/enseignants.txt".
     * Chaque ligne du fichier doit contenir le nom puis le prénom d'un enseignant, séparés par des espaces.
     *
     * @return une liste d'objets Enseignant extraits du fichier
     * @throws FileNotFoundException si le fichier des enseignants n'est pas trouvé
     */

    private List<Enseignant> importerEnseignant(String configEnseignant) throws FileNotFoundException {
        List<Enseignant> enseignantList = new ArrayList<Enseignant>();
        File file = new File(configEnseignant + "/enseignants.txt");
        Scanner sc = new Scanner(file);
        String prenom;
        String nom;
        while (sc.hasNext()) {
            nom = sc.next();
            prenom = sc.next();
            enseignantList.add(new Enseignant(nom, prenom));
        }
        sc.close();
        return enseignantList;
    }

    /**
     * Importe la liste des groupes depuis un fichier texte.
     * Le fichier est attendu au chemin fixe "doc/exemples-fichiers/config/groupes.txt".
     * Chaque ligne du fichier doit contenir le nom d'un groupe.
     *
     * @return une liste d'objets Groupe extraits du fichier
     * @throws FileNotFoundException si le fichier des groupes n'est pas trouvé
     */

    private List<Groupe> importerGroupe(String configGroupe) throws FileNotFoundException {
        List<Groupe> groupeList = new ArrayList<Groupe>();
        File file = new File(configGroupe + "/groupes.txt");
        Scanner sc = new Scanner(file);
        while (sc.hasNext()) {
            groupeList.add(new Groupe(sc.next()));
        }
        sc.close();
        return groupeList;
    }

    public List<List<Creneau>> importerCreneau(String configCreneau) throws FileNotFoundException {
        Pattern PTD = Pattern.compile("\\[TD\\]");  // Format: TD: 10
        Pattern PCM = Pattern.compile("\\[CM\\]");
        Pattern Pduree = Pattern.compile("durée:\\s*(.+)");
        Pattern PHoraire = Pattern.compile("horaires:\\s*(.+)");
        List<Creneau> CMTest = new ArrayList<Creneau>();
        List<Creneau> TDTest = new ArrayList<Creneau>();
        File file = new File(configCreneau + "/horaires.txt");
        Scanner sc = new Scanner(file);
        int CMOuTD = 0;
        int dureeTest = 0;
        while (sc.hasNextLine()) {
            String line = sc.nextLine().trim();
            if (line.isEmpty()) continue;

            try {

                Matcher mDuree = Pduree.matcher(line);
                Matcher mhoraire = PHoraire.matcher(line);
                Matcher mTD = PTD.matcher(line);
                Matcher mCM = PCM.matcher(line);
                Scanner scanTemporaire;


                if (mCM.matches()) {
                    CMOuTD = 0;
                } else if (mTD.matches()) {
                    CMOuTD = 1;
                } else if (mhoraire.matches()) {
                    scanTemporaire = new Scanner(mhoraire.group(1));
                    scanTemporaire.useDelimiter("[,\\s:]+");

                    while (scanTemporaire.hasNext()) {

                        if (!scanTemporaire.hasNextInt()) {
                            throw new IllegalArgumentException("heure invalide : " + scanTemporaire.next());
                        }
                        if (CMOuTD == 0) {
                            CMTest.add(new Creneau<>(new Heure(scanTemporaire.nextInt(), scanTemporaire.nextInt()), dureeTest));
                        } else if (CMOuTD == 1) {
                            TDTest.add(new Creneau<>(new Heure(scanTemporaire.nextInt(), scanTemporaire.nextInt()), dureeTest));
                        }
                    }
                    scanTemporaire.close();

                } else if (mDuree.matches()) {

                    dureeTest = Integer.parseInt(mDuree.group(1));

                } else {
                    throw new IllegalArgumentException("Ligne non reconnue : " + line);
                }

            } catch (Exception e) {
                sc.close();
                throw new IllegalArgumentException("Erreur à la ligne : " + line + " - " + e.getMessage(), e);
            }
        }
        sc.close();
        List<List<Creneau>> Resultat = new ArrayList<>();
        Resultat.add(CMTest);
        Resultat.add(TDTest);
        return Resultat;
    }


    /**
     * Vérifie la conformité de l'emploi du temps actuel avec les fichiers de configuration.
     * Cette méthode contrôle que :
     * <ul>
     *     <li>Tous les enseignants utilisés sont présents dans le fichier enseignants.txt</li>
     *     <li>Tous les groupes utilisés sont présents dans le fichier groupes.txt</li>
     *     <li>Tous les créneaux utilisés correspondent aux horaires définis dans horaires.txt</li>
     * </ul>
     *
     * @param config chemin vers le dossier de configuration contenant les fichiers de référence
     * @throws FileNotFoundException  si un des fichiers de configuration n'est pas trouvé
     * @throws NoSuchElementException si un élément de l'EDT n'est pas conforme aux fichiers de configuration
     */

    public void verifier(String config) throws FileNotFoundException {
        List<Enseignant> enseigantsTest = importerEnseignant(config);
        List<Groupe> groupesTest = importerGroupe(config);
        List<Creneau> CMTest = importerCreneau(config).get(0);
        List<Creneau> TDTest = importerCreneau(config).get(1);
        for (Enseignant e : this.enseignantList) {
            if (!enseigantsTest.contains(e)) {
                throw new NoSuchElementException("Aucun enseignant de ce nom dans les fichiers : " + e.toString());
            }
        }
        for (Groupe g : this.groupes) {
            if (!groupesTest.contains(g)) {
                throw new NoSuchElementException("Aucun groupe de ce nom dans les fichiers : " + g.toString());
            }
        }


        for (Semaine s : this.semaines) {
            for (Jour j : s.getJours()) {
                for (Creneau<CM> cm : j.getCreneauxCM()) {
                    if (!CMTest.contains(cm)) {
                        throw new NoSuchElementException("Aucun CM de ce genre dans les fichiers : " + cm.toString());
                    }
                }
                for (Creneau<TD> td : j.getCreneauxTD()) {
                    if (!TDTest.contains(td)) {
                        throw new NoSuchElementException("Aucun TD de ce genre dans les fichiers : " + td.toString());
                    }
                }

            }

        }
        System.out.println("L'EDT est conforme aux exigences");

    }


}
