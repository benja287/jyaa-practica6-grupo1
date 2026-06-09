package ar.edu.unlp.jyaa.practica6.rest;

import ar.edu.unlp.jyaa.practica6.dao.UsuarioDAO;
import ar.edu.unlp.jyaa.practica6.dao.UsuarioDAOImpl;
import ar.edu.unlp.jyaa.practica6.modelo.Usuario;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.List;

@Path("/usuarios")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UsuarioResource {

  private final UsuarioDAO dao = new UsuarioDAOImpl();

  @POST
  public Response alta(Usuario usuario, @Context UriInfo uriInfo) {
    Usuario creado = dao.alta(usuario);
    URI location = uriInfo.getAbsolutePathBuilder().path(creado.getId().toString()).build();
    return Response.created(location).entity(creado).build();
  }

  @GET
  public List<Usuario> listar() {
    return dao.listarTodos();
  }

  @GET
  @Path("/{id}")
  public Usuario buscarPorId(@PathParam("id") Long id) {
    return dao.buscarPorId(id).orElseThrow(NotFoundException::new);
  }

  @PUT
  @Path("/{id}")
  public Usuario modificar(@PathParam("id") Long id, Usuario datos) {
    return dao.modificar(id, datos).orElseThrow(NotFoundException::new);
  }

  @DELETE
  @Path("/{id}")
  public Response baja(@PathParam("id") Long id) {
    if (!dao.baja(id)) {
      throw new NotFoundException();
    }
    return Response.noContent().build();
  }
}
