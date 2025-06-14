package edt.server;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import edt.Edt;
import edt.model.planning.CM;
import edt.model.planning.Creneau;
import edt.model.planning.Seance;
import edt.model.planning.Semaine;
import edt.model.structure.EdtUtils;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class ServeurEdt {

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(2025), 0);

        server.createContext("/test", new TestHandler());
        server.createContext("/", new PageEDTHandler());

        server.setExecutor(null); // Thread par défaut
        server.start();

        System.out.println("Serveur HTTP lancé sur http://127.0.0.1:2025/");
    }

    // Répond "OK" si tout fonctionne
    static class TestHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            byte[] response = "OK".getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
            exchange.sendResponseHeaders(200, response.length);
            OutputStream os = exchange.getResponseBody();
            os.write(response);
            os.close();
        }
    }

    // Affiche l'emploi du temps
    static class PageEDTHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {

            URI uri = exchange.getRequestURI();
            Map<String, String> params = parseParams(uri.getRawQuery());
			EdtUtils emploisDuTemps = new EdtUtils();
			emploisDuTemps.generer("doc/exemples-fichiers/config/ressources.txt");
            String semaine = params.getOrDefault("semaine", "1");
            String groupe = params.getOrDefault("groupe", "G1");
            String ressource = params.getOrDefault("ressource", "");

            String html = generateHTML(semaine, groupe, ressource, emploisDuTemps);

            byte[] response = html.getBytes("UTF-8");
            exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
            exchange.sendResponseHeaders(200, response.length);
            OutputStream os = exchange.getResponseBody();
            os.write(response);
            os.close();
        }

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


        private String generateHTML(String semaineStr, String groupe, String ressource, EdtUtils emploisDuTemps) {
            Integer semaineTemp;
            try {
                semaineTemp = Integer.parseInt(semaineStr);
            } catch (NumberFormatException e) {
				semaineTemp = 1;
            }
			Semaine semaine=emploisDuTemps.getSemaines()[(semaineTemp-1)];

            int semainePrecedente = Math.max(1, (semaine.getNumero()+1) -1 );
            int semaineSuivante = Math.min(52, (semaine.getNumero()+1) + 1);

            String navigation = "<div class='navigation'>";
            if ((semaine.getNumero()+1) > 1) {
                navigation += "<a href='?semaine=" + semainePrecedente +
                        "&groupe=" + groupe +
                        "&ressource=" + ressource +
                        "'>&larr; Semaine " + semainePrecedente + "</a>";
            }
            if ((semaine.getNumero()+1) < 52) {
                navigation += "<a href='?semaine=" + semaineSuivante +
                        "&groupe=" + groupe +
                        "&ressource=" + ressource +
                        "'>Semaine " + semaineSuivante + " &rarr;</a>";
            }
            navigation += "</div>";
			List<Object> listeDeSeance = new ArrayList<>();
			for (int i=0;i<5;i++){
				if (semaine.getJours().get(i).getCreneauxCM().isEmpty()){
					listeDeSeance.add(null);
				}else {
					for (Creneau cm:semaine.getJours().get(i).getCreneauxCM()){
						listeDeSeance.add(cm.getSeances().get(0));
					}
				}
				if (semaine.getJours().get(i).getCreneauxTD().isEmpty()){
					listeDeSeance.add(null);
				}else {
					for (Creneau td:semaine.getJours().get(i).getCreneauxTD()){
						listeDeSeance.add(td.getSeances().get(Integer.parseInt(groupe)));
					}
				}

			}


            return """
		    <!DOCTYPE html>
		    <html lang="fr">
		      <head>
		        <meta charset="UTF-8" />
		        <meta name="viewport" content="width=device-width, initial-scale=1.0" />
		        <title>EDT Semaine """ + (semaine.getNumero()+1) + " - " + groupe + "</title>" + """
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
		          }
		          th, td {
		            border: 1px solid #ccc;
		            padding: 20px;
		            text-align: center;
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
		        <h2>Semaine\s""" + (semaine.getNumero()+1) + " - Groupe " + groupe + "</h2>" +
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
                          <td data-label="Lundi"><button>"""+ listeDeSeance.get(0).toString()+
					"""
                          </button></td>
                          <td data-label="Mardi"><button>"""+semaine.getNumero()+"""
                          </button></td>
                          <td data-label="Mercredi"><button>"""+semaine.getNumero()+"""
                          </button></td>
                          <td data-label="Jeudi"><button>"""+semaine.getNumero()+"""
                          </button></td>
                          <td data-label="Vendredi"><button>"""+semaine.getNumero()+"""
                          </button></td>
                        </tr>
                        <tr>
                          <td class="horaire" data-label="Horaire">09:00 - 10:00</td>
                          <td data-label="Lundi"><button>"""+semaine.getNumero()+"""
                          </button></td>
                          <td data-label="Mardi"><button>"""+semaine.getNumero()+"""
                          </button></td>
                          <td data-label="Mercredi"><button>"""+semaine.getNumero()+"""
                          </button></td>
                          <td data-label="Jeudi"><button>"""+semaine.getNumero()+"""
                          </button></td>
                          <td data-label="Vendredi"><button>"""+semaine.getNumero()+"""
                          </button></td>
                        </tr>
                        <tr>
                          <td class="horaire" data-label="Horaire">10:15 - 12:15</td>
                          <td data-label="Lundi"><button>"""+semaine.getNumero()+"""
                          </button></td>
                          <td data-label="Mardi"><button>"""+semaine.getNumero()+"""
                          </button></td>
                          <td data-label="Mercredi"><button>"""+semaine.getNumero()+"""
                          </button></td>
                          <td data-label="Jeudi"><button>"""+semaine.getNumero()+"""
                          </button></td>
                          <td data-label="Vendredi"><button>"""+semaine.getNumero()+"""
                          </button></td>
                        </tr>
                        <tr>
                          <td class="horaire" data-label="Horaire">13:30 - 15:30</td>
                          <td data-label="Lundi"><button>"""+semaine.getNumero()+"""
                          </button></td>
                          <td data-label="Mardi"><button>"""+semaine.getNumero()+"""
                          </button></td>
                          <td data-label="Mercredi"><button>"""+semaine.getNumero()+"""
                          </button></td>
                          <td data-label="Jeudi"><button>"""+semaine.getNumero()+"""
                          </button></td>
                          <td data-label="Vendredi"><button>"""+semaine.getNumero()+"""
                          </button></td>
                        </tr>
                        <tr>
                          <td class="horaire" data-label="Horaire">15:45 - 17:45</td>
                          <td data-label="Lundi"><button>"""+semaine.getNumero()+"""
                          </button></td>
                          <td data-label="Mardi"><button>"""+semaine.getNumero()+"""
                          </button></td>
                          <td data-label="Mercredi"><button>"""+semaine.getNumero()+"""
                          </button></td>
                          <td data-label="Jeudi"><button>"""+semaine.getNumero()+"""
                          </button></td>
                          <td data-label="Vendredi"><button>"""+semaine.getNumero()+"""
                          </button></td>
                        </tr>
                      </tbody>
                    </table>
                  </body>
                </html>
                """;
        }
    }
}