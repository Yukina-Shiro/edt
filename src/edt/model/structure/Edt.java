package edt.model.structure;

import edt.model.participants.Enseignant;
import edt.model.participants.Groupe;
import edt.model.participants.Ressource;
import edt.model.planning.*;
import edt.model.time.Heure;
import edt.model.time.Jour;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Edt {
    private final Semaine[] semaines;
    private final List<Groupe> groupes;
    private final List<Ressource> ressourceList;
    private final List<Enseignant> enseignantList;

    public Edt() {
        this.groupes = new ArrayList<>();
        this.semaines = new Semaine[52];
        this.ressourceList = new ArrayList<>();
        this.enseignantList = new ArrayList<>();
    }

    public Semaine[] getSemaines() {
        return semaines;
    }

    public List<Groupe> getGroupes() {
        return groupes;
    }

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
                    Groupe groupe = findOrCreateGroupe("G" + numGroupe);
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

    private Groupe findOrCreateGroupe(String nom) {
        for (Groupe g : groupes) {
            if (g.getNom().equals(nom)) {
                return g;
            }
        }

        Groupe newGroupe = new Groupe(nom);
        groupes.add(newGroupe);
        return newGroupe;
    }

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
    public boolean generer() {
        return false;
    }

    public boolean verifier() {
        return false;
    }


}

