package edt.server;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import edt.Edt;
import edt.model.participants.Groupe;
import edt.model.participants.Ressource;
import edt.model.planning.*;
import edt.model.structure.EdtUtils;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
/**
 * Serveur HTTP pour l'affichage interactif des emplois du temps.
 * Cette classe lance un serveur web permettant de visualiser les emplois du temps
 * dans un navigateur avec des fonctionnalités de navigation et de filtrage.
 *
 * Le serveur propose :
 * <ul>
 *     <li>Affichage des planning par semaine</li>
 *     <li>Filtrage par groupe, enseignant ou ressource</li>
 *     <li>Navigation entre les semaines</li>
 *     <li>Interface web responsive</li>
 * </ul>
 *
 * @author [Nom de l'auteur]
 * @version 1.0
 * @since 1.0
 */
public class ServeurEdt {
	/**
	 * Point d'entrée principal du serveur HTTP.
	 * Parse les arguments de ligne de commande pour configurer le serveur
	 * et démarre le serveur HTTP sur le port spécifié.
	 *
	 * Arguments acceptés :
	 * <ul>
	 *     <li>--cfg : dossier contenant les fichiers d'emploi du temps</li>
	 *     <li>--semaine : numéro de semaine par défaut à afficher</li>
	 *     <li>--groupe : groupe par défaut à afficher</li>
	 *     <li>--enseignant : enseignant par défaut à filtrer</li>
	 *     <li>--ressource : ressource par défaut à filtrer</li>
	 *     <li>--port : port d'écoute du serveur (défaut : 2025)</li>
	 * </ul>
	 *
	 * @param args arguments de ligne de commande
	 * @throws IOException si une erreur survient lors du démarrage du serveur
	 */
    public static void main(String[] args) throws IOException {
		String dossier="doc/mon_edt";
		String groupeParam="";
		String semaineParam="1";
		String enseignantParam="";
		String ressourceParam="";
		int port=2025;
		for (int i=1;i<args.length;i++){
			switch (args[i]){
				case "--cfg":
					i++;
					dossier=args[i];
					break;

				case "--semaine":
					i++;
					semaineParam=args[i];
					break;

				case "--groupe":
					i++;
					groupeParam=args[i];
					break;
				case "--enseignant":
					i++;
					enseignantParam=args[i];
					break;

				case "--ressource":
					i++;
					ressourceParam=args[i];
					break;

				case "--port":
					i++;
					port= Integer.parseInt(args[i]);
					break;
				default:
					System.out.println("Commande inconnue : " + args[i]);

			}
		}


        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/test", new TestHandler());
        server.createContext("/", new PageEDTHandler(dossier, groupeParam, semaineParam, enseignantParam, ressourceParam));

        server.setExecutor(null); // Thread par défaut
        server.start();

        System.out.println("Serveur HTTP lancé sur http://127.0.0.1:"+port+"/");
    }

	/**
	 * Gestionnaire HTTP simple pour les tests de connectivité.
	 * Répond "OK" à toute requête GET sur le endpoint /test.
	 * Utile pour vérifier que le serveur fonctionne correctement.
	 */

    static class TestHandler implements HttpHandler {
		/**
		 * Traite une requête HTTP de test.
		 *
		 * @param exchange l'objet HttpExchange contenant la requête et permettant la réponse
		 * @throws IOException si une erreur d'entrée/sortie survient
		 */
        public void handle(HttpExchange exchange) throws IOException {
            byte[] response = "OK".getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
            exchange.sendResponseHeaders(200, response.length);
            OutputStream os = exchange.getResponseBody();
            os.write(response);
            os.close();
        }
    }

	/**
	 * Gestionnaire principal pour l'affichage des emplois du temps.
	 * Cette classe traite les requêtes HTTP pour afficher les planning
	 * avec possibilité de filtrage et navigation.
	 */

    static class PageEDTHandler implements HttpHandler {
		private final String dossier;
		private final String groupeParam;
		private final String semaineParam;
		private final String enseignantParam;
		private final String ressourceParam;


		/**
		 * Constructeur du gestionnaire de pages EDT.
		 *
		 * @param dossier dossier contenant les fichiers d'emploi du temps
		 * @param groupeParam groupe par défaut à afficher
		 * @param semaineParam semaine par défaut à afficher
		 * @param enseignantParam enseignant par défaut pour le filtrage
		 * @param ressourceParam ressource par défaut pour le filtrage
		 */


