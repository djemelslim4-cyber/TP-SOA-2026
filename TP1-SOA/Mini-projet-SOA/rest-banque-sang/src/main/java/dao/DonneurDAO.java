package dao;

import jakarta.persistence.EntityManager;
import model.Donneur;

import java.io.Serializable;
import java.util.List;

/** DAO (Data Access Object) : opérations CRUD JPA sur la table donneur. */
public class DonneurDAO implements Serializable {


    /** CREATE : persist() = INSERT */
    public void save(Donneur d) {
        EntityManager em = JpaUtil.getEmf().createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(d);
            em.getTransaction().commit();
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    /** READ : find() = SELECT ... WHERE id = ? */
    public Donneur findById(Long id) {
        EntityManager em = JpaUtil.getEmf().createEntityManager();
        try {
            return em.find(Donneur.class, id);
        } finally {
            em.close();
        }
    }

    /** READ : tous les donneurs, avec filtre optionnel sur le groupe sanguin */
    public List<Donneur> findAll(String groupe) {
        EntityManager em = JpaUtil.getEmf().createEntityManager();
        try {
            if (groupe == null || groupe.isBlank()) {
                return em.createQuery("SELECT d FROM Donneur d ORDER BY d.nom", Donneur.class).getResultList();
            }
            return em.createQuery("SELECT d FROM Donneur d WHERE d.groupeSanguin = :g ORDER BY d.nom", Donneur.class)
                    .setParameter("g", groupe)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public Donneur findByCin(String cin) {
        EntityManager em = JpaUtil.getEmf().createEntityManager();
        try {
            List<Donneur> l = em.createQuery("SELECT d FROM Donneur d WHERE d.cin = :cin", Donneur.class)
                    .setParameter("cin", cin)
                    .getResultList();
            return l.isEmpty() ? null : l.get(0);
        } finally {
            em.close();
        }
    }

    /** UPDATE : merge() = UPDATE (l'objet doit contenir l'id) */
    public Donneur update(Donneur d) {
        EntityManager em = JpaUtil.getEmf().createEntityManager();
        try {
            em.getTransaction().begin();
            Donneur maj = em.merge(d);
            em.getTransaction().commit();
            return maj;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    /** DELETE : remove() = DELETE FROM donneur WHERE id = ? */
    public boolean delete(Long id) {
        EntityManager em = JpaUtil.getEmf().createEntityManager();
        try {
            em.getTransaction().begin();
            Donneur d = em.find(Donneur.class, id);
            if (d == null) {
                em.getTransaction().rollback();
                return false;
            }
            em.remove(d);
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
