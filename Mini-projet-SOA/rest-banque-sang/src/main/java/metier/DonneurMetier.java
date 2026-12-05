package metier;

import dao.DonneurDAO;
import dao.PocheDAO;
import model.Donneur;
import model.Poche;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;

import static metier.Regles.*;

/** Couche métier des donneurs : validation des entrées et cohérence des données avant d'appeler le DAO. */
public class DonneurMetier {

    private final DonneurDAO dao = new DonneurDAO();
    private final PocheDAO pocheDao = new PocheDAO();

    public List<Donneur> lister(String groupe) {
        if (groupe != null && !groupe.isBlank()) verifierValeur(groupe, GROUPES, "Groupe sanguin");
        return dao.findAll(groupe);
    }

    public Donneur trouver(Long id) {
        Donneur d = dao.findById(id);
        if (d == null) {
            throw new MetierException(MetierException.Type.INTROUVABLE, "Donneur " + id + " introuvable.");
        }
        return d;
    }

    public Donneur creer(Donneur d) {
        verifier(d != null, "Corps de la requête vide : un donneur au format JSON est attendu.");
        d.setId(null);                       // l'identifiant est généré par la base (AUTO_INCREMENT)
        valider(d);
        if (dao.findByCin(d.getCin()) != null) {
            throw new MetierException(MetierException.Type.CONFLIT,
                    "Un donneur avec la CIN " + d.getCin() + " existe déjà.");
        }
        dao.save(d);
        return d;
    }

    public Donneur modifier(Long id, Donneur d) {
        verifier(d != null, "Corps de la requête vide : un donneur au format JSON est attendu.");
        trouver(id);                         // 404 si absent
        d.setId(id);                         // l'id de l'URI fait foi
        valider(d);
        Donneur memeCin = dao.findByCin(d.getCin());
        if (memeCin != null && !memeCin.getId().equals(id)) {
            throw new MetierException(MetierException.Type.CONFLIT,
                    "La CIN " + d.getCin() + " appartient déjà au donneur " + memeCin.getId() + ".");
        }
        return dao.update(d);
    }

    public void supprimer(Long id) {
        trouver(id);
        long nb = pocheDao.countByDonneur(id);
        if (nb > 0) {
            // respect de la contrainte fk_poche_donneur (ON DELETE RESTRICT) : traçabilité des poches
            throw new MetierException(MetierException.Type.CONFLIT, "Suppression impossible : le donneur " + id
                    + " est lié à " + nb + " poche(s). Désactivez-le plutôt (PUT avec \"actif\": false).");
        }
        dao.delete(id);
    }

    public List<Poche> pochesDuDonneur(Long id) {
        trouver(id);
        return pocheDao.findByDonneur(id);
    }

    private void valider(Donneur d) {
        verifier(d.getCin() != null && d.getCin().matches("\\d{8}"), "CIN invalide : 8 chiffres attendus.");
        verifier(d.getNom() != null && !d.getNom().isBlank(), "Le nom est obligatoire.");
        verifier(d.getPrenom() != null && !d.getPrenom().isBlank(), "Le prénom est obligatoire.");
        verifierValeur(d.getSexe(), List.of("H", "F"), "Sexe");
        verifier(d.getDateNaissance() != null, "La date de naissance est obligatoire (format yyyy-MM-dd).");
        verifier(!d.getDateNaissance().isAfter(LocalDate.now()), "La date de naissance est dans le futur.");
        int age = Period.between(d.getDateNaissance(), LocalDate.now()).getYears();
        verifier(age >= AGE_MIN, "Le donneur doit avoir au moins " + AGE_MIN + " ans (âge : " + age + ").");
        verifier(d.getPoids() >= POIDS_MIN, "Le poids doit être au moins " + POIDS_MIN + " kg.");
        verifierValeur(d.getGroupeSanguin(), GROUPES, "Groupe sanguin");
        verifier(d.getTelephone() == null || d.getTelephone().isBlank() || d.getTelephone().matches("[2-9]\\d{7}"),
                "Téléphone invalide : 8 chiffres commençant par 2 à 9.");
        verifier(d.getEmail() == null || d.getEmail().isBlank() || d.getEmail().matches("[^@\\s]+@[^@\\s]+\\.[a-z]{2,}"),
                "Adresse e-mail invalide.");
        boolean aContact = (d.getTelephone() != null && !d.getTelephone().isBlank())
                || (d.getEmail() != null && !d.getEmail().isBlank());
        verifier(aContact, "Un moyen de contact (téléphone ou e-mail) est obligatoire.");
        verifier(d.getDernierDon() == null || !d.getDernierDon().isAfter(LocalDate.now()),
                "La date du dernier don ne peut pas être dans le futur.");
        if (d.getTelephone() != null && d.getTelephone().isBlank()) d.setTelephone(null);
        if (d.getEmail() != null && d.getEmail().isBlank()) d.setEmail(null);
    }
}