		public PageEDTHandler (String dossier, String groupeParam, String semaineParam, String enseignantParam, String ressourceParam){
			this.dossier=dossier;
			this.groupeParam=groupeParam;
			this.semaineParam=semaineParam;
			this.enseignantParam=enseignantParam;
			this.ressourceParam=ressourceParam;
		}
		/**
		 * Traite une requête HTTP pour afficher l'emploi du temps.
		 * Parse les paramètres de requête, charge les données d'emploi du temps
		 * et génère une page HTML responsive.
		 *
		 * Paramètres de requête acceptés :
		 * <ul>
		 *     <li>semaine : numéro de semaine à afficher (1-52)</li>
		 *     <li>groupe : nom du groupe à afficher</li>
		 *     <li>enseignant : nom-prénom de l'enseignant à filtrer</li>
		 *     <li>ressource : code de la ressource à filtrer</li>
		 * </ul>
		 *
		 * @param exchange l'objet HttpExchange contenant la requête et permettant la réponse
		 * @throws IOException si une erreur survient lors du traitement de la requête
		 */

        public void handle(HttpExchange exchange) throws IOException {

            URI uri = exchange.getRequestURI();
            Map<String, String> params = parseParams(uri.getRawQuery());
			EdtUtils emploisDuTemps = new EdtUtils();
			for (int i=1;i<53;i++){
				if (i<=9){
					emploisDuTemps.importer(dossier+"/0"+i+".txt");
				}else {
					emploisDuTemps.importer(dossier+"/"+i+".txt");
				}

			}
            String semaine = params.getOrDefault("semaine", semaineParam);
            String groupe = params.getOrDefault("groupe", groupeParam);
            String ressource = params.getOrDefault("ressource", ressourceParam);
			String enseignant = params.getOrDefault("enseignant", enseignantParam);

            String html = generateHTML(semaine, groupe, ressource, enseignant,emploisDuTemps);

            byte[] response = html.getBytes("UTF-8");
            exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
            exchange.sendResponseHeaders(200, response.length);
            OutputStream os = exchange.getResponseBody();
            os.write(response);
            os.close();
        }

		/**
		 * Parse les paramètres de requête URL en map clé-valeur.
		 * Décode automatiquement les caractères URL-encodés.
		 *
		 * @param query chaîne de requête URL (partie après le ?)
		 * @return une Map contenant les paramètres parsés
		 * @throws UnsupportedEncodingException si l'encodage URL est invalide
		 */


        private Map<String, String> parseParams(String query) throws UnsupportedEncodingException {
            Map<String, String> map = new HashMap<>();
            if (query == null) return map;

            for (String pair : query.split("&")) {
                String[] parts = pair.split("=", 2);
                if (parts.length == 2) {
                    String key = URLDecoder.decode(parts[0], "UTF-8");
                    String value = URLDecoder.decode(parts[1], "UTF-8");
                    map.put(key, value);
                }
            }
            return map;
        }

		/**
		 * Génère le code HTML complet pour afficher l'emploi du temps.
		 * Crée une page web responsive avec :
		 * <ul>
		 *     <li>Tableau des créneaux horaires</li>
		 *     <li>Navigation entre semaines</li>
		 *     <li>Liens de filtrage par ressource et enseignant</li>
		 *     <li>Style CSS adaptatif pour mobile</li>
		 * </ul>
		 *
		 * @param semaineStr numéro de semaine à afficher (format string)
		 * @param groupe nom du groupe à afficher
		 * @param ressource code de la ressource à filtrer
		 * @param enseignant nom-prénom de l'enseignant à filtrer
		 * @param emploisDuTemps instance EdtUtils contenant les données
		 * @return code HTML complet de la page
		 */

