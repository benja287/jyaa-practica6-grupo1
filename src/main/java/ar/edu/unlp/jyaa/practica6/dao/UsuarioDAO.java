package ar.edu.unlp.jyaa.practica6.dao;

import ar.edu.unlp.jyaa.practica6.modelo.Usuario;
import java.util.List;
import java.util.Optional;

public interface UsuarioDAO {

  Usuario alta(Usuario usuario);

  Optional<Usuario> buscarPorId(Long id);

  List<Usuario> listarTodos();

  Optional<Usuario> modificar(Long id, Usuario datos);

  boolean baja(Long id);
}
