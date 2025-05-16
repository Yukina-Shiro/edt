package serveur;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;

public class ServeurEDT {
    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(2025), 0);

        server.createContext("/test", new TestHandler());
        server.createContext("/", new PageEDTHandler());

        server.setExecutor(null); // utilise le thread par défaut
        server.start();
        System.out.println("Serveur lancé sur http://127.0.0.1:2025");
    }

    // /test → affiche juste "OK"
    static class TestHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            String response = "OK";
            exchange.sendResponseHeaders(200, response.length());
            OutputStream os = exchange.getResponseBody();
            os.write(response.getBytes());
            os.close();
        }
    }

    // / → page principale de l'emploi du temps
    static class PageEDTHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            String response = "<html><head><title>Emploi du temps</title></head>" +
                    "<body><h1>Bienvenue sur l'affichage EDT</h1>" +
                    "<p>Page en construction…</p></body></html>";
            exchange.sendResponseHeaders(200, response.getBytes().length);
            OutputStream os = exchange.getResponseBody();
            os.write(response.getBytes());
            os.close();
        }
    }
}
