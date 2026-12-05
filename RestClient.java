package client;

import client.dto.Donneur;
import client.dto.Poche;
import client.dto.StockGroupe;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.Map;

/**
 * Client du service REST (API cliente JAX-RS / Jersey).
 * Chaque méthode envoie une requête HTTP (GET, POST, PUT, DELETE) et convertit le JSON en objets Java.
 * Les codes d'erreur HTTP (4xx / 5xx) sont transformés en ServiceException avec le message du serveur.
 */
public class RestClient {

    public static final String URL_BASE = "http://localhost:8080/sanglink-rest/api";

    private final Client client = ClientBuilder.newClient();
    private final WebTarget api = client.target(URL_BASE);

    // ------------------------------------------------------------- donneurs
    public List<Donneur> listerDonneurs(String groupe) {
        WebTarget t = api.path("donneurs");
        if (groupe != null && !groupe.isBlank()) t = t.queryParam("groupe", groupe);
        return lire(t, "GET", null, new GenericType<List<Donneur>>() {});
    }

    public Donneur trouverDonneur(long id) {
        return lire(api.path("donneurs").path(String.valueOf(id)), "GET", null, new GenericType<Donneur>() {});
    }

    public List<Poche> pochesDuDonneur(long id) {
        return lire(api.path("donneurs").path(id + "/poches"), "GET", null, new GenericType<List<Poche>>() {});
    }

    public Donneur creerDonneur(Donneur d) {
        return lire(api.path("donneurs"), "POST", d, new GenericType<Donneur>() {});
    }

    public Donneur modifierDonneur(long id, Donneur d) {
        return lire(api.path("donneurs").path(String.valueOf(id)), "PUT", d, new GenericType<Donneur>() {});
    }

    public void supprimerDonneur(long id) {
        lire(api.path("donneurs").path(String.valueOf(id)), "DELETE", null, null);
    }

    // --------------------------------------------------------------- poches
    public List<Poche> listerPoches(String groupe, String statut, String type) {
        WebTarget t = api.path("poches");
        if (groupe != null && !groupe.isBlank()) t = t.queryParam("groupe", groupe);
        if (statut != null && !statut.isBlank()) t = t.queryParam("statut", statut);
        if (type != null && !type.isBlank()) t = t.queryParam("type", type);
        return lire(t, "GET", null, new GenericType<List<Poche>>() {});
    }

    public Poche creerPoche(Poche p) {
        return lire(api.path("poches"), "POST", p, new GenericType<Poche>() {});
    }

    public Poche modifierPoche(long id, Poche p) {
        return lire(api.path("poches").path(String.valueOf(id)), "PUT", p, new GenericType<Poche>() {});
    }

    public void supprimerPoche(long id) {
        lire(api.path("poches").path(String.valueOf(id)), "DELETE", null, null);
    }

    public List<StockGroupe> stock() {
        return lire(api.path("poches").path("stock"), "GET", null, new GenericType<List<StockGroupe>>() {});
    }

    // ------------------------------------------------------------- générique
    private <T> T lire(WebTarget cible, String methode, Object corps, GenericType<T> type) {
        Response r;
        try {
            var requete = cible.request(MediaType.APPLICATION_JSON);
            switch (methode) {
                case "POST":   r = requete.post(Entity.json(corps)); break;
                case "PUT":    r = requete.put(Entity.json(corps)); break;
                case "DELETE": r = requete.delete(); break;
                default:       r = requete.get();
            }
        } catch (ProcessingException e) {
            throw new ServiceException("Service REST injoignable (" + URL_BASE + ").\n"
                    + "Vérifiez que Tomcat est démarré et que sanglink-rest.war est déployé.");
        }
        try {
            int statut = r.getStatus();
            if (statut >= 400) {
                String message;
                try {
                    Map<String, Object> erreur = r.readEntity(new GenericType<Map<String, Object>>() {});
                    message = String.valueOf(erreur.get("erreur"));
                } catch (RuntimeException e) {
                    message = r.getStatusInfo().getReasonPhrase();
                }
                throw new ServiceException("HTTP " + statut + " — " + message);
            }
            SangLinkApp.statut(methode + " " + cible.getUri().getPath() + " → HTTP " + statut);
            return (type == null || statut == 204) ? null : r.readEntity(type);
        } finally {
            r.close();
        }
    }
}
