package edt.model.structure;


import edt.model.participants.*;
import edt.model.planning.*;
import edt.model.time.*;


import java.awt.*;
import java.io.File;
import java.io.FileNotFoundException;
import java.lang.reflect.Type;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.ArrayList;
import java.util.List;

public class Edt {
    private  Semaine[] semaines;
    private  List<Groupe> groupes;
    private List<Ressource> ressourceList;
    private List<Enseignant> enseignantList;

    public Edt() {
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
    public void exporter() {
        // TODO
    }

    public void exporter(String path) {
        // TODO
    }

    public void importer(String path) throws FileNotFoundException {
        File file = new File(path);
        Scanner sc = new Scanner(file);

        Pattern PSemaine = Pattern.compile("#\\s*semaine\\s*(\\d+)");
        Pattern PJour = Pattern.compile("##\\s*(\\w+)");
        Pattern PHeures = Pattern.compile("\\*\\s*(\\d{2}):(\\d{2})\\s*-\\s*(\\d{2}):(\\d{2})");
        Pattern PTD = Pattern.compile("TD-G(\\d)\\s+([A-Z]\\d{3})\\s+\\(([^)]+)\\)");
        Pattern PCM = Pattern.compile("CM\\s+([A-Z]\\d{3})\\s+\\(([^)]+)\\)");

        Semaine currentSemaine = null;
        Jour currentJour = null;
        List<Groupe> groupeListe =new ArrayList<Groupe>();
        List<CM> CMListe =new ArrayList<CM>();



        Creneau<TD> creneauTdActuel = null;
        Creneau<CM> creneauCmActuel = null;


        while (sc.hasNextLine()) {
            String line = sc.nextLine().trim();
            //System.out.println("--");

            Matcher mSemaine = PSemaine.matcher(line);
            Matcher mJour = PJour.matcher(line);
            Matcher mHeures = PHeures.matcher(line);
            Matcher mTD = PTD.matcher(line);
            Matcher mCM = PCM.matcher(line);

            if (mSemaine.matches()) {
                int numSemaine = Integer.parseInt(mSemaine.group(1));
                currentSemaine = new Semaine(numSemaine);
                this.semaines[numSemaine - 1] = currentSemaine;
                //System.out.println("semaine " + numSemaine);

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
                //System.out.println("--" + jourStr);
            }

            else if (mHeures.matches() && currentJour != null) {
                int hDebut = Integer.parseInt(mHeures.group(1));
                int mDebut = Integer.parseInt(mHeures.group(2));
                int hFin = Integer.parseInt(mHeures.group(3));
                int mFin = Integer.parseInt(mHeures.group(4));

                Heure debut = new Heure(hDebut, mDebut);
                Heure fin = new Heure(hFin, mFin);
                int duree = (hFin * 60 + mFin) - (hDebut * 60 + mDebut);
                duree= duree/60;
                //System.out.println("--" +hDebut+":"+mDebut+ " " + hFin+":"+mFin +" : "+duree);
                if (hDebut<=9){
                    Creneau<CM> creneauCM = new Creneau<>(debut, duree);
                    creneauCmActuel=creneauCM;
                    currentJour.getCreneauxCM().add(creneauCM);
                }else {
                    Creneau<TD> creneauTD = new Creneau<>(debut, duree);
                    creneauTdActuel=creneauTD;
                    currentJour.getCreneauxTD().add(creneauTD);
                }


            }


            else if (mTD.matches() && currentJour != null) {
                int numGroupe = Integer.parseInt(mTD.group(1));
                String codeRessource = mTD.group(2);
                String profNomPrenom = mTD.group(3);

                Enseignant enseignant = findOrCreateEnseignant(profNomPrenom);

                Ressource ressource = findOrCreateRessource(codeRessource, enseignant);

                Groupe groupe = new Groupe("G" + numGroupe);
                TD td =new TD(enseignant,ressource,groupe);

                assert creneauTdActuel != null;
                creneauTdActuel.getSeances().add(td);

            }

            else if (mCM.matches() && currentJour != null) {
                String codeRessource = mCM.group(1);
                String profNomPrenom = mCM.group(2);

                Enseignant enseignant = findOrCreateEnseignant(profNomPrenom);


                Ressource ressource = findOrCreateRessource(codeRessource, enseignant);


                CM cm = new CM(enseignant, ressource);
                CMListe.add(cm);
                assert creneauCmActuel != null;
                creneauCmActuel.getSeances().add(cm);

                if (!currentJour.getCreneauxCM().isEmpty()) {
                    currentJour.getCreneauxCM().get(currentJour.getCreneauxCM().size() - 1).getSeances().add(cm);
                }
            }
        }
        sc.close();
        this.groupes=groupeListe;
        assert currentSemaine != null;
        //currentSemaine.getJours().ge
        //this.td.set(currentSemaine.getNumero()-1, TDListe);
        //this.cm.set(currentSemaine.getNumero()-1, CMListe);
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


    public boolean generer() {
        return false;
    }

    public boolean verifier() {
        return false;
    }


}
