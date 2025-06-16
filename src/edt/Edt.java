package edt;
import java.io.File;  // Import the File class
import java.io.FileNotFoundException;  // Import this class to handle errors
import java.io.IOException;
import java.nio.file.Path;
import java.util.Scanner; // Import the Scanner class to read text files

import edt.model.participants.Groupe;
import edt.model.planning.*;
import edt.model.structure.EdtUtils;
import edt.server.ServeurEdt;

public class Edt {

    private static EdtUtils edt;

    static {
        try {
            edt = new EdtUtils();
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    ;
    private static String dossier="doc/mon_edt";
    private static String config="doc/exemples-fichiers/config";



    public static void main(String[] args) throws IOException {
        if (args.length < 1) {
            afficherAide();
            return;
        }

        String commande = args[0];

        switch (commande) {
            case "creer":
                creerEmploiDuTemps(args);
                break;

            case "verifier":
                verifierEmploiDuTemps(args);
                break;

            case "voir":
                voirEmploiDuTemps(args);
                break;

            case "web":
                lancerServeurWeb(args);
                break;

            default:
                System.out.println("Commande inconnue : " + commande);
                afficherAide();
        }
    }

    private static void afficherAide() {
        System.out.println("Utilisation : edt <commande>");
        System.out.println("Commandes disponibles :");
        System.out.println("  creer      - Création d'un nouvel emploi du temps");
        System.out.println("  verifier   - Vérification d'un emploi du temps existant");
        System.out.println("  voir       - Visualisation de l'emploi du temps dans le terminal");
        System.out.println("  web        - Lance un serveur web interactif pour visualiser l'emploi du temps");
    }

    private static void creerEmploiDuTemps(String[] args) throws IOException {

        for (int i=1;i<args.length;i++){
            switch (args[i]){
                case "--cfg":
                    i++;
                    config=args[i];
                    break;

                case "--dst":
                    i++;
                    dossier=args[i];
                    break;

                case "--force":
                    File aDetruire=new File(dossier);
                    for (File f:aDetruire.listFiles()){
                        f.delete();
                    }
                    aDetruire.delete();
                    break;
                default:
                    System.out.println("Commande inconnue : " + args[i]);

            }
        }
        edt.generer(config+"/ressources.txt");
        edt.exporter(dossier);
        System.out.println("Emploi du temps créé");
    }
    
    private static void importerEmploiDuTemps(File emploiDuTempsFichier) throws FileNotFoundException {
    	Scanner scanner = new Scanner(emploiDuTempsFichier);
    	Semaine s;
    	JourSemaines j;
    	
    	
    	
    	while(scanner.hasNextLine()) {
    		
    		if (scanner.hasNext("# semaine ")) {
    			s=new Semaine(scanner.nextInt());
    		}
    		if (scanner.hasNext("## ")) {
    			//j=(scanner.next());
    		}
    		if (scanner.hasNext("\\* ")) {
    			//j=(scanner.next());
    		}
    		
    		System.out.println(scanner.nextLine());
			//new Enseignant(scanner.nextLine());
		}
    	
    	
    	scanner.close();
        System.out.println("Création d'un nouvel emploi du temps...");
    }


    private static void verifierEmploiDuTemps(String[] args) throws FileNotFoundException {

        for (int i=1;i<args.length;i++){
            switch (args[i]){
                case "--cfg":
                    i++;
                    config=args[i];
                    break;

                case "--src":
                    i++;
                    dossier=args[i];
                    break;

                default:
                    System.out.println("Commande inconnue : " + args[i]);

            }
        }

        for (int i=1;i<53;i++){
            if (i<=9){
                edt.importer(dossier+"/0"+i+".txt");
            }else {
                edt.importer(dossier+"/"+i+".txt");
            }

        }

        edt.verifier(config);
        System.out.println("Emplois du temps valide");
    }

    private static void voirEmploiDuTemps(String[] args) throws FileNotFoundException {
        int groupe = 0;
        for (int i=2;i<args.length;i++){
            switch (args[i]){
                case "--cfg":
                    i++;
                    config=args[i];
                    break;

                case "--src":
                    i++;
                    dossier=args[i];
                    break;

                case "--groupe":
                    i++;
                    groupe= Integer.parseInt(args[i]);
                    break;

                default:
                    System.out.println("Commande inconnue : " + args[i]);

            }
        }
        for (int i=1;i<53;i++){
            if (i<=9){
                edt.importer(dossier+"/0"+i+".txt");
            }else {
                edt.importer(dossier+"/"+i+".txt");
            }

        }
        Semaine semaine= edt.getSemaines()[Integer.parseInt(args[1])-1];
        if (groupe==0){
            edt.afficher(semaine);
        } else if (groupe>4 || groupe<0){
            throw new IllegalArgumentException("Groupe invalide : " + groupe);
        }else{
            edt.afficher(edt.getGroupes().get(groupe-1),semaine);
        }

        System.out.println("Affichage de l'emploi du temps...");
    }

    private static void lancerServeurWeb(String[] args) throws IOException {
        ServeurEdt.main(args);
        System.out.println("Lancement du serveur web pour l'emploi du temps...");
    }
}
