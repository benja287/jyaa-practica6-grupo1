package ar.edu.unlp.jyaa.practica6.config;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;
import java.util.function.Function;

public final class JpaUtil {

  public static final String PERSISTENCE_UNIT = "practica6PU";

  private static EntityManagerFactory emf;

  private JpaUtil() {}

  public static synchronized EntityManagerFactory getEntityManagerFactory() {
    if (emf == null || !emf.isOpen()) {
      emf = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT);
    }
    return emf;
  }

  public static EntityManager createEntityManager() {
    return getEntityManagerFactory().createEntityManager();
  }

  public static synchronized void shutdown() {
    if (emf != null && emf.isOpen()) {
      emf.close();
      emf = null;
    }
  }

  public static <T> T ejecutarEnTransaccion(Function<EntityManager, T> trabajo) {
    EntityManager em = createEntityManager();
    EntityTransaction tx = em.getTransaction();
    try {
      tx.begin();
      T resultado = trabajo.apply(em);
      tx.commit();
      return resultado;
    } catch (RuntimeException e) {
      if (tx.isActive()) {
        tx.rollback();
      }
      throw e;
    } finally {
      em.close();
    }
  }
}
