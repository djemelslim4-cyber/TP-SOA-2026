package dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import model.Poche;

import java.io.Serializable;
import java.util.List;

/** DAO : opérations CRUD JPA sur la table poche. */
public class PocheDAO implements Serializable {


    public void save(Poche p) {
        EntityManager em = JpaUtil.getEmf().createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(p);
            em.getTransaction().commit();
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public Poche findById(Long id) {
        EntityManager em = JpaUtil.getEmf().createEntityManager();
        try {
            return em.find(Poche.class, id);
        } finally {
            em.close();
        }
    }

    /** READ avec filtres optionnels (groupe sanguin, statut, type de produit) passés en paramètres de requête */
    public List<Poche> findAll(String groupe, String statut, String typeProduit) {
        EntityManager em = JpaUtil.getEmf().createEntityManager();
        try {
            StringBuilder jpql = new StringBuilder("SELECT p FROM Poche p WHERE 1 = 1");
            if (groupe != null && !groupe.isBlank()) jpql.append(" AND p.groupeSanguin = :g");
            if (statut != null && !statut.isBlank()) jpql.append(" AND p.statut = :s");
            if (typeProduit != null && !typeProduit.isBlank()) jpql.append(" AND p.typeProduit = :t");
            jpql.append(" ORDER BY p.datePeremption");
            TypedQuery<Poche> q = em.createQuery(jpql.toString(), Poche.class);
            if (groupe != null && !groupe.isBlank()) q.setParameter("g", groupe);
            if (statut != null && !statut.isBlank()) q.setParameter("s", statut);
            if (typeProduit != null && !typeProduit.isBlank()) q.setParameter("t", typeProduit);
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    public List<Poche> findByDonneur(Long donneurId) {
        EntityManager em = JpaUtil.getEmf().createEntityManager();
        try {
            return em.createQuery("SELECT p FROM Poche p WHERE p.donneurId = :id ORDER BY p.dateCollecte DESC", Poche.class)
                    .setParameter("id", donneurId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public long countByDonneur(Long donneurId) {
        EntityManager em = JpaUtil.getEmf().createEntityManager();
        try {
            return em.createQuery("SELECT COUNT(p) FROM Poche p WHERE p.donneurId = :id", Long.class)
                    .setParameter("id", donneurId)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }

    /** Agrégat du stock disponible par groupe : [groupe, nombre, volume] */
    public List<Object[]> stockDisponibleParGroupe() {
        EntityManager em = JpaUtil.getEmf().createEntityManager();
        try {
            return em.createQuery(
                    "SELECT p.groupeSanguin, COUNT(p), SUM(p.volume) FROM Poche p " +
                    "WHERE p.statut = 'disponible' GROUP BY p.groupeSanguin", Object[].class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public Poche update(Poche p) {
        EntityManager em = JpaUtil.getEmf().createEntityManager();
        try {
            em.getTransaction().begin();
            Poche maj = em.merge(p);
            em.getTransaction().commit();
            return maj;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public boolean delete(Long id) {
        EntityManager em = JpaUtil.getEmf().createEntityManager();
        try {
            em.getTransaction().begin();
            Poche p = em.find(Poche.class, id);
            if (p == null) {
                em.getTransaction().rollback();
                return false;
            }
            em.remove(p);
            em.getTransaction().commit();
            return true;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }
}
