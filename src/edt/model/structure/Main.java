package edt.model.structure;

import edt.model.participants.Groupe;

public class Main {
        public static void main(String[] args) {
            try {

                Edt edt = new Edt();
                
                edt.importer("doc/exemples-fichiers/config/planning/06.txt");

                System.out.println("Le fichier a bien été importé");
            } catch (Exception e) {
                System.out.println("Erreur lors de l'importation du fichier : " + e.getMessage());
            }
        }


        }


