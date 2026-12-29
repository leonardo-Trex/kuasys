package br.unitins.resource;

import br.unitins.dto.usuario.UsuarioCreateDTO;
import br.unitins.dto.usuario.UsuarioResponseDTO;
import br.unitins.security.Roles;
import br.unitins.service.interfaces.UsuarioService;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/usuarios")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UsuarioResource {

    @Inject
    UsuarioService service;

    @GET
    @RolesAllowed(Roles.ADMIN)
    public Response buscarTodos() {

        List<UsuarioResponseDTO> lista = service.findAll();
        return Response
                .ok(lista)
                .build();
    }

    @GET
    @Path("/me")
    @RolesAllowed({Roles.USER, Roles.ADMIN})
    public Response buscarPerfilAutenticado() {

        return Response
                .ok(service.findAuthenticatedUser())
                .build();
    }

    @GET
    @Path("/{id}")
    @RolesAllowed(Roles.ADMIN)
    public Response buscarPorId(@PathParam("id") Long id) {

        return Response
                .ok(service.findById(id))
                .build();
    }

    @GET
    @Path("/nome/{nome}")
    @RolesAllowed(Roles.ADMIN)
    public Response buscarPorNome(@PathParam("nome") String nome) {

        List<UsuarioResponseDTO> lista = service.findByNome(nome);
        return Response
                .ok(lista)
                .build();
    }

    @GET
    @Path("/login/{login}")
    @RolesAllowed(Roles.ADMIN)
    public Response buscarPorLogin(@PathParam("login") String login) {

        return Response.ok(service.findByLogin(login)).build();
    }

    @GET
    @Path("/email/{email}")
    @RolesAllowed(Roles.ADMIN)
    public Response buscarPorEmail(@PathParam("email") String email) {

        return Response
                .ok(service.findByEmail(email))
                .build();
    }

    @POST
    @PermitAll
//    TODO: validação aqui
    public Response incluir(UsuarioCreateDTO dto) {

        UsuarioResponseDTO criado = service.create(dto);
        return Response.status(Response.Status.CREATED)
                .entity(criado)
                .build();
    }

//    @PUT
//    @Path("/{id}")
//    @RolesAllowed({Roles.USER, Roles.ADMIN})
//    Validação aqui também
//    Esse aqui precisa ficar um pouco de lado por enquanto
//    public Response alterar(@PathParam("id") Long id, UsuarioCreateDTO dto) {
//        service.update(id, UsuarioMapper.toEntity(dto));
//        return Response.ok().build();
//    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed(Roles.ADMIN)
    public Response deletar(@PathParam("id") Long id) {

        service.delete(id);
        return Response
                .noContent()
                .build();
    }
}
