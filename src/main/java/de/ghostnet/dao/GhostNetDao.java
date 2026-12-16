package de.ghostnet.dao;

import java.util.List;

import de.ghostnet.model.GhostNet;
import de.ghostnet.model.Status;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

@ApplicationScoped
public class GhostNetDao {

    private EntityManagerFactory emf;

    @PostConstruct
    public void init() {
        emf = Persistence.createEntityManagerFactory("ghostnetPU");
    }

    @PreDestroy
    public void close() {
        if (emf != null) {
            emf.close();
        }
    }

    public GhostNet speichern(GhostNet netz) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(netz);
            em.getTransaction().commit();
            return netz;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public GhostNet aktualisieren(GhostNet netz) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            GhostNet gespeichert = em.merge(netz);
            em.getTransaction().commit();
            return gespeichert;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public GhostNet findeNachId(Long id) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.find(GhostNet.class, id);
        } finally {
            em.close();
        }
    }

    public List<GhostNet> findeNichtGeborgene() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery(
                    "SELECT g FROM GhostNet g WHERE g.status <> :status ORDER BY g.id",
                    GhostNet.class)
                    .setParameter("status", Status.GEBORGEN)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<GhostNet> findeNachStatus(Status status) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery(
                    "SELECT g FROM GhostNet g WHERE g.status = :status ORDER BY g.id",
                    GhostNet.class)
                    .setParameter("status", status)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}