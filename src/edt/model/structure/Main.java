package edt.model.structure;

import edt.model.participants.Groupe;

public class Main {
        public static void main(String[] args) {
            System.out.println("Salam Alaykoum !");
            try {
                // Créer un groupe fictif pour l'emploi du temps
                Groupe g1 = new Groupe("G1");

                // Créer l'emploi du temps avec ce groupe
                Edt edt = new Edt(g1);

                // Appeler la méthode importer en lui donnant le chemin du fichier
                edt.importer("doc/exemples-fichiers/config/planning/06.txt");

                System.out.println("✅ c carre ");
            } catch (Exception e) {
                System.out.println("❌ la vie c harrr !!!! " + e.getMessage());
            }
        }


        }


