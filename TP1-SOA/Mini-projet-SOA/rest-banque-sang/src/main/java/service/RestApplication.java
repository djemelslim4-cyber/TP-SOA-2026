package service;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

/** Active JAX-RS : toutes les ressources sont accessibles sous /sanglink-rest/api/... */
@ApplicationPath("/api")
public class RestApplication extends Application {
    // L'annotation suffit pour activer JAX-RS (remplace la déclaration de la servlet Jersey dans web.xml)
}
