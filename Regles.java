package metier;

import java.util.List;

/** Valeurs autorisées : les mêmes que celles du schéma XSD et des contraintes CHECK de la base. */
public final class Regles {

    public static final List<String> GROUPES = List.of("O-", "O+", "A-", "A+", "B-", "B+", "AB-", "AB+");
    public static final List<String> PRODUITS = List.of("sang_total", "globules_rouges", "plasma", "plaquettes");
    public static final List<String> STATUTS = List.of("disponible", "reservee", "utilisee", "perimee");

    public static final int AGE_MIN = 18;
    public static final double POIDS_MIN = 50.0;
    public static final int VOLUME_MIN = 200;
    public static final int VOLUME_MAX = 500;

    private Regles() {}

    /** Durée de conservation (jours) selon le produit, pour calculer la date de péremption par défaut. */
    public static int dureeConservation(String typeProduit) {
        switch (typeProduit) {
            case "plaquettes":      return 5;
            case "sang_total":      return 35;
            case "globules_rouges": return 42;
            case "plasma":          return 365;
            default:                return 35;
        }
    }

    static void verifier(boolean condition, String message) {
        if (!condition) throw new MetierException(MetierException.Type.VALIDATION, message);
    }

    static void verifierValeur(String valeur, List<String> autorisees, String champ) {
        verifier(valeur != null && autorisees.contains(valeur),
                champ + " invalide '" + valeur + "' : valeurs autorisées " + autorisees);
    }
}
