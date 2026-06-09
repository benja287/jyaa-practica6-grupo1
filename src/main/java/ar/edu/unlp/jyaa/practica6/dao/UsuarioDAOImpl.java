package ar.edu.unlp.jyaa.practica6.dao;

import ar.edu.unlp.jyaa.practica6.config.JpaUtil;
import ar.edu.unlp.jyaa.practica6.modelo.Usuario;
import java.util.List;
import java.util.Optional;

public class UsuarioDAOImpl implements UsuarioDAO {

  @Override
  public Usuario alta(Usuario usuario) {
    return JpaUtil.ejecutarEnTransaccion(em -> {
      em.persist(usuario);
      return usuario;
    });
  }

  @Override
  public Optional<Usuario> buscarPorId(Long id) {
    return JpaUtil.ejecutarEnTransaccion(em -> Optional.ofNullable(em.find(Usuario.class, id)));
  }

  @Override
  public List<Usuario> listarTodos() {
    return JpaUtil.ejecutarEnTransaccion(
        em -> em.createQuery("SELECT u FROM Usuario u ORDER BY u.id", Usuario.class).getResultList());
  }

  @Override
  public Optional<Usuario> modificar(Long id, Usuario datos) {
    return JpaUtil.ejecutarEnTransaccion(em -> {
      Usuario existente = em.find(Usuario.class, id);
      if (existente == null) {
        return Optional.empty();
      }
      existente.setNombre(datos.getNombre());
      existente.setApellido(datos.getApellido());
      existente.setEmail(datos.getEmail());
      existente.setPassword(datos.getPassword());
      existente.setActivo(datos.isActivo());
      return Optional.of(existente);
    });
  }

  @Override
  public boolean baja(Long id) {
    return JpaUtil.ejecutarEnTransaccion(em -> {
      Usuario existente = em.find(Usuario.class, id);
      if (existente == null) {
        return false;
      }
      em.remove(existente);
      return true;
    });
  }
}
