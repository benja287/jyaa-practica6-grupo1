package ar.edu.unlp.jyaa.practica6.config;

import ar.edu.unlp.jyaa.practica6.rest.NotFoundExceptionMapper;
import ar.edu.unlp.jyaa.practica6.rest.UsuarioResource;
import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;
import java.util.Set;

@ApplicationPath("/api")
public class JaxRsApplication extends Application {

  @Override
  public Set<Class<?>> getClasses() {
    return Set.of(UsuarioResource.class, NotFoundExceptionMapper.class);
  }
}
