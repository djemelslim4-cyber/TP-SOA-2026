package dao;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * Une seule fabrique d'EntityManager (coûteuse à créer) partagée par tous les DAO.
 * Elle est créée au premier besoin ; si MySQL est arrêté, on lève une erreur claire
 * (traduite en HTTP 503) au lieu de bloquer définitivement la classe.
 */
public final class JpaUtil {

    private static EntityManagerFactory emf;

    private JpaUtil() {}

    public static synchronized EntityManagerFactory getEmf() {
        if (emf == null) {
            try {
                emf = Persistence.createEntityManagerFactory("BanqueSangPU");
            } catch (RuntimeException e) {
                throw new IllegalStateException("Base de données MySQL 'banque_sang' inaccessible : "
                        + "démarrez MySQL et exécutez database/banque_sang.sql.", e);
            }
        }
        return emf;
    }
}
