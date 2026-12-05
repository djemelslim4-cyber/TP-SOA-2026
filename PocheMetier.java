package metier;

import dao.DonneurDAO;
import dao.PocheDAO;
import model.Donneur;
import model.Poche;
import model.StockGroupe;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static metier.Regles.*;

/** Couche métier des poches de sang. */
public class PocheMetier {

    private final PocheDAO dao = new PocheDAO();
    private final DonneurDAO donneurDao = new DonneurDAO();

    public List<Poche> lister(String groupe, String statut, String typeProduit) {
        if (groupe != null && !groupe.isBlank()) verifierValeur(groupe, GROUPES, "Groupe sanguin");
        if (statut != null && !statut.isBlank()) verifierValeur(statut, STATUTS, "Statut");
        if (typeProduit != null && !typeProduit.isBlank()) verifierValeur(typeProduit, PRODUITS, "Type de produit");
        marquerPerimees();
        return dao.findAll(groupe, statut, typeProduit);
    }

    public Poche trouver(Long id) {
        Poche p = dao.findById(id);
        if (p == null) {
            throw new MetierException(MetierException.Type.INTROUVABLE, "Poche " + id + " introuvable.");
        }
        return p;
    }

    public Poche creer(Poche p) {
        verifier(p != null, "Corps de la requête vide : une poche au format JSON est attendue.");
        p.setId(null);
        Donneur donneur = valider(p);
        verifier(donneur.isActif(), "Le donneur " + donneur.getId() + " est inactif : collecte refusée.");
        dao.save(p);
        // cohérence : la date du dernier don du donneur suit la collecte la plus récente
        if (donneur.getDernierDon() == null || p.getDateCollecte().isAfter(donneur.getDernierDon())) {
            donneur.setDernierDon(p.getDateCollecte());
            donneurDao.update(donneur);
        }
        return p;
    }

    public Poche modifier(Long id, Poche p) {
        verifier(p != null, "Corps de la requête vide : une poche au format JSON est attendue.");
        trouver(id);
        p.setId(id);
        valider(p);
        return dao.update(p);
    }

    public void supprimer(Long id) {
        trouver(id);
        dao.delete(id);
    }

    /** Stock disponible pour les 8 groupes (y compris ceux à zéro : niveau "critique"). */
    public List<StockGroupe> stock() {
        marquerPerimees();
        List<Object[]> lignes = dao.stockDisponibleParGroupe();
        List<StockGroupe> stock = new ArrayList<>();
        for (String g : GROUPES) {
            long nb = 0, vol = 0;
            for (Object[] l : lignes) {
                if (g.equals(l[0])) {
                    nb = ((Number) l[1]).longValue();
                    vol = l[2] == null ? 0 : ((Number) l[2]).longValue();
                }
            }
            stock.add(new StockGroupe(g, nb, vol));
        }
        return stock;
    }

    /** Validation complète d'une poche ; retourne le donneur associé. */
    private Donneur valider(Poche p) {
        verifier(p.getDonneurId() != null, "donneurId est obligatoire.");
        Donneur donneur = donneurDao.findById(p.getDonneurId());
        verifier(donneur != null, "Le donneur " + p.getDonneurId() + " n'existe pas.");

        // le groupe de la poche est déduit du donneur ; s'il est fourni, il doit être identique
        if (p.getGroupeSanguin() == null || p.getGroupeSanguin().isBlank()) {
            p.setGroupeSanguin(donneur.getGroupeSanguin());
        }
        verifierValeur(p.getGroupeSanguin(), GROUPES, "Groupe sanguin");
        verifier(p.getGroupeSanguin().equals(donneur.getGroupeSanguin()),
                "Incohérence : la poche est " + p.getGroupeSanguin() + " alors que le donneur est "
                        + donneur.getGroupeSanguin() + ".");

        verifierValeur(p.getTypeProduit(), PRODUITS, "Type de produit");
        verifier(p.getVolume() >= VOLUME_MIN && p.getVolume() <= VOLUME_MAX,
                "Le volume doit être compris entre " + VOLUME_MIN + " et " + VOLUME_MAX + " ml.");
        verifier(p.getDateCollecte() != null, "La date de collecte est obligatoire (format yyyy-MM-dd).");
        verifier(!p.getDateCollecte().isAfter(LocalDate.now()), "La date de collecte ne peut pas être dans le futur.");
        if (p.getDatePeremption() == null) {
            p.setDatePeremption(p.getDateCollecte().plusDays(dureeConservation(p.getTypeProduit())));
        }
        verifier(p.getDatePeremption().isAfter(p.getDateCollecte()),
                "La date de péremption doit être postérieure à la date de collecte.");
        if (p.getStatut() == null || p.getStatut().isBlank()) p.setStatut("disponible");
        verifierValeur(p.getStatut(), STATUTS, "Statut");
        return donneur;
    }

    /** Une poche disponible dont la date de péremption est dépassée passe automatiquement au statut "perimee". */
    private void marquerPerimees() {
        for (Poche p : dao.findAll(null, "disponible", null)) {
            if (p.getDatePeremption().isBefore(LocalDate.now())) {
                p.setStatut("perimee");
                dao.update(p);
            }
        }
    }
}
