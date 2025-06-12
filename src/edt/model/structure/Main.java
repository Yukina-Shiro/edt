package edt.model.structure;

public class Main {
        public static void main(String[] args) {
            try {

                EdtUtils edt = new EdtUtils();
                
                edt.importer("doc/exemples-fichiers/config/planning/06.txt");

                System.out.println("Le fichier a bien été importé");
            } catch (Exception e) {
                System.out.println("Erreur lors de l'importation du fichier : " + e.getMessage());
            }
        }


        }


