package client;

/** Erreur renvoyée par un service distant (code HTTP d'erreur REST ou SOAP Fault), affichée à l'utilisateur. */
public class ServiceException extends RuntimeException {
    public ServiceException(String message) {
        super(message);
    }
}
