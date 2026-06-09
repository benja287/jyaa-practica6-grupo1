package ar.edu.unlp.jyaa.practica6.config;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class JpaBootstrapListener implements ServletContextListener {

  private static final Logger log = LoggerFactory.getLogger(JpaBootstrapListener.class);

  @Override
  public void contextInitialized(ServletContextEvent sce) {
    try {
      log.info("Inicializando JPA (practica6PU)...");
      JpaUtil.getEntityManagerFactory();
      log.info("JPA listo para practica 6.");
    } catch (RuntimeException e) {
      log.error("No se pudo iniciar JPA. Revisar MySQL local (perfil local) o red del servidor.", e);
      throw e;
    }
  }

  @Override
  public void contextDestroyed(ServletContextEvent sce) {
    log.info("Cerrando EntityManagerFactory practica6...");
    JpaUtil.shutdown();
  }
}
