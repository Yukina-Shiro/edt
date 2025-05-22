package edt.model.structure;


import edt.model.participants.Enseignant;
import edt.model.participants.Groupe;
import edt.model.participants.Ressource;
import edt.model.planning.*;
import edt.model.time.Heure;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;
import java.util.regex.Pattern;

public class Edt {
    private final Semaine[] semaines;
    private final Groupe groupes;
    private final List<Ressource> ressources;
    private final List<Enseignant> enseignant;


    public Edt(Groupe groupes) {
        this.groupes = groupes;
        this.semaines = new Semaine[52];
        this.ressources = new ArrayList<>();
        this.enseignant = new ArrayList<>();
    }

    public Semaine[] getSemaines() {
        return semaines;
    }

    public void exporter() {
        //TODO
    }

    public void exporter(String path) {
        //TODO
    }

    public void importer(String path) {


    }

    public List<Enseignant> importerEnseignant(File fichier) throws FileNotFoundException {
        List<Enseignant> enseignantList = new ArrayList<Enseignant>();
        Scanner sc = new Scanner(fichier);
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

    public List<Groupe> importerGroupe(File fichier) throws FileNotFoundException {
        List<Groupe> groupeList = new ArrayList<Groupe>();
        Scanner sc = new Scanner(fichier);
        while (sc.hasNext()) {
            groupeList.add(new Groupe(sc.next()));

        }
        sc.close();
        return groupeList;
    }

    public <T extends Seance> List<List<Creneau<T>>> importerHoraires(File fichier) throws FileNotFoundException {
        List<Creneau<CM>> creaneauListCm = new ArrayList<>();
        List<Creneau<TD>> creaneauListTd = new ArrayList<>();
        Scanner sc = new Scanner(fichier);
        int duree = 0;
        Integer heure;
        Integer minute;
        Pattern del = null;
        while (sc.hasNext()) {
            if (Objects.equals(sc.next(), "[CM]")) {
                sc.nextLine();
                if (Objects.equals(sc.next(), "durée:")) {
                    duree = sc.nextInt();
                } else {
                    System.out.println("Impossible de lire la durée, format correct :\ndurée:");
                }
                if (Objects.equals(sc.next(), "horaires:")) {
                    del=sc.delimiter();
                    sc.useDelimiter("\\s+|:|, |\\n");
                    while (!sc.hasNext("\\[TD]")) {

                        heure = Integer.valueOf(sc.next());
                        minute = Integer.valueOf(sc.next());
                        Heure h = new Heure(heure, minute);
                        creaneauListCm.add(new Creneau<CM>(h, duree));
                        System.out.println(h.toString());

                    }

                } else {
                    System.out.println("pas trouve horaire");
                }


            }

            sc.useDelimiter(del);
            if (sc.hasNext("\\[TD]")) {

                //Objects.equals(sc.next(), "[TD]")
                sc.next();
                //System.out.println(sc.next());
                if (Objects.equals(sc.next(), "durée:")) {
                    duree = sc.nextInt();
                    System.out.println(duree);
                } else {
                    System.out.println("Impossible de lire la durée, format correct :\ndurée:");
                }
                if (Objects.equals(sc.next(), "horaires:")) {
                    sc.useDelimiter("\\s+|:|, |\\n");


                    while (sc.hasNext()) {
                        heure = Integer.valueOf(sc.next());
                        minute = Integer.valueOf(sc.next());
                        Heure h = new Heure(heure, minute);
                        creaneauListTd.add(new Creneau<>(h, duree));
                        System.out.println(h.toString());
                    }

                } else {
                    System.out.println("pas trouve horaire");
                }


            }


        }
        List<List<Creneau<T>>> retours = new ArrayList<>();
        retours.add((List<Creneau<T>>) (List<?>) creaneauListCm);
        retours.add((List<Creneau<T>>) (List<?>) creaneauListTd);

        return retours;

    }


    public boolean generer() {
        return false;
    }

    public boolean verifier() {
        return false;
    }

}

