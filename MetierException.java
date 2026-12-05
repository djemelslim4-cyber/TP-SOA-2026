package metier;

/**
 * Erreur métier. La couche métier ne connaît pas HTTP : elle indique seulement le TYPE d'erreur,
 * que la couche service REST traduit en code de statut (400, 404, 409).
 */
public class MetierException extends RuntimeException {

    public enum Type { VALIDATION, INTROUVABLE, CONFLIT }

    private final Type type;

    public MetierException(Type type, String message) {
        super(message);
        this.type = type;
    }

    public Type getType() {
        return type;
    }
}
