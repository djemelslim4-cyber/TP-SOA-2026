package metier;

import model.Eligibilite;
import model.ResultatCompatibilite;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Couche métier : règles transfusionnelles (système ABO + Rhésus) et règles d'éligibilité au don.
 * Elle ne connaît ni SOAP ni HTTP ; en cas de donnée incorrecte elle lève IllegalArgumentException,
 * que la couche service transforme en SOAP Fault.
 */
public class CompatibiliteSanguine implements ICompatibiliteSanguine {

    public static final String[] GROUPES = {"O-", "O+", "A-", "A+", "B-", "B+", "AB-", "AB+"};
    public static final String[] PRODUITS = {"sang_total", "globules_rouges", "plasma", "plaquettes"};

    /** Règles d'éligibilité retenues dans le projet (paramètres modifiables). */
    public static final int AGE_MIN = 18;
    public static final int AGE_MAX = 65;
    public static final double POIDS_MIN = 50.0;
    public static final int DELAI_JOURS_HOMME = 56;   // 8 semaines entre deux dons de sang total
    public static final int DELAI_JOURS_FEMME = 84;   // 12 semaines

    @Override
    public ResultatCompatibilite verifierCompatibilite(String groupeDonneur, String groupeReceveur, String typeProduit) {
        String d = normaliserGroupe(groupeDonneur);
        String r = normaliserGroupe(groupeReceveur);
        String p = normaliserProduit(typeProduit);

        boolean compatible;
        String explication;
        if (p.equals("plasma")) {
            // Plasma : on vérifie que les anticorps du donneur n'attaquent pas les antigènes du receveur.
            // => les antigènes ABO du receveur doivent être présents chez le donneur (AB = donneur universel de plasma).
            compatible = antigenes(d).containsAll(antigenes(r));
            explication = compatible
                    ? "Plasma compatible : le plasma " + d + " ne contient pas d'anticorps contre les antigènes du receveur " + r + "."
                    : "Plasma incompatible : le plasma " + d + " contient des anticorps dirigés contre les antigènes du receveur " + r + ".";
        } else {
            // Globules rouges, sang total, plaquettes : les antigènes ABO du donneur doivent exister chez le receveur,
            // et un receveur Rhésus négatif ne reçoit que du Rhésus négatif.
            boolean aboOk = antigenes(r).containsAll(antigenes(d));
            boolean rhOk = r.endsWith("+") || d.endsWith("-");
            compatible = aboOk && rhOk;
            if (compatible) {
                explication = "Compatible : " + d + " peut donner (" + p + ") à " + r + ".";
            } else if (!aboOk) {
                explication = "Incompatible ABO : le receveur " + r + " possède des anticorps contre les antigènes du donneur " + d + ".";
            } else {
                explication = "Incompatible Rhésus : un receveur Rh négatif (" + r + ") ne doit pas recevoir de sang Rh positif (" + d + ").";
            }
        }
        return new ResultatCompatibilite(d, r, p, compatible, explication);
    }

    @Override
    public List<String> groupesDonneursCompatibles(String groupeReceveur, String typeProduit) {
        List<String> liste = new ArrayList<>();
        for (String g : GROUPES) {
            if (verifierCompatibilite(g, groupeReceveur, typeProduit).isCompatible()) {
                liste.add(g);
            }
        }
        return liste;
    }

    @Override
    public Eligibilite verifierEligibilite(String dateNaissance, String sexe, double poids, String dateDernierDon) {
        LocalDate aujourdHui = LocalDate.now();
        LocalDate naissance = parseDate(dateNaissance, "dateNaissance");
        if (naissance.isAfter(aujourdHui)) {
            throw new IllegalArgumentException("La date de naissance " + dateNaissance + " est dans le futur.");
        }
        if (sexe == null || !(sexe.equalsIgnoreCase("H") || sexe.equalsIgnoreCase("F"))) {
            throw new IllegalArgumentException("Sexe invalide '" + sexe + "' : valeurs attendues H ou F.");
        }
        if (poids <= 0) {
            throw new IllegalArgumentException("Le poids doit être strictement positif.");
        }
        int age = Period.between(naissance, aujourdHui).getYears();

        if (age < AGE_MIN || age > AGE_MAX) {
            return new Eligibilite(false, "Âge " + age + " ans hors de la plage autorisée ("
                    + AGE_MIN + "-" + AGE_MAX + " ans).", null, age);
        }
        if (poids < POIDS_MIN) {
            return new Eligibilite(false, "Poids " + poids + " kg inférieur au minimum de " + POIDS_MIN + " kg.", null, age);
        }
        if (dateDernierDon != null && !dateDernierDon.isBlank()) {
            LocalDate dernier = parseDate(dateDernierDon, "dateDernierDon");
            int delai = sexe.equalsIgnoreCase("H") ? DELAI_JOURS_HOMME : DELAI_JOURS_FEMME;
            LocalDate prochaine = dernier.plusDays(delai);
            if (prochaine.isAfter(aujourdHui)) {
                long reste = ChronoUnit.DAYS.between(aujourdHui, prochaine);
                return new Eligibilite(false, "Délai minimal de " + delai + " jours non respecté : encore "
                        + reste + " jour(s) à attendre.", prochaine.toString(), age);
            }
        }
        return new Eligibilite(true, "Le donneur peut donner aujourd'hui.", aujourdHui.toString(), age);
    }

    // ------------------------------------------------------------------ outils

    /** Antigènes ABO portés par les globules rouges d'un groupe : O -> aucun, A -> A, B -> B, AB -> A et B. */
    private List<Character> antigenes(String groupe) {
        String abo = groupe.substring(0, groupe.length() - 1);
        List<Character> a = new ArrayList<>();
        if (abo.contains("A")) a.add('A');
        if (abo.contains("B")) a.add('B');
        return a;
    }

    private String normaliserGroupe(String g) {
        if (g != null) {
            String v = g.trim().toUpperCase().replace(" ", "");
            for (String ok : GROUPES) if (ok.equals(v)) return v;
        }
        throw new IllegalArgumentException("Groupe sanguin invalide '" + g
                + "' : valeurs attendues O-, O+, A-, A+, B-, B+, AB-, AB+.");
    }

    private String normaliserProduit(String p) {
        if (p != null) {
            String v = p.trim().toLowerCase();
            for (String ok : PRODUITS) if (ok.equals(v)) return v;
        }
        throw new IllegalArgumentException("Type de produit invalide '" + p
                + "' : valeurs attendues sang_total, globules_rouges, plasma, plaquettes.");
    }

    private LocalDate parseDate(String s, String champ) {
        try {
            return LocalDate.parse(s.trim());
        } catch (DateTimeParseException | NullPointerException e) {
            throw new IllegalArgumentException("Date '" + s + "' invalide pour " + champ + " (format attendu : yyyy-MM-dd).");
        }
    }
}
