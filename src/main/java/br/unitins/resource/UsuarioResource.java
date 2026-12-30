package br.unitins.resource;

import br.unitins.dto.common.PageResponseDTO;
import br.unitins.dto.usuario.UsuarioCreateDTO;
import br.unitins.dto.usuario.UsuarioResponseDTO;
import br.unitins.security.RateLimited;
import br.unitins.security.Roles;
import br.unitins.service.interfaces.UsuarioService;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/usuarios")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UsuarioResource {

    @Inject
    UsuarioService service;

    @GET
    @RolesAllowed(Roles.ADMIN)
    public Response buscarTodos(
            @QueryParam("nome") String nome,
            @QueryParam("ativo") Boolean ativo,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size,
            @QueryParam("sort") String sort,
            @QueryParam("direction") @DefaultValue("asc") String direction
    ) {
        PageResponseDTO<UsuarioResponseDTO> pagina = service.findAll(
                nome, ativo, page, size, sort, direction
        );
        return Response.ok(pagina).build();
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
    public Response buscarPorNome(
            @PathParam("nome") String nome,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size,
            @QueryParam("sort") String sort,
            @QueryParam("direction") @DefaultValue("asc") String direction
    ) {
        PageResponseDTO<UsuarioResponseDTO> pagina = service.findAll(
                nome, null, page, size, sort, direction
        );
        return Response.ok(pagina).build();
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
    @RateLimited
    public Response incluir(@Valid UsuarioCreateDTO dto) {

        UsuarioResponseDTO criado = service.create(dto);
        return Response.status(Response.Status.CREATED)
                .entity(criado)
                .build();
    }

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
