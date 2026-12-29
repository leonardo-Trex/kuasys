package br.unitins.resource;

import br.unitins.dto.common.PageResponseDTO;
import br.unitins.dto.edicao.EdicaoCreateDTO;
import br.unitins.dto.edicao.EdicaoResponseDTO;
import br.unitins.model.enums.TipoCapa;
import br.unitins.security.Roles;
import br.unitins.service.interfaces.EdicaoService;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

import java.math.BigDecimal;

@Path("/edicoes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EdicaoResource {

    @Inject
    EdicaoService service;

    @GET
    @PermitAll
    public Response buscarTodos(
            @QueryParam("nome") String nome,
            @QueryParam("editoraId") Long editoraId,
            @QueryParam("colecaoId") Long colecaoId,
            @QueryParam("quadrinhoId") Long quadrinhoId,
            @QueryParam("tipoCapa") TipoCapa tipoCapa,
            @QueryParam("disponivel") Boolean disponivel,
            @QueryParam("precoMin") BigDecimal precoMin,
            @QueryParam("precoMax") BigDecimal precoMax,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size,
            @QueryParam("sort") String sort,
            @QueryParam("direction") @DefaultValue("asc") String direction
    ) {
        PageResponseDTO<EdicaoResponseDTO> pagina = service.findAll(
                nome, editoraId, colecaoId, quadrinhoId, tipoCapa, disponivel,
                precoMin, precoMax, page, size, sort, direction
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

    @GET
    @Path("/buscar")
    @PermitAll
    public Response buscarPeloNome(
            @QueryParam("nome") String nome,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size,
            @QueryParam("sort") String sort,
            @QueryParam("direction") @DefaultValue("asc") String direction
    ) {
        PageResponseDTO<EdicaoResponseDTO> pagina = service.findAll(
                nome, null, null, null, null, null, null, null, page, size, sort, direction
        );
        return Response.ok(pagina).build();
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
    public Response incluir(@Valid EdicaoCreateDTO dto) {
        EdicaoResponseDTO edicao = service.create(dto);

        return Response
                .status(Status.CREATED)
                .entity(edicao)
                .build();
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed(Roles.ADMIN)
    public Response alterar(@PathParam("id") Long id, @Valid EdicaoCreateDTO dto) {

        service.update(id, dto);

        return Response
                .ok()
                .build();
    }
}
