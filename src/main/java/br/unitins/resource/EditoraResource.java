package br.unitins.resource;

import br.unitins.dto.common.PageResponseDTO;
import br.unitins.dto.editora.EditoraCreateDTO;
import br.unitins.dto.editora.EditoraResponseDTO;
import br.unitins.security.Roles;
import br.unitins.service.interfaces.EditoraService;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

@Path("/editoras")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EditoraResource {

    @Inject
    EditoraService service;

    @GET
    @PermitAll
    public Response buscarTodos(
            @QueryParam("nome") String nome,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size,
            @QueryParam("sort") String sort,
            @QueryParam("direction") @DefaultValue("asc") String direction
    ) {
        PageResponseDTO<EditoraResponseDTO> pagina = service.findAll(nome, page, size, sort, direction);
        return Response.ok(pagina).build();
    }

    @GET
    @Path("/{id}")
    @PermitAll
    public Response buscarPeloId(@PathParam("id") Long id) {

        return Response
                .ok(service.findById(id))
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

    @POST
    @RolesAllowed(Roles.ADMIN)
    public Response incluir(@Valid EditoraCreateDTO dto) {
        EditoraResponseDTO editora = service.create(dto);

        return Response
                .status(Status.CREATED)
                .entity(editora)
                .build();
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed(Roles.ADMIN)
    public Response alterar(@PathParam("id") Long id, @Valid EditoraCreateDTO dto) {
        service.update(id, dto);

        return Response
                .ok()
                .build();
    }
}
