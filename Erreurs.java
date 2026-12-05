package service;

import jakarta.persistence.PersistenceException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import metier.MetierException;

import java.util.LinkedHashMap;
import java.util.Map;

/** Traduction des erreurs en réponses HTTP avec un corps JSON : {"statut": 404, "erreur": "..."} */
final class Erreurs {

    private Erreurs() {}

    static Response depuis(RuntimeException e) {
        if (e instanceof MetierException me) {
            switch (me.getType()) {
                case INTROUVABLE: return json(Response.Status.NOT_FOUND, me.getMessage());   // 404
                case CONFLIT:     return json(Response.Status.CONFLICT, me.getMessage());    // 409
                default:          return json(Response.Status.BAD_REQUEST, me.getMessage()); // 400
            }
        }
        if (e instanceof IllegalStateException) {
            return json(Response.Status.SERVICE_UNAVAILABLE, e.getMessage());                // 503
        }
        if (e instanceof PersistenceException && racineEst(e, java.sql.SQLIntegrityConstraintViolationException.class)) {
            // contrainte de la base violée (UNIQUE, CHECK, FOREIGN KEY) malgré les validations
            return json(Response.Status.CONFLICT, "Contrainte de la base de données violée : " + racine(e));
        }
        return json(Response.Status.INTERNAL_SERVER_ERROR, "Erreur interne : " + racine(e));      // 500
    }

    static Response json(Response.Status statut, String message) {
        Map<String, Object> corps = new LinkedHashMap<>();
        corps.put("statut", statut.getStatusCode());
        corps.put("erreur", message);
        return Response.status(statut).entity(corps).type(MediaType.APPLICATION_JSON).build();
    }

    private static boolean racineEst(Throwable t, Class<? extends Throwable> type) {
        for (; t != null; t = t.getCause()) if (type.isInstance(t)) return true;
        return false;
    }

    private static String racine(Throwable t) {
        while (t.getCause() != null) t = t.getCause();
        return t.getMessage();
    }
}
