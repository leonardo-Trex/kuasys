package br.unitins.resource;

import br.unitins.dto.colecao.ColecaoCreateDTO;
import br.unitins.dto.colecao.ColecaoResponseDTO;
import br.unitins.dto.common.PageResponseDTO;
import br.unitins.security.Roles;
import br.unitins.service.interfaces.ColecaoService;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

@Path("/colecoes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ColecaoResource {

    @Inject
    ColecaoService service;

    @GET
    @PermitAll
    public Response buscarTodos(
            @QueryParam("nome") String nome,
            @QueryParam("editoraId") Long editoraId,
            @QueryParam("completa") Boolean completa,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size,
            @QueryParam("sort") String sort,
            @QueryParam("direction") @DefaultValue("asc") String direction
    ) {
        PageResponseDTO<ColecaoResponseDTO> pagina = service.findAll(
                nome, editoraId, completa, page, size, sort, direction
        );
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
    public Response incluir(@Valid ColecaoCreateDTO dto) {
        ColecaoResponseDTO colecao = service.create(dto);

        return Response
                .status(Status.CREATED)
                .entity(colecao)
                .build();
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed(Roles.ADMIN)
    public Response alterar(@PathParam("id") Long id, @Valid ColecaoCreateDTO dto) {
        service.update(id, dto);

        return Response
                .ok()
                .build();
    }
}