        private String generateHTML(String semaineStr, String groupe, String ressource, String enseignant, EdtUtils emploisDuTemps) {
            Integer semaineTemp;
            try {
                semaineTemp = Integer.parseInt(semaineStr);
            } catch (NumberFormatException e) {
				semaineTemp = 1;
            }
			Semaine semaine=emploisDuTemps.getSemaines()[(semaineTemp-1)];

            int semainePrecedente = Math.max(1, semaine.getNumero() -1 );
            int semaineSuivante = Math.min(52, semaine.getNumero() + 1);

            String navigation = "<div class='navigation'>";
            if (semaine.getNumero()> 1) {
                navigation += "<a href='?semaine=" + semainePrecedente +
                        "&groupe=" + groupe +
                        "&ressource=" + ressource +
						"&enseignant=" + enseignant +
                        "'>&larr; Semaine " + semainePrecedente + "</a>";
            }
            if (semaine.getNumero() < 52) {
                navigation += "<a href='?semaine=" + semaineSuivante +
                        "&groupe=" + groupe +
                        "&ressource=" + ressource +
						"&enseignant=" + enseignant +
                        "'>Semaine " + semaineSuivante + " &rarr;</a>";
            }
            navigation += "</div>";

			List<String> listeDeCM = new ArrayList<>();
			List<String> listeDeTD = new ArrayList<>();
			Groupe groupeActuel= new Groupe(groupe);



			for (int i=0;i<5;i++){


				for (Creneau<CM> cm:semaine.getJours().get(i).getCreneauxCM()){
					if (!cm.getSeances().isEmpty()){
						if (ressource.equals("")){
							if (enseignant.equals("")){
								listeDeCM.add("<a  href='?semaine="+semaine.getNumero()+"&groupe="+groupe+"&ressource="+cm.getSeances().get(0).getRessource().getNom()+"&enseignant="+enseignant+"'><button><B>"+cm.getSeances().get(0).getRessource().getNom()+"</B></button></a><a  href='?semaine="+semaine.getNumero()+"&groupe="+groupe+"&ressource="+ressource+"&enseignant="+cm.getSeances().get(0).getEnseignant().getNom()+"-"+cm.getSeances().get(0).getEnseignant().getPrenom()+"'><button>"+cm.getSeances().get(0).getEnseignant().getPrenom()+" "+cm.getSeances().get(0).getEnseignant().getNom()+"</button>");

							}else {
								if ((cm.getSeances().get(0).getEnseignant().getNom()+"-"+cm.getSeances().get(0).getEnseignant().getPrenom()).equals(enseignant)){
									listeDeCM.add("<a  href='?semaine="+semaine.getNumero()+"&groupe="+groupe+"&ressource="+cm.getSeances().get(0).getRessource().getNom()+"&enseignant="+enseignant+"'><button><B>"+cm.getSeances().get(0).getRessource().getNom()+"</B></button><a  href='?semaine="+semaine.getNumero()+"&groupe="+groupe+"&ressource="+ressource+"&enseignant="+cm.getSeances().get(0).getEnseignant().getNom()+"-"+cm.getSeances().get(0).getEnseignant().getPrenom()+"'><button>"+cm.getSeances().get(0).getEnseignant().getPrenom()+" "+cm.getSeances().get(0).getEnseignant().getNom()+"</button>");
								}else {
									listeDeCM.add("");
								}
							}

						}else {
							if (cm.getSeances().get(0).getRessource().getNom().equals(ressource)){
								if (enseignant.equals("")){
									listeDeCM.add("<a  href='?semaine="+semaine.getNumero()+"&groupe="+groupe+"&ressource="+cm.getSeances().get(0).getRessource().getNom()+"&enseignant="+enseignant+"'><button><B>"+cm.getSeances().get(0).getRessource().getNom()+"</B></button><a  href='?semaine="+semaine.getNumero()+"&groupe="+groupe+"&ressource="+ressource+"&enseignant="+cm.getSeances().get(0).getEnseignant().getNom()+"-"+cm.getSeances().get(0).getEnseignant().getPrenom()+"'><button>"+cm.getSeances().get(0).getEnseignant().getPrenom()+" "+cm.getSeances().get(0).getEnseignant().getNom()+"</button>");

								}else {
									if ((cm.getSeances().get(0).getEnseignant().getNom()+"-"+cm.getSeances().get(0).getEnseignant().getPrenom()).equals(enseignant)){
										listeDeCM.add("<a  href='?semaine="+semaine.getNumero()+"&groupe="+groupe+"&ressource="+cm.getSeances().get(0).getRessource().getNom()+"&enseignant="+enseignant+"'><button><B>"+cm.getSeances().get(0).getRessource().getNom()+"</B></button><a  href='?semaine="+semaine.getNumero()+"&groupe="+groupe+"&ressource="+ressource+"&enseignant="+cm.getSeances().get(0).getEnseignant().getNom()+"-"+cm.getSeances().get(0).getEnseignant().getPrenom()+"'><button>"+cm.getSeances().get(0).getEnseignant().getPrenom()+" "+cm.getSeances().get(0).getEnseignant().getNom()+"</button>");
									}else {
										listeDeCM.add("");
									}
								}
							}else {
								listeDeCM.add("");
							}
						}

					}else {
						listeDeCM.add("");
					}
				}

				for (Creneau<TD> td:semaine.getJours().get(i).getCreneauxTD()){
					if (!td.getSeances().isEmpty() ){
						if (groupeActuel.getNom().equals("")){
							String TDAllGroupes = "";
							if (ressource.equals("")){
								if (enseignant.equals("")){
									for (TD s1 : td.getSeances()) {
										TDAllGroupes+=("<a  href='?semaine="+semaine.getNumero()+"&groupe="+groupe+"&ressource="+s1.getRessource().getNom()+"&enseignant="+enseignant+"'><button><B>"+s1.getRessource().getNom()+" "+s1.getGroupe().getNom()+"</B></button><a  href='?semaine="+semaine.getNumero()+"&groupe="+groupe+"&ressource="+ressource+"&enseignant="+s1.getEnseignant().getNom()+"-"+s1.getEnseignant().getPrenom()+"'><button>"+s1.getEnseignant().getPrenom()+" "+s1.getEnseignant().getNom()+"</button><BR><BR>");
									}
									listeDeTD.add(TDAllGroupes);
								}else {
									for (TD s1 : td.getSeances()) {
										if ((s1.getEnseignant().getNom()+"-"+s1.getEnseignant().getPrenom()).equals(enseignant)){
											TDAllGroupes+=("<a  href='?semaine="+semaine.getNumero()+"&groupe="+groupe+"&ressource="+s1.getRessource().getNom()+"&enseignant="+enseignant+"'><button><B>"+s1.getRessource().getNom()+" "+s1.getGroupe().getNom()+"</B></button><a  href='?semaine="+semaine.getNumero()+"&groupe="+groupe+"&ressource="+ressource+"&enseignant="+s1.getEnseignant().getNom()+"-"+s1.getEnseignant().getPrenom()+"'><button>"+s1.getEnseignant().getPrenom()+" "+s1.getEnseignant().getNom()+"</button><BR><BR>");
										}
									}
									listeDeTD.add(TDAllGroupes);
								}
							}else{
								if (enseignant.equals("")){
									for (TD s1 : td.getSeances()) {
										if (s1.getRessource().getNom().equals(ressource)){
											TDAllGroupes+=("<a  href='?semaine="+semaine.getNumero()+"&groupe="+groupe+"&ressource="+s1.getRessource().getNom()+"&enseignant="+enseignant+"'><button><B>"+s1.getRessource().getNom()+" "+s1.getGroupe().getNom()+"</B></button><a  href='?semaine="+semaine.getNumero()+"&groupe="+groupe+"&ressource="+ressource+"&enseignant="+s1.getEnseignant().getNom()+"-"+s1.getEnseignant().getPrenom()+"'><button>"+s1.getEnseignant().getPrenom()+" "+s1.getEnseignant().getNom()+"</button><BR><BR>");
										}
									}
									listeDeTD.add(TDAllGroupes);
								}else {
									for (TD s1 : td.getSeances()) {
										if ((s1.getEnseignant().getNom()+"-"+s1.getEnseignant().getPrenom()).equals(enseignant)){
											TDAllGroupes+=("<a  href='?semaine="+semaine.getNumero()+"&groupe="+groupe+"&ressource="+s1.getRessource().getNom()+"&enseignant="+enseignant+"'><button><B>"+s1.getRessource().getNom()+" "+s1.getGroupe().getNom()+"</B></button><a  href='?semaine="+semaine.getNumero()+"&groupe="+groupe+"&ressource="+ressource+"&enseignant="+s1.getEnseignant().getNom()+"-"+s1.getEnseignant().getPrenom()+"'><button>"+s1.getEnseignant().getPrenom()+" "+s1.getEnseignant().getNom()+"</button><BR><BR>");
										}
									}
									listeDeTD.add(TDAllGroupes);
								}
								listeDeTD.add(TDAllGroupes);
							}


						}else {
							if (ressource.equals("")){
								listeDeTD.add("");
								if (enseignant.equals("")){
									for (TD s1 : td.getSeances()) {
										if (s1.getGroupe().equals(groupeActuel)) {
											listeDeTD.set(listeDeTD.size() - 1, "<a  href='?semaine="+semaine.getNumero()+"&groupe="+groupe+"&ressource="+s1.getRessource().getNom()+"&enseignant="+enseignant+"'><button><B>" + s1.getRessource().getNom() + "</B></button><a  href='?semaine="+semaine.getNumero()+"&groupe="+groupe+"&ressource="+ressource+"&enseignant="+s1.getEnseignant().getNom()+"-"+s1.getEnseignant().getPrenom()+"'><button>" + s1.getEnseignant().getPrenom() + " " + s1.getEnseignant().getNom() + "</button>");
										}
									}
								}else {
									for (TD s1 : td.getSeances()) {
										if (s1.getGroupe().equals(groupeActuel)) {
											if ((s1.getEnseignant().getNom()+"-"+s1.getEnseignant().getPrenom()).equals(enseignant)){
												listeDeTD.set(listeDeTD.size() - 1, "<a  href='?semaine="+semaine.getNumero()+"&groupe="+groupe+"&ressource="+s1.getRessource().getNom()+"&enseignant="+enseignant+"'><button><B>" + s1.getRessource().getNom() + "</B></button><a  href='?semaine="+semaine.getNumero()+"&groupe="+groupe+"&ressource="+ressource+"&enseignant="+s1.getEnseignant().getNom()+"-"+s1.getEnseignant().getPrenom()+"'><button>" + s1.getEnseignant().getPrenom() + " " + s1.getEnseignant().getNom() + "</button>");
											}
										}
									}
								}

							}else{
								listeDeTD.add("");

								for (TD s1 : td.getSeances()) {
									if (s1.getGroupe().equals(groupeActuel) && s1.getRessource().getNom().equals(ressource)) {
										if ((s1.getEnseignant().getNom()+"-"+s1.getEnseignant().getPrenom()).equals(enseignant)){
											listeDeTD.set(listeDeTD.size() - 1, "<a  href='?semaine="+semaine.getNumero()+"&groupe="+groupe+"&ressource="+s1.getRessource().getNom()+"&enseignant="+enseignant+"'><button><B>" + s1.getRessource().getNom() + "</B></button><a  href='?semaine="+semaine.getNumero()+"&groupe="+groupe+"&ressource="+ressource+"&enseignant="+s1.getEnseignant().getNom()+"-"+s1.getEnseignant().getPrenom()+"'><button>" + s1.getEnseignant().getPrenom() + " " + s1.getEnseignant().getNom() + "</button>");
										}
									}
								}
							}

						}
					}else {
						listeDeTD.add("");
					}

				}



			}





            return """
		    <!DOCTYPE html>
		    <html lang="fr">
		      <head>
		        <meta charset="UTF-8" />
		        <meta name="viewport" content="width=device-width, initial-scale=1.0" />
		        <title>EDT Semaine """ + semaine.getNumero() + " - " + groupe + "</title>" + """
		        <style>
		          body {
		            font-family: sans-serif;
		            padding: 20px;
		            margin: 0;
		            background: #fefefe;
		          }
		          h1, h2, h3 {
		            color: #333;
		          }
		          .navigation {
		            margin-bottom: 20px;
		          }
		          .navigation a {
		            text-decoration: none;
		            padding: 8px 12px;
		            background-color: #ddd;
		            color: #000;
		            border-radius: 5px;
		            margin: 0 5px;
		          }
		          table.table {
		            border-collapse: collapse;
		            width: 100%;
		            margin-top: 20px;
		            font-family: Arial, sans-serif;
					font-size: 16px;
					border-collapse: separate;
					border-spacing: 0;
					border-radius: 30px;
					<--!background-color:#DEF3FA>
					
					
		          }
		          th, td {
		            border: 1px solid #ccc;
		            padding: 20px;
		            text-align: center;
		            border-radius : 10;
		          }
		          th {
		            background-color: #eaeaea;
		          }
		          .horaire {
		            background-color: #f5f5f5;
		            font-weight: bold;
		          }
	
		          /* Responsive design */
		          @media (max-width: 700px) {
		            .table thead {
		              display: none;
		            }
		            .table tr {
		              display: block;
		              margin-bottom: 40px;
		              border-bottom: 2px solid #ccc;
		            }
		            .table td {
		              display: block;
		              text-align: right;
		              padding-left: 50%;
		              position: relative;
		            }
		            .table td::before {
		              content: attr(data-label);
		              position: absolute;
		              left: 10px;
		              top: 10px;
		              font-weight: bold;
		              text-align: left;
		            }
		          }
		        </style>
		      </head>
		      <body>
		        <h1>Emploi du temps</h1>
		        <h2>Semaine\s""" + (semaine.getNumero()) +
					(groupe.isEmpty() ? "" :  "- Groupe " + groupe )+"</h2>"+
					(ressource.isEmpty() ? "" : "<h3>Ressource : " + ressource + "</h3>") +
                    navigation +
					"""
                    <table class="table">
                      <thead>
                        <tr>
                          <th>Horaire</th>
                          <th>Lundi</th>
                          <th>Mardi</th>
                          <th>Mercredi</th>
                          <th>Jeudi</th>
                          <th>Vendredi</th>
                        </tr>
                      </thead>
                      <tbody>
                        <tr>
                          <td class="horaire" data-label="Horaire">08:00 - 09:00</td>
                          <td data-label="Lundi">"""+ listeDeCM.get(0)+
					"""
                          </td>
                          <td data-label="Mardi">"""+listeDeCM.get(2)+"""
                          </td>
                          <td data-label="Mercredi">"""+listeDeCM.get(4)+"""
                          </td>
                          <td data-label="Jeudi">"""+listeDeCM.get(6)+"""
                          </td>
                          <td data-label="Vendredi">"""+listeDeCM.get(8)+"""
                          </td>
                        </tr>
                        <tr>
                          <td class="horaire" data-label="Horaire">09:00 - 10:00</td>
                          <td data-label="Lundi">"""+listeDeCM.get(1)+"""
                          </td>
                          <td data-label="Mardi">"""+listeDeCM.get(3)+"""
                          </td>
                          <td data-label="Mercredi">"""+listeDeCM.get(5)+"""
                          </td>
                          <td data-label="Jeudi">"""+listeDeCM.get(7)+"""
                          </td>
                          <td data-label="Vendredi">"""+listeDeCM.get(9)+"""
                          </td>
                        </tr>
                        <tr>
                          <td class="horaire" data-label="Horaire">10:15 - 12:15</td>
                          <td data-label="Lundi">"""+listeDeTD.get(0)+"""
                          </td>
                          <td data-label="Mardi">"""+listeDeTD.get(3)+"""
                          </td>
                          <td data-label="Mercredi">"""+listeDeTD.get(6)+"""
                          </td>
                          <td data-label="Jeudi">"""+listeDeTD.get(9)+"""
                          </td>
                          <td data-label="Vendredi">"""+listeDeTD.get(12)+"""
                          </td>
                        </tr>
                        <tr>
                          <td class="horaire" data-label="Horaire">13:30 - 15:30</td>
                          <td data-label="Lundi">"""+listeDeTD.get(1)+"""
                          </td>
                          <td data-label="Mardi">"""+listeDeTD.get(4)+"""
                          </td>
                          <td data-label="Mercredi">"""+listeDeTD.get(7)+"""
                          </td>
                          <td data-label="Jeudi">"""+listeDeTD.get(10)+"""
                          </td>
                          <td data-label="Vendredi">"""+listeDeTD.get(13)+"""
                          </td>
                        </tr>
                        <tr>
                          <td class="horaire" data-label="Horaire">15:45 - 17:45</td>
                          <td data-label="Lundi">"""+listeDeTD.get(2)+"""
                          </td>
                          <td data-label="Mardi">"""+listeDeTD.get(5)+"""
                          </td>
                          <td data-label="Mercredi">"""+listeDeTD.get(8)+"""
                          </td>
                          <td data-label="Jeudi">"""+listeDeTD.get(11)+"""
                          </td>
                          <td data-label="Vendredi">"""+listeDeTD.get(14)+"""
                          </td>
                        </tr>
                      </tbody>
                    </table>
                  </body>
                </html>
                """;
        }
    }
}