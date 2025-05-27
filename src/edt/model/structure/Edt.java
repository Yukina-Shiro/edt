package edt.model.structure;


import edt.model.participants.*;
import edt.model.planning.*;
import edt.model.time.*;



import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.ArrayList;
import java.util.List;

public class Edt {
    private final Semaine[] semaines;
    private final Groupe groupes;
    private final List<Ressource> ressources;
    private final List<Enseignant> enseignants;  // pluriel cohérent

    public Edt(Groupe groupes) {
        this.groupes = groupes;
        this.semaines = new Semaine[52];
        this.ressources = new ArrayList<>();
        this.enseignants = new ArrayList<>();
    }

    public Semaine[] getSemaines() {
        return semaines;
    }

    public void exporter() {
        // TODO
    }

    public void exporter(String path) {
        // TODO
    }

    public void importer(String path) throws FileNotFoundException {
        File file = new File(path);
        if (!file.exists()) {
            throw new FileNotFoundException("Le fichier n'existe pas : " + path);
        }

        Scanner sc = new Scanner(file);

        Pattern PSemaine = Pattern.compile("#\\s*semaine\\s*(\\d+)");
        Pattern PJour = Pattern.compile("##\\s*(\\w+)");
        Pattern PHeures = Pattern.compile("\\*\\s*(\\d{2}):(\\d{2})\\s*-\\s*(\\d{2}):(\\d{2})");
        Pattern PTD = Pattern.compile("TD-G(\\d)\\s+([A-Z]\\d{3})\\s+\\(([^)]+)\\)");
        Pattern PCM = Pattern.compile("CM-G\\s+([A-Z]\\d{3})\\s+\\(([^)]+)\\)");

        Semaine currentSemaine = null;
        Jour currentJour = null;

        while (sc.hasNextLine()) {
            String line = sc.nextLine().trim();
            System.out.println("--" + line);

            Matcher mSemaine = PSemaine.matcher(line);
            Matcher mJour = PJour.matcher(line);
            Matcher mHeures = PHeures.matcher(line);
            Matcher mTD = PTD.matcher(line);
            Matcher mCM = PCM.matcher(line);

            try {
                if (mSemaine.matches()) {
                    int numSemaine = Integer.parseInt(mSemaine.group(1));
                    currentSemaine = new Semaine(numSemaine);
                    semaines[numSemaine - 1] = currentSemaine;
                }

                else if (mJour.matches() && currentSemaine != null) {
                    String jourStr = mJour.group(1).toUpperCase();
                    try {
                        JourSemaines jourEnum = JourSemaines.valueOf(jourStr);
                        currentJour = new Jour(jourEnum);
                        currentSemaine.getJours().set(jourEnum.ordinal(), currentJour);
                    } catch (IllegalArgumentException e) {
                        System.out.println("Jour inconnu : " + jourStr);
                    }
                }

                else if (mHeures.matches() && currentJour != null) {
                    int hDebut = Integer.parseInt(mHeures.group(1));
                    int mDebut = Integer.parseInt(mHeures.group(2));
                    int hFin = Integer.parseInt(mHeures.group(3));
                    int mFin = Integer.parseInt(mHeures.group(4));

                    Heure debut = new Heure(hDebut, mDebut);
                    Heure fin = new Heure(hFin, mFin);
                    int duree = (hFin * 60 + mFin) - (hDebut * 60 + mDebut);

                    if (duree <= 0) {
                        System.out.println("Créneau invalide : heure de fin <= heure de début.");
                        continue;
                    }

                    Creneau<TD> creneauTD = new Creneau<>(debut, duree);
                    Creneau<CM> creneauCM = new Creneau<>(debut, duree);
                    currentJour.getCreneauxTD().add(creneauTD);
                    currentJour.getCreneauxCM().add(creneauCM);
                }

                else if (mTD.matches() && currentJour != null) {
                    int numGroupe = Integer.parseInt(mTD.group(1));
                    String codeRessource = mTD.group(2);
                    String profNomPrenom = mTD.group(3);

                    Enseignant enseignant = findOrCreateEnseignant(profNomPrenom);
                    Ressource ressource = findOrCreateRessource(codeRessource, enseignant);
                    Groupe groupe = new Groupe("G" + numGroupe);

                    TD td = new TD(enseignant, ressource, groupe);

                    if (!currentJour.getCreneauxTD().isEmpty()) {
                        currentJour.getCreneauxTD().get(currentJour.getCreneauxTD().size() - 1).getSeances().add(td);
                    } else {
                        System.out.println("Erreur : Aucun créneau TD disponible pour ajouter la séance.");
                    }
                }

                else if (mCM.matches() && currentJour != null) {
                    String codeRessource = mCM.group(1);
                    String profNomPrenom = mCM.group(2);

                    Enseignant enseignant = findOrCreateEnseignant(profNomPrenom);
                    Ressource ressource = findOrCreateRessource(codeRessource, enseignant);

                    CM cm = new CM(enseignant, ressource);

                    if (!currentJour.getCreneauxCM().isEmpty()) {
                        currentJour.getCreneauxCM().get(currentJour.getCreneauxCM().size() - 1).getSeances().add(cm);
                    } else {
                        System.out.println("Erreur : Aucun créneau CM disponible pour ajouter la séance.");
                    }
                }
            } catch (Exception e) {
                System.out.println("Erreur lors du traitement de la ligne : " + line);
                e.printStackTrace(); // Tu peux commenter ça si tu veux juste afficher l'erreur simple
            }
        }
        sc.close();
    }




    private Enseignant findOrCreateEnseignant(String nomPrenom) {
        String[] parts = nomPrenom.split(" ");
        String nom = parts[0];
        String prenom = parts.length > 1 ? parts[1] : "";

        for (Enseignant e : enseignants) {
            if (e.getNom().equals(nom) && e.getPrenom().equals(prenom)) {
                return e;
            }
        }
        Enseignant newEnseignant = new Enseignant(nom, prenom);
        enseignants.add(newEnseignant);
        return newEnseignant;
    }

    private Ressource findOrCreateRessource(String code, Enseignant enseignant) {
        for (Ressource r : ressources) {
            if (r.getNom().equals(code)) {
                return r;
            }
        }
        Ressource newRessource = new Ressource(code, enseignant);
        ressources.add(newRessource);
        return newRessource;
    }


    public boolean generer() {

        return false;
    }

    public boolean verifier() {
        return false;
    }
}
