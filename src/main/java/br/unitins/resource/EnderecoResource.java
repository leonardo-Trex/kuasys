package br.unitins.resource;

import br.unitins.dto.common.PageResponseDTO;
import br.unitins.dto.endereco.EnderecoCreateDTO;
import br.unitins.dto.endereco.EnderecoResponseDTO;
import br.unitins.security.Roles;
import br.unitins.service.interfaces.EnderecoService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

@Path("/enderecos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EnderecoResource {

    @Inject
    EnderecoService service;

    @GET
    @RolesAllowed(Roles.ADMIN)
    public Response buscarTodos(
            @QueryParam("usuarioId") Long usuarioId,
            @QueryParam("cidade") String cidade,
            @QueryParam("estado") String estado,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size,
            @QueryParam("sort") String sort,
            @QueryParam("direction") @DefaultValue("asc") String direction
    ) {
        PageResponseDTO<EnderecoResponseDTO> enderecos = service.findAll(
                usuarioId, cidade, estado, page, size, sort, direction
        );
        return Response.ok(enderecos).build();
    }

    @GET
    @Path("/me")
    @RolesAllowed({Roles.USER, Roles.ADMIN})
    public Response buscarMeusEnderecos(
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size,
            @QueryParam("sort") String sort,
            @QueryParam("direction") @DefaultValue("asc") String direction
    ) {
        PageResponseDTO<EnderecoResponseDTO> enderecos = service.findByUsuarioAutenticado(
                page, size, sort, direction
        );
        return Response.ok(enderecos).build();
    }

    @GET
    @Path("/{id}")
    @RolesAllowed({Roles.USER, Roles.ADMIN})
    public Response buscarPeloId(@PathParam("id") Long id) {
        EnderecoResponseDTO endereco = service.findById(id);

        return Response
                .ok(endereco)
                .build();
    }

    @GET
    @Path("/usuario/{usuarioId}")
    @RolesAllowed({Roles.USER, Roles.ADMIN})
    public Response buscarPeloUsuarioId(
            @PathParam("usuarioId") Long usuarioId,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size,
            @QueryParam("sort") String sort,
            @QueryParam("direction") @DefaultValue("asc") String direction
    ) {
        PageResponseDTO<EnderecoResponseDTO> enderecos = service.findByUsuarioId(
                usuarioId, page, size, sort, direction
        );
        return Response.ok(enderecos).build();
    }

    @POST
    @RolesAllowed({Roles.USER, Roles.ADMIN})
    public Response incluir(@Valid EnderecoCreateDTO dto) {
        EnderecoResponseDTO endereco = service.create(dto);

        return Response
                .status(Status.CREATED)
                .entity(endereco)
                .build();
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed({Roles.USER, Roles.ADMIN})
    public Response alterar(@PathParam("id") Long id, @Valid EnderecoCreateDTO dto) {
        service.update(id, dto);

        return Response
                .ok()
                .build();
    }

    @PATCH
    @Path("/{id}/principal")
    @RolesAllowed({Roles.USER, Roles.ADMIN})
    public Response definirPrincipal(@PathParam("id") Long id) {
        service.definirPrincipal(id);

        return Response
                .noContent()
                .build();
    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed({Roles.USER, Roles.ADMIN})
    public Response deletar(@PathParam("id") Long id) {
        service.delete(id);

        return Response
                .noContent()
                .build();
    }
}
