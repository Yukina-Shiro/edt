package edt;

public class Edt {

    public static void main(String[] args) {
        if (args.length < 1) {
            afficherAide();
            return;
        }

        String commande = args[0];

        switch (commande) {
            case "creer":
                creerEmploiDuTemps();
                break;

            case "verifier":
                verifierEmploiDuTemps();
                break;

            case "voir":
                voirEmploiDuTemps();
                break;

            case "web":
                lancerServeurWeb();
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

    private static void creerEmploiDuTemps() {
        // TODO : à implémenter
        System.out.println("Création d'un nouvel emploi du temps...");
    }

    private static void verifierEmploiDuTemps() {
        // TODO : à implémenter
        System.out.println("Vérification d'un emploi du temps existant...");
    }

    private static void voirEmploiDuTemps() {
        // TODO : à implémenter
        System.out.println("Affichage de l'emploi du temps...");
    }

    private static void lancerServeurWeb() {
        // TODO : à implémenter
        System.out.println("Lancement du serveur web pour l'emploi du temps...");
    }
}
